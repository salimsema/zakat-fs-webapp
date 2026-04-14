package com.zakat.app.service;

import com.zakat.app.dto.request.CategoryRequest;
import com.zakat.app.dto.response.CategoryResponse;
import com.zakat.app.entity.AssetCategory;
import com.zakat.app.entity.User;
import com.zakat.app.exception.BadRequestException;
import com.zakat.app.exception.ResourceNotFoundException;
import com.zakat.app.mapper.CategoryMapper;
import com.zakat.app.repository.AssetCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetCategoryService {

    private final AssetCategoryRepository assetCategoryRepository;
    private final CategoryMapper categoryMapper;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories(User user) {
        log.info("Fetching all categories for user: {} (email: {})", user.getId(), user.getEmail());
        List<AssetCategory> categories = assetCategoryRepository.findByUserOrderByCreatedAtAsc(user);
        List<CategoryResponse> responses = categories.stream()
                .map(categoryMapper::toResponse)
                .toList();
        log.info("Returning {} categories for user {}", responses.size(), user.getId());
        return responses;
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategory(User user, Long id) {
        AssetCategory category = findById(id);
        validateOwnership(user, category);
        return categoryMapper.toResponse(category);
    }

    @Transactional
    public CategoryResponse createCategory(User user, CategoryRequest request) {
        AssetCategory category = categoryMapper.toEntity(request);
        category.setUser(user);
        return categoryMapper.toResponse(assetCategoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCategory(User user, Long id, CategoryRequest request) {
        AssetCategory category = findById(id);
        validateOwnership(user, category);
        categoryMapper.updateEntity(request, category);
        return categoryMapper.toResponse(assetCategoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(User user, Long id) {
        AssetCategory category = findById(id);
        validateOwnership(user, category);
        assetCategoryRepository.delete(category);
    }

    public AssetCategory findById(Long id) {
        return assetCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private void validateOwnership(User user, AssetCategory category) {
        if (!category.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You do not have access to this category");
        }
    }
}
