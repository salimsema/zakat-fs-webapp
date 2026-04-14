package com.zakat.app.repository;

import com.zakat.app.entity.Asset;
import com.zakat.app.entity.AssetCategory;
import com.zakat.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * AssetRepository provides database operations for Asset entity.
 * 
 * Methods:
 * - findByUserOrderByCreatedAtDesc: Get all assets for a user (newest first)
 * - findByUserAndCategoryOrderByCreatedAtDesc: Get assets filtered by category
 * - findByUserAndCategoryInOrderByCreatedAtDesc: Get assets for multiple categories
 */
public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findByUserOrderByCreatedAtDesc(User user);

    @Query("SELECT a FROM Asset a JOIN FETCH a.category WHERE a.user = :user ORDER BY a.createdAt DESC")
    List<Asset> findByUserWithCategoryOrderByCreatedAtDesc(@Param("user") User user);
    List<Asset> findByUserAndCategoryOrderByCreatedAtDesc(User user, AssetCategory category);
    List<Asset> findByUserAndCategoryInOrderByCreatedAtDesc(User user, List<AssetCategory> categories);
}
