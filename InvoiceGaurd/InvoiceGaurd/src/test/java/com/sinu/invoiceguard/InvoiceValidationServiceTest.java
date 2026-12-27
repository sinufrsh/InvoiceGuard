
package com.sinu.invoiceguard;

import com.sinu.invoiceguard.dto.InvoiceExtractionDto;
import com.sinu.invoiceguard.service.InvoiceValidationService;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceValidationServiceTest {

    @Test
    void shouldDetectMissingInvoiceNumber() {

        Validator validator = Validation
                .buildDefaultValidatorFactory()
                .getValidator();

        InvoiceValidationService service =
                new InvoiceValidationService(validator);

        InvoiceExtractionDto invoice = new InvoiceExtractionDto();

        invoice.setVendorName("ABC Suppliers");
        invoice.setInvoiceNumber("");
        invoice.setCurrency("INR");

        List<String> warnings = service.validate(invoice);

        assertTrue(
                warnings.contains("Invoice number is required")
        );
    }
    

@Test
void shouldDetectIncorrectInvoiceTotal() {

    Validator validator = Validation
            .buildDefaultValidatorFactory()
            .getValidator();

    InvoiceValidationService service =
            new InvoiceValidationService(validator);

    InvoiceExtractionDto invoice = new InvoiceExtractionDto();

    invoice.setVendorName("ABC Suppliers");
    invoice.setInvoiceNumber("INV-TEST-101");
    invoice.setCurrency("INR");

    invoice.setSubtotal(new java.math.BigDecimal("10000.00"));
    invoice.setTaxAmount(new java.math.BigDecimal("1800.00"));
    invoice.setTotalAmount(new java.math.BigDecimal("15000.00"));

    List<String> warnings = service.validate(invoice);

    assertTrue(warnings.stream()
            .anyMatch(warning -> warning.contains("Total mismatch")));
}

}
