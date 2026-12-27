package com.sinu.invoiceguard.dto;

import java.util.List;

public class InvoiceExtractionResponseDto {

    private InvoiceExtractionDto invoice;
    private List<String> warnings;
    private String status;

    public InvoiceExtractionResponseDto() {
    }

    public InvoiceExtractionResponseDto(
            InvoiceExtractionDto invoice,
            List<String> warnings,
            String status) {
        this.invoice = invoice;
        this.warnings = warnings;
        this.status = status;
    }

	public InvoiceExtractionDto getInvoice() {
		return invoice;
	}

	public void setInvoice(InvoiceExtractionDto invoice) {
		this.invoice = invoice;
	}

	public List<String> getWarnings() {
		return warnings;
	}

	public void setWarnings(List<String> warnings) {
		this.warnings = warnings;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

   
    
}