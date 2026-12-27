package com.sinu.invoiceguard.repository;

import com.sinu.invoiceguard.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
    
    Optional<Invoice> findByVendorNameIgnoreCaseAndInvoiceNumberIgnoreCase(
            String vendorName,
            String invoiceNumber
    );

}