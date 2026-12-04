package com.digitalfarm.service;

import com.digitalfarm.entity.Expense;
import com.digitalfarm.entity.Farm;
import com.digitalfarm.entity.FarmActivity;
import com.digitalfarm.entity.Farmer;
import com.digitalfarm.repository.ExpenseRepository;
import com.digitalfarm.repository.FarmActivityRepository;
import com.digitalfarm.repository.FarmRepository;
import com.digitalfarm.repository.FarmerRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for Expense Management (Module 4 - Part A).
 */
@Service
@Transactional
public class ExpenseService {

    public record CategoryTotal(String category, BigDecimal total) {
    }

    private final ExpenseRepository expenseRepository;
    private final FarmerRepository farmerRepository;
    private final FarmRepository farmRepository;
    private final FarmActivityRepository farmActivityRepository;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            FarmerRepository farmerRepository,
            FarmRepository farmRepository,
            FarmActivityRepository farmActivityRepository) {
        this.expenseRepository = expenseRepository;
        this.farmerRepository = farmerRepository;
        this.farmRepository = farmRepository;
        this.farmActivityRepository = farmActivityRepository;
    }

    @Transactional(readOnly = true)
    public List<Expense> getAllExpenses(
            String keyword,
            String category,
            Long farmerId,
            Long farmId,
            LocalDate expenseDate) {
        String cleanKeyword = keyword == null ? "" : keyword.trim();
        String cleanCategory = category == null ? "" : category.trim();
        return expenseRepository.findByFilters(cleanKeyword, cleanCategory, farmerId, farmId, expenseDate);
    }

    @Transactional(readOnly = true)
    public Expense getExpenseById(Long id) {
        return expenseRepository.findWithDetailsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found with ID: " + id));
    }

    public Expense saveExpense(Expense expense) {
        normalizeFields(expense);

        if (expense.getFarmer() == null || expense.getFarmer().getId() == null) {
            throw new IllegalArgumentException("Please select a registered farmer.");
        }
        if (expense.getFarm() == null || expense.getFarm().getId() == null) {
            throw new IllegalArgumentException("Please select a registered farm.");
        }
        if (expense.getAmount() == null || expense.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Expense amount must be greater than zero.");
        }

        Farmer farmer = farmerRepository.findById(expense.getFarmer().getId())
                .orElseThrow(() -> new IllegalArgumentException("Selected farmer does not exist."));

        Farm farm = farmRepository.findWithFarmerById(expense.getFarm().getId())
                .orElseThrow(() -> new IllegalArgumentException("Selected farm does not exist."));

        if (!farm.getFarmer().getId().equals(farmer.getId())) {
            throw new IllegalArgumentException(
                    "Selected farm \"" + farm.getFarmName() + "\" does not belong to farmer \"" + farmer.getFullName() + "\".");
        }

        expense.setFarmer(farmer);
        expense.setFarm(farm);

        if (expense.getRelatedActivity() != null && expense.getRelatedActivity().getId() != null) {
            FarmActivity activity = farmActivityRepository.findWithDetailsById(expense.getRelatedActivity().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected farm activity does not exist."));
            if (!activity.getFarm().getId().equals(farm.getId())) {
                throw new IllegalArgumentException(
                        "Selected activity \"" + activity.getActivityName() + "\" does not belong to farm \"" + farm.getFarmName() + "\".");
            }
            expense.setRelatedActivity(activity);
        } else {
            expense.setRelatedActivity(null);
        }

        return expenseRepository.save(expense);
    }

    public void deleteExpense(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new IllegalArgumentException("Expense not found with ID: " + id);
        }
        expenseRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalExpenses() {
        BigDecimal total = expenseRepository.sumTotalExpenses();
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public BigDecimal getMonthlyExpenses(YearMonth month) {
        BigDecimal total = expenseRepository.sumExpensesBetween(month.atDay(1), month.atEndOfMonth());
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<CategoryTotal> getCategoryBreakdown() {
        return expenseRepository.sumByCategory().stream()
                .map(row -> new CategoryTotal((String) row[0], (BigDecimal) row[1]))
                .toList();
    }

    private void normalizeFields(Expense expense) {
        if (expense.getExpenseTitle() != null) {
            expense.setExpenseTitle(expense.getExpenseTitle().trim());
        }
        if (expense.getVendorName() != null) {
            String trimmed = expense.getVendorName().trim();
            expense.setVendorName(trimmed.isEmpty() ? null : trimmed);
        }
        if (expense.getDescription() != null) {
            String trimmed = expense.getDescription().trim();
            expense.setDescription(trimmed.isEmpty() ? null : trimmed);
        }
        if (expense.getRemarks() != null) {
            String trimmed = expense.getRemarks().trim();
            expense.setRemarks(trimmed.isEmpty() ? null : trimmed);
        }
    }
}
