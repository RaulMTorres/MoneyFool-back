package com.MoneyFool.project.dto.spent_dashboard_dtos;

import java.math.BigDecimal;

public class SpentMonthlyDTO {

    private String month;
    private String monthLabel;
    private BigDecimal ingresos;
    private BigDecimal totalSpent;
    private BigDecimal balance;
    private BigDecimal cumulativeBalance;

    public String getMonth() { return month; }
    public void setMonth(String v) { this.month = v; }

    public String getMonthLabel() { return monthLabel; }
    public void setMonthLabel(String v) { this.monthLabel = v; }

    public BigDecimal getIngresos() { return ingresos; }
    public void setIngresos(BigDecimal v) { this.ingresos = v; }

    public BigDecimal getTotalSpent() { return totalSpent; }
    public void setTotalSpent(BigDecimal v) { this.totalSpent = v; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal v) { this.balance = v; }

    public BigDecimal getCumulativeBalance() { return cumulativeBalance; }
    public void setCumulativeBalance(BigDecimal v) { this.cumulativeBalance = v; }
}
