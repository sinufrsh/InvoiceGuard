package com.sinu.invoiceguard.service;


import com.sinu.invoiceguard.dto.InvoiceExtractionDto;
import com.sinu.invoiceguard.dto.InvoiceItemDto;
import com.sinu.invoiceguard.entity.Invoice;
import com.sinu.invoiceguard.entity.InvoiceItem;
import com.sinu.invoiceguard.entity.InvoiceStatus;
import com.sinu.invoiceguard.repository.InvoiceItemRepository;
import com.sinu.invoiceguard.repository.InvoiceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InvoicePersistenceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;

    public InvoicePersistenceService(
            InvoiceRepository invoiceRepository,
            InvoiceItemRepository invoiceItemRepository) {

        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
    }

    @Transactional
    public Invoice saveInvoice(InvoiceExtractionDto dto,String filePath, List<String> warnings) {

        // 1. Convert extraction DTO into Invoice entity
        Invoice invoice = new Invoice();

        invoice.setVendorName(dto.getVendorName());
        invoice.setInvoiceNumber(dto.getInvoiceNumber());
        invoice.setInvoiceDate(dto.getInvoiceDate());
        invoice.setDueDate(dto.getDueDate());
        invoice.setSubtotal(dto.getSubtotal());
        invoice.setTaxAmount(dto.getTaxAmount());
        invoice.setTotalAmount(dto.getTotalAmount());
        invoice.setCurrency(dto.getCurrency());
        invoice.setFilePath(filePath);

        invoice.setWarnings(String.join("\n", warnings));

        invoice.setStatus(
            warnings.isEmpty()
                ? InvoiceStatus.READY_FOR_REVIEW
                : InvoiceStatus.NEEDS_REVIEW
        );

        // 2. Save parent invoice first
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // 3. Convert DTO items into InvoiceItem entities
     // 3. Convert DTO items into InvoiceItem entities
        if (dto.getItems() != null) {

            for (InvoiceItemDto itemDTO : dto.getItems()) {

                // Ignore completely empty items
                if (itemDTO.getDescription() == null
                        && itemDTO.getQuantity() == null
                        && itemDTO.getUnitPrice() == null
                        && itemDTO.getAmount() == null) {
                    continue;
                }

                InvoiceItem item = new InvoiceItem();

                item.setDescription(itemDTO.getDescription());
                item.setQuantity(itemDTO.getQuantity());
                item.setUnitPrice(itemDTO.getUnitPrice());
                item.setAmount(itemDTO.getAmount());
                item.setInvoice(savedInvoice);

                invoiceItemRepository.save(item);
            }
        }

        // 4. Return saved invoice
        return savedInvoice;
    }
}