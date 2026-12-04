package com.digitalfarm.repository;

import com.digitalfarm.entity.FarmActivity;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link FarmActivity} records.
 */
@Repository
public interface FarmActivityRepository extends JpaRepository<FarmActivity, Long> {

    @EntityGraph(attributePaths = {"farmer", "farm", "crop"})
    @Query("""
            SELECT a FROM FarmActivity a
            WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(a.activityName) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:activityType IS NULL OR :activityType = '' OR LOWER(a.activityType) = LOWER(:activityType))
              AND (:status IS NULL OR :status = '' OR LOWER(a.activityStatus) = LOWER(:status))
              AND (:activityDate IS NULL OR a.activityDate = :activityDate)
              AND (:farmerId IS NULL OR a.farmer.id = :farmerId)
              AND (:farmId IS NULL OR a.farm.id = :farmId)
            ORDER BY a.activityDate DESC, a.id DESC
            """)
    List<FarmActivity> findByFilters(
            @Param("keyword") String keyword,
            @Param("activityType") String activityType,
            @Param("status") String status,
            @Param("activityDate") LocalDate activityDate,
            @Param("farmerId") Long farmerId,
            @Param("farmId") Long farmId);

    @EntityGraph(attributePaths = {"farmer", "farm", "crop"})
    Optional<FarmActivity> findWithDetailsById(Long id);

    Optional<FarmActivity> findByFarm_IdAndActivityNameIgnoreCaseAndActivityDateAndStartTime(
            Long farmId,
            String activityName,
            LocalDate activityDate,
            LocalTime startTime);

    List<FarmActivity> findByFarm_IdOrderByActivityDateDescIdDesc(Long farmId);
}
