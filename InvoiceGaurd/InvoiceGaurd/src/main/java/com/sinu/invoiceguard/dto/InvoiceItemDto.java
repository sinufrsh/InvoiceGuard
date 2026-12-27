package com.sinu.invoiceguard.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class InvoiceItemDto {

	@NotBlank(message = "Item description is missing.")
	private String description;

	@NotNull(message = "Item quantity is missing.")
	@DecimalMin(value = "0.00", inclusive = false,
	        message = "Item quantity must be greater than zero.")
	private BigDecimal quantity;

	@NotNull(message = "Item unit price is missing.")
	@DecimalMin(value = "0.00",
	        message = "Item unit price cannot be negative.")
	private BigDecimal unitPrice;

	@NotNull(message = "Item amount is missing.")
	@DecimalMin(value = "0.00",
	        message = "Item amount cannot be negative.")
	private BigDecimal amount;
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public BigDecimal getQuantity() {
		return quantity;
	}
	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}
	public BigDecimal getUnitPrice() {
		return unitPrice;
	}
	public void setUnitPrice(BigDecimal unitPrice) {
		this.unitPrice = unitPrice;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

    // Generate getters and setters
    
}