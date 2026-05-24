package com.MoneyFool.project.dto.spent_dashboard_dtos;

import java.math.BigDecimal;

public class SpentSummaryDTO {

    private BigDecimal currentMonthIngresos;
    private BigDecimal currentMonthTotalSpent;
    private BigDecimal currentMonthBalance;
    private BigDecimal averageMonthlyBalance;
    private Integer totalRecords;
    private String currentMonth;

    public BigDecimal getCurrentMonthIngresos() { return currentMonthIngresos; }
    public void setCurrentMonthIngresos(BigDecimal v) { this.currentMonthIngresos = v; }

    public BigDecimal getCurrentMonthTotalSpent() { return currentMonthTotalSpent; }
    public void setCurrentMonthTotalSpent(BigDecimal v) { this.currentMonthTotalSpent = v; }

    public BigDecimal getCurrentMonthBalance() { return currentMonthBalance; }
    public void setCurrentMonthBalance(BigDecimal v) { this.currentMonthBalance = v; }

    public BigDecimal getAverageMonthlyBalance() { return averageMonthlyBalance; }
    public void setAverageMonthlyBalance(BigDecimal v) { this.averageMonthlyBalance = v; }

    public Integer getTotalRecords() { return totalRecords; }
    public void setTotalRecords(Integer v) { this.totalRecords = v; }

    public String getCurrentMonth() { return currentMonth; }
    public void setCurrentMonth(String v) { this.currentMonth = v; }
}
