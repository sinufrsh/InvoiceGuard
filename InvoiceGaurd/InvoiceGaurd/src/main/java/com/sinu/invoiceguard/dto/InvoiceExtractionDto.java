package com.sinu.invoiceguard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class InvoiceExtractionDto {

	@NotBlank(message = "Vendor name is missing.")
	private String vendorName;

	@NotBlank(message = "Invoice number is required")
	private String invoiceNumber;

	@NotNull(message = "Invoice date is missing.")
	private LocalDate invoiceDate;

	
	private LocalDate dueDate;

	@NotNull(message = "Subtotal is missing.")
	@DecimalMin(value = "0.00", message = "Subtotal cannot be negative.")
	private BigDecimal subtotal;

	@NotNull(message = "Tax amount is missing.")
	@DecimalMin(value = "0.00", message = "Tax amount cannot be negative.")
	private BigDecimal taxAmount;

	@NotNull(message = "Total amount is missing.")
	@DecimalMin(value = "0.00", message = "Total amount cannot be negative.")
	private BigDecimal totalAmount;

	@NotBlank(message = "Currency is missing.")
	private String currency;

	@Valid
	private List<InvoiceItemDto> items;

	public String getVendorName() {
		return vendorName;
	}

	public void setVendorName(String vendorName) {
		this.vendorName = vendorName;
	}

	public String getInvoiceNumber() {
		return invoiceNumber;
	}

	public void setInvoiceNumber(String invoiceNumber) {
		this.invoiceNumber = invoiceNumber;
	}

	public LocalDate getInvoiceDate() {
		return invoiceDate;
	}

	public void setInvoiceDate(LocalDate invoiceDate) {
		this.invoiceDate = invoiceDate;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(BigDecimal subtotal) {
		this.subtotal = subtotal;
	}

	public BigDecimal getTaxAmount() {
		return taxAmount;
	}

	public void setTaxAmount(BigDecimal taxAmount) {
		this.taxAmount = taxAmount;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public List<InvoiceItemDto> getItems() {
		return items;
	}

	public void setItems(List<InvoiceItemDto> items) {
		this.items = items;
	}

    // Generate getters and setters
    
    
}