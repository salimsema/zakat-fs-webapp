package com.zakat.app.service;

import com.zakat.app.dto.request.AssetRequest;
import com.zakat.app.dto.response.AssetResponse;
import com.zakat.app.entity.Asset;
import com.zakat.app.entity.AssetCategory;
import com.zakat.app.entity.User;
import com.zakat.app.exception.BadRequestException;
import com.zakat.app.exception.ResourceNotFoundException;
import com.zakat.app.mapper.AssetMapper;
import com.zakat.app.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetRepository assetRepository;
    private final AssetCategoryService assetCategoryService;
    private final AssetMapper assetMapper;

    @Transactional(readOnly = true)
    public List<AssetResponse> getAllAssets(User user) {
        log.info("Fetching all assets for user: {} (email: {})", user.getId(), user.getEmail());
        List<Asset> assets = assetRepository.findByUserOrderByCreatedAtDesc(user);
        List<AssetResponse> responses = assets.stream()
                .map(assetMapper::toResponse)
                .toList();
        log.info("Returning {} assets for user {}", responses.size(), user.getId());
        return responses;
    }

    @Transactional(readOnly = true)
    public AssetResponse getAsset(User user, Long id) {
        log.debug("Fetching asset with ID: {} for user: {}", id, user.getId());
        Asset asset = findById(id);
        validateOwnership(user, asset);
        AssetResponse response = assetMapper.toResponse(asset);
        log.debug("Returning asset: {}", response);
        return response;
    }

    @Transactional
    public AssetResponse createAsset(User user, AssetRequest request) {
        AssetCategory category = assetCategoryService.findById(request.getCategoryId());
        if (!category.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Category does not belong to this user");
        }

        Asset asset = assetMapper.toEntity(request);
        asset.setUser(user);
        asset.setCategory(category);
        return assetMapper.toResponse(assetRepository.save(asset));
    }

    @Transactional
    public AssetResponse updateAsset(User user, Long id, AssetRequest request) {
        Asset asset = findById(id);
        validateOwnership(user, asset);

        AssetCategory category = assetCategoryService.findById(request.getCategoryId());
        if (!category.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Category does not belong to this user");
        }

        asset.setCategory(category);
        assetMapper.updateEntity(request, asset);
        return assetMapper.toResponse(assetRepository.save(asset));
    }

    @Transactional
    public void deleteAsset(User user, Long id) {
        Asset asset = findById(id);
        validateOwnership(user, asset);
        assetRepository.delete(asset);
    }

    @Transactional(readOnly = true)
    public List<Asset> getAllAssetsEntities(User user) {
        return assetRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Asset> getAllAssetsWithCategory(User user) {
        return assetRepository.findByUserWithCategoryOrderByCreatedAtDesc(user);
    }

    private Asset findById(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found with id: " + id));
    }

    private void validateOwnership(User user, Asset asset) {
        if (!asset.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You do not have access to this asset");
        }
    }
}
