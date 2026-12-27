package com.sinu.invoiceguard.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sinu.invoiceguard.entity.InvoiceItem;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Long> {
	Optional<List<InvoiceItem>> findByInvoice_Id(Long invoiceId);
}