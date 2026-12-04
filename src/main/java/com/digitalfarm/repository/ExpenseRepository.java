package com.digitalfarm.repository;

import com.digitalfarm.entity.Expense;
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
 * Spring Data JPA repository for {@link Expense} records.
 */
@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @EntityGraph(attributePaths = {"farmer", "farm", "relatedActivity"})
    @Query("""
            SELECT e FROM Expense e
            WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(e.expenseTitle) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(e.vendorName, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:category IS NULL OR :category = '' OR LOWER(e.expenseCategory) = LOWER(:category))
              AND (:farmerId IS NULL OR e.farmer.id = :farmerId)
              AND (:farmId IS NULL OR e.farm.id = :farmId)
              AND (:expenseDate IS NULL OR e.expenseDate = :expenseDate)
            ORDER BY e.expenseDate DESC, e.id DESC
            """)
    List<Expense> findByFilters(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("farmerId") Long farmerId,
            @Param("farmId") Long farmId,
            @Param("expenseDate") LocalDate expenseDate);

    @EntityGraph(attributePaths = {"farmer", "farm", "relatedActivity"})
    Optional<Expense> findWithDetailsById(Long id);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e")
    BigDecimal sumTotalExpenses();

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.expenseDate BETWEEN :startDate AND :endDate")
    BigDecimal sumExpensesBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT e.expenseCategory, COALESCE(SUM(e.amount), 0) FROM Expense e GROUP BY e.expenseCategory ORDER BY SUM(e.amount) DESC")
    List<Object[]> sumByCategory();
}
