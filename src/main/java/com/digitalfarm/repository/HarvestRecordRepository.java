package com.digitalfarm.repository;

import com.digitalfarm.entity.HarvestRecord;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link HarvestRecord} entries.
 */
@Repository
public interface HarvestRecordRepository extends JpaRepository<HarvestRecord, Long> {

    @EntityGraph(attributePaths = {"farm", "farm.farmer", "crop"})
    @Query("""
            SELECT h FROM HarvestRecord h
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(h.crop.cropName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(h.farm.farmName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(h.quality) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:farmId IS NULL OR h.farm.id = :farmId)
              AND (:startDate IS NULL OR h.harvestDate >= :startDate)
              AND (:endDate IS NULL OR h.harvestDate <= :endDate)
            ORDER BY h.harvestDate DESC, h.id DESC
            """)
    List<HarvestRecord> findByFilters(
            @Param("keyword") String keyword,
            @Param("farmId") Long farmId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @EntityGraph(attributePaths = {"farm", "farm.farmer", "crop"})
    Optional<HarvestRecord> findWithDetailsById(Long id);

    @Query("SELECT COALESCE(SUM(h.harvestQuantity), 0) FROM HarvestRecord h")
    BigDecimal sumTotalHarvestQuantity();
}
