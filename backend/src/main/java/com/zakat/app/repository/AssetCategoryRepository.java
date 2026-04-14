package com.zakat.app.repository;

import com.zakat.app.entity.AssetCategory;
import com.zakat.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * AssetCategoryRepository provides database operations for AssetCategory entity.
 * 
 * Methods:
 * - findByUserOrderByCreatedAtAsc: Get all categories for a user (ordered by creation date)
 * - findByUserAndZakatableTrue: Get only Zakatable categories for a user
 */
public interface AssetCategoryRepository extends JpaRepository<AssetCategory, Long> {
    List<AssetCategory> findByUserOrderByCreatedAtAsc(User user);
    List<AssetCategory> findByUserAndZakatableTrue(User user);
}
