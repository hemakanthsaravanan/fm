package com.digitalfarm.repository;

import com.digitalfarm.entity.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Resource} records.
 */
@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {

    @Query("""
            SELECT r FROM Resource r
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(r.resourceName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(r.resourceType) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(r.supplierName) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:category IS NULL OR :category = '' OR LOWER(r.resourceCategory) = LOWER(:category))
              AND (:lowStockOnly = false OR r.quantity <= r.minimumStockLevel)
            ORDER BY r.id DESC
            """)
    List<Resource> findByFilters(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("lowStockOnly") boolean lowStockOnly);

    Optional<Resource> findByResourceNameIgnoreCaseAndResourceCategoryIgnoreCase(
            String resourceName,
            String resourceCategory);

    @Query("SELECT COALESCE(SUM(r.quantity), 0) FROM Resource r")
    BigDecimal sumTotalAvailableStock();

    @Query("SELECT COUNT(r) FROM Resource r WHERE r.quantity <= r.minimumStockLevel")
    long countLowStockResources();
}
