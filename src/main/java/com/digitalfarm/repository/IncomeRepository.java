package com.digitalfarm.repository;

import com.digitalfarm.entity.Income;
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
 * Spring Data JPA repository for {@link Income} records.
 */
@Repository
public interface IncomeRepository extends JpaRepository<Income, Long> {

    @EntityGraph(attributePaths = {"farmer", "farm", "relatedCrop"})
    @Query("""
            SELECT i FROM Income i
            WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(i.incomeTitle) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(i.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(i.buyerName, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:category IS NULL OR :category = '' OR LOWER(i.incomeCategory) = LOWER(:category))
              AND (:farmerId IS NULL OR i.farmer.id = :farmerId)
              AND (:farmId IS NULL OR i.farm.id = :farmId)
              AND (:incomeDate IS NULL OR i.incomeDate = :incomeDate)
            ORDER BY i.incomeDate DESC, i.id DESC
            """)
    List<Income> findByFilters(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("farmerId") Long farmerId,
            @Param("farmId") Long farmId,
            @Param("incomeDate") LocalDate incomeDate);

    @EntityGraph(attributePaths = {"farmer", "farm", "relatedCrop"})
    Optional<Income> findWithDetailsById(Long id);

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Income i")
    BigDecimal sumTotalIncome();

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Income i WHERE i.incomeDate BETWEEN :startDate AND :endDate")
    BigDecimal sumIncomeBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT i.incomeCategory, COALESCE(SUM(i.totalAmount), 0) FROM Income i GROUP BY i.incomeCategory ORDER BY SUM(i.totalAmount) DESC")
    List<Object[]> sumByCategory();
}
