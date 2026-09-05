package com.expensetracker.expenseservice.repository;

import com.expensetracker.expenseservice.entity.Expense;
import com.expensetracker.expenseservice.entity.ExpenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByUserIdOrderByExpenseDateDesc(Long userId);

    Optional<Expense> findByIdAndUserId(Long id, Long userId);

    List<Expense> findByUserIdAndExpenseDateBetweenOrderByExpenseDateDesc(Long userId, LocalDate start, LocalDate end);

    @Query("select coalesce(sum(e.amount), 0) from Expense e where e.userId = :userId and e.expenseDate between :start and :end")
    BigDecimal sumByUserAndDateRange(Long userId, LocalDate start, LocalDate end);

    @Query("select coalesce(sum(e.amount), 0) from Expense e where e.userId = :userId and e.category = :category and e.expenseDate between :start and :end")
    BigDecimal sumByUserCategoryAndDateRange(Long userId, ExpenseCategory category, LocalDate start, LocalDate end);
}
