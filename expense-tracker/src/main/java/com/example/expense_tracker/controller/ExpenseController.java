package com.example.expense_tracker.controller;

import com.example.expense_tracker.entity.Expense;
import com.example.expense_tracker.entity.MonthlyBudget;
import com.example.expense_tracker.repository.ExpenseRepository;
import com.example.expense_tracker.repository.MonthlyBudgetRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ExpenseController {

    private final ExpenseRepository expenseRepository;
    private final MonthlyBudgetRepository monthlyBudgetRepository;

    public ExpenseController(
            ExpenseRepository expenseRepository,
            MonthlyBudgetRepository monthlyBudgetRepository
    ) {
        this.expenseRepository = expenseRepository;
        this.monthlyBudgetRepository = monthlyBudgetRepository;
    }

    // ================= HOME =================
    @GetMapping("/")
    public String home(Model model) {

        List<Expense> expenses = expenseRepository.findAll();
        model.addAttribute("expenses", expenses);

        // Pie chart
        Map<String, Double> categoryTotals = expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));

        model.addAttribute("chartLabels", categoryTotals.keySet());
        model.addAttribute("chartValues", categoryTotals.values());

        // Budget
        String monthKey = YearMonth.now().toString();
        MonthlyBudget budget = monthlyBudgetRepository
                .findByBudgetMonth(monthKey)
                .orElse(null);

        double spent = expenses.stream().mapToDouble(Expense::getAmount).sum();
        double budgetAmount = budget != null ? budget.getBudgetAmount() : 0;

        model.addAttribute("budget", budgetAmount);
        model.addAttribute("spent", spent);
        model.addAttribute("remaining", budgetAmount - spent);

        return "expenses";
    }

    // ================= ADD EXPENSE =================
    @PostMapping("/add")
    public String addExpense(
            @RequestParam String description,
            @RequestParam double amount,
            @RequestParam String category,
            @RequestParam String date
    ) {
        Expense expense = new Expense();
        expense.setDescription(description);
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setDate(LocalDate.parse(date));

        expenseRepository.save(expense);
        return "redirect:/";
    }

    // ================= DELETE =================
    @GetMapping("/delete/{id}")
    public String deleteExpense(@PathVariable Long id) {
        expenseRepository.deleteById(id);
        return "redirect:/";
    }

    // ================= SAFETY: GET /set-budget =================
    @GetMapping("/set-budget")
    public String setBudgetGet() {
        // Prevent white page on accidental GET
        return "redirect:/";
    }

    // ================= SET BUDGET (FIXED) =================
    @PostMapping("/set-budget")
    public String setBudget(
            @RequestParam(value = "budgetAmount", required = false) Double budgetAmount
    ) {
        // If empty or invalid → just go back
        if (budgetAmount == null || budgetAmount <= 0) {
            return "redirect:/";
        }

        String monthKey = YearMonth.now().toString();

        MonthlyBudget budget = monthlyBudgetRepository
                .findByBudgetMonth(monthKey)
                .orElse(new MonthlyBudget());

        budget.setBudgetMonth(monthKey);
        budget.setBudgetAmount(budgetAmount);

        monthlyBudgetRepository.save(budget);

        return "redirect:/";
    }
}
