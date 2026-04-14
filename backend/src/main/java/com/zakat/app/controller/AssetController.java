package com.zakat.app.controller;

import com.zakat.app.dto.request.AssetRequest;
import com.zakat.app.dto.response.AssetResponse;
import com.zakat.app.entity.User;
import com.zakat.app.service.AssetService;
import com.zakat.app.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;
    private final AuthService authService;

    @GetMapping
    public ResponseEntity<List<AssetResponse>> getAllAssets(@AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(assetService.getAllAssets(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssetResponse> getAsset(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(assetService.getAsset(user, id));
    }

    @PostMapping
    public ResponseEntity<AssetResponse> createAsset(@AuthenticationPrincipal UserDetails userDetails, @Valid @RequestBody AssetRequest request) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(assetService.createAsset(user, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssetResponse> updateAsset(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id, @Valid @RequestBody AssetRequest request) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(assetService.updateAsset(user, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        assetService.deleteAsset(user, id);
        return ResponseEntity.noContent().build();
    }
}
