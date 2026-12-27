package com.sinu.invoiceguard.service;

import com.sinu.invoiceguard.dto.InvoiceExtractionDto;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceValidationService {

    private final Validator validator;

    public InvoiceValidationService(Validator validator) {
        this.validator = validator;
    }

    public List<String> validate(InvoiceExtractionDto invoice) {

        List<String> warnings = new ArrayList<>();

       
        var violations = validator.validate(invoice);

        

        for (var violation : violations) {
            warnings.add(violation.getMessage());
        }

        
        if (invoice.getSubtotal() != null
                && invoice.getTaxAmount() != null
                && invoice.getTotalAmount() != null) {

            BigDecimal expectedTotal = invoice.getSubtotal()
                    .add(invoice.getTaxAmount())
                    .setScale(2, RoundingMode.HALF_UP);

            if (expectedTotal.compareTo(invoice.getTotalAmount()) != 0) {
                warnings.add(
                    "Total mismatch. Expected: "
                    + expectedTotal
                    + ", Extracted: "
                    + invoice.getTotalAmount()
                );
            }
        }

        return warnings;
    }
}