package com.example.expense_tracker.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "monthly_budget")
public class MonthlyBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // renamed from "month" → "budgetMonth"
    @Column(name = "budget_month", nullable = false, unique = true)
    private String budgetMonth; // format: YYYY-MM

    @Column(name = "budget_amount", nullable = false)
    private Double budgetAmount;

    public MonthlyBudget() {
    }

    public MonthlyBudget(String budgetMonth, Double budgetAmount) {
        this.budgetMonth = budgetMonth;
        this.budgetAmount = budgetAmount;
    }

    public Long getId() {
        return id;
    }

    public String getBudgetMonth() {
        return budgetMonth;
    }

    public void setBudgetMonth(String budgetMonth) {
        this.budgetMonth = budgetMonth;
    }

    public Double getBudgetAmount() {
        return budgetAmount;
    }

    public void setBudgetAmount(Double budgetAmount) {
        this.budgetAmount = budgetAmount;
    }
}
