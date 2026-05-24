package com.MoneyFool.project.dto.spent_dashboard_dtos;

import java.math.BigDecimal;

public class SpentByCategoryDTO {

    private String category;
    private BigDecimal amount;

    public SpentByCategoryDTO() {}

    public SpentByCategoryDTO(String category, BigDecimal amount) {
        this.category = category;
        this.amount = amount;
    }

    public String getCategory() { return category; }
    public void setCategory(String v) { this.category = v; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal v) { this.amount = v; }
}
