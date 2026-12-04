package com.digitalfarm.repository;

import com.digitalfarm.entity.Crop;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Crop} records.
 */
@Repository
public interface CropRepository extends JpaRepository<Crop, Long> {

    @EntityGraph(attributePaths = {"farm", "farm.farmer"})
    @Query("""
            SELECT c FROM Crop c
            WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(c.cropName) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:season IS NULL OR :season = '' OR LOWER(c.season) = LOWER(:season))
              AND (:status IS NULL OR :status = '' OR LOWER(c.cropStatus) = LOWER(:status))
            ORDER BY c.id DESC
            """)
    List<Crop> findByFilters(
            @Param("keyword") String keyword,
            @Param("season") String season,
            @Param("status") String status);

    @EntityGraph(attributePaths = {"farm", "farm.farmer"})
    Optional<Crop> findWithFarmById(Long id);

    @EntityGraph(attributePaths = {"farm"})
    List<Crop> findByFarm_IdOrderByIdDesc(Long farmId);

    boolean existsByFarm_Id(Long farmId);

    Optional<Crop> findByFarm_IdAndCropNameIgnoreCaseAndSeasonIgnoreCaseAndSowingDate(
            Long farmId,
            String cropName,
            String season,
            LocalDate sowingDate);
}
