package com.zakat.app.controller;

import com.zakat.app.dto.request.CategoryRequest;
import com.zakat.app.dto.response.CategoryResponse;
import com.zakat.app.entity.User;
import com.zakat.app.service.AssetCategoryService;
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
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class AssetCategoryController {

    private final AssetCategoryService assetCategoryService;
    private final AuthService authService;

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories(@AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(assetCategoryService.getAllCategories(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategory(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(assetCategoryService.getCategory(user, id));
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@AuthenticationPrincipal UserDetails userDetails, @Valid @RequestBody CategoryRequest request) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(assetCategoryService.createCategory(user, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(assetCategoryService.updateCategory(user, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        assetCategoryService.deleteCategory(user, id);
        return ResponseEntity.noContent().build();
    }
}
