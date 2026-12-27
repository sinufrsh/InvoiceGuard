package com.sinu.invoiceguard.service;

import com.sinu.invoiceguard.ResourceNotFoundException;
import org.springframework.data.domain.Sort;
import com.sinu.invoiceguard.dto.InvoiceDetailsResponseDto;
import com.sinu.invoiceguard.dto.InvoiceExtractionDto;
import com.sinu.invoiceguard.dto.InvoiceExtractionResponseDto;
import com.sinu.invoiceguard.dto.InvoiceReviewRequestDto;
import com.sinu.invoiceguard.entity.Invoice;
import com.sinu.invoiceguard.entity.InvoiceItem;
import com.sinu.invoiceguard.entity.InvoiceStatus;
import com.sinu.invoiceguard.repository.InvoiceItemRepository;
import com.sinu.invoiceguard.repository.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final GeminiExtractionService geminiExtractionService;
    private final InvoiceFileStorageService fileStorageService;
    private final InvoiceValidationService invoiceValidationService;
    private final InvoicePersistenceService persistenceService;
    private final InvoiceItemRepository invoiceItemRepository;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            GeminiExtractionService geminiExtractionService,
            InvoiceFileStorageService fileStorageService,
            InvoiceValidationService invoiceValidationService,InvoicePersistenceService persistenceService,
            InvoiceItemRepository invoiceItemRepository) {

        this.invoiceRepository = invoiceRepository;
        this.geminiExtractionService = geminiExtractionService;
        this.fileStorageService = fileStorageService;
        this.invoiceValidationService = invoiceValidationService;
        this.persistenceService=persistenceService;
        this.invoiceItemRepository=invoiceItemRepository;
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }
    
    public Invoice saveInvoice(Invoice invoice) {

        boolean duplicate = isDuplicate(invoice.getVendorName(),invoice.getInvoiceNumber());

        if (duplicate) {
            throw new RuntimeException("Duplicate invoice detected!");
        }

        return invoiceRepository.save(invoice);
    }
    
    public boolean isDuplicate(String vendorName, String invoiceNumber) {

        return invoiceRepository.findByVendorNameIgnoreCaseAndInvoiceNumberIgnoreCase( vendorName,invoiceNumber)           
                                             .isPresent();
    }
    
    public InvoiceExtractionResponseDto processInvoice(
            MultipartFile file) throws IOException {

        // 1. Store original PDF
        String filePath = fileStorageService.storeFile(file);

        // 2. Extract invoice details using Gemini
        InvoiceExtractionDto extractedInvoice =
                geminiExtractionService.extractInvoice(file);

        // 3. Validate extracted details
        List<String> warnings =
                invoiceValidationService.validate(extractedInvoice);

        // 4. Check for duplicate invoice
        String vendor = extractedInvoice.getVendorName();
        String number = extractedInvoice.getInvoiceNumber();

        if (vendor != null && !vendor.isBlank()
                && number != null && !number.isBlank()) {

            boolean duplicate = invoiceRepository
                    .findByVendorNameIgnoreCaseAndInvoiceNumberIgnoreCase(
                            vendor.trim(), number.trim())
                    .isPresent();

            if (duplicate) {
                warnings.add("Potential duplicate invoice detected.");
            }
        }

        // 5. Save invoice and its items
        persistenceService.saveInvoice(
                extractedInvoice, filePath, warnings);

        // 6. Return extraction result
        String status = warnings.isEmpty()
                ? "READY_FOR_REVIEW"
                : "NEEDS_REVIEW";

        return new InvoiceExtractionResponseDto(
                extractedInvoice, warnings, status);
    }
    
    public InvoiceDetailsResponseDto getInvoiceById(Long id) {

        Invoice invoice = invoiceRepository.findById(id)
        		.orElseThrow(() -> new ResourceNotFoundException("Invoice not found"+id));

        List<InvoiceItem> items = invoiceItemRepository
                .findByInvoice_Id(id)
                .orElse(List.of());

        return new InvoiceDetailsResponseDto(invoice, items);
    }
    
    public Invoice approveInvoice(Long id, InvoiceReviewRequestDto request) {

        Invoice invoice = invoiceRepository.findById(id)
        		.orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));

        if (invoice.getStatus() != InvoiceStatus.READY_FOR_REVIEW) {
            throw new RuntimeException(
                    "Only invoices with READY_FOR_REVIEW status can be approved"
            );
        }
        if (invoice.getWarnings() != null
                && !invoice.getWarnings().isBlank()) {

            throw new RuntimeException(
                    "Invoice has unresolved warnings and cannot be approved"
            );
        }

        invoice.setStatus(InvoiceStatus.APPROVED);
        invoice.setReviewedBy(request.getReviewerName());
        invoice.setReviewedAt(LocalDateTime.now());
        invoice.setReviewReason(request.getReason());

        return invoiceRepository.save(invoice);
    }


    public Invoice rejectInvoice(Long id, InvoiceReviewRequestDto request) {

        Invoice invoice = invoiceRepository.findById(id)
        		.orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));

        if (invoice.getStatus() == InvoiceStatus.APPROVED
                || invoice.getStatus() == InvoiceStatus.REJECTED) {
            throw new RuntimeException(
                    "This invoice has already been reviewed"
            );
        }

        invoice.setStatus(InvoiceStatus.REJECTED);
        invoice.setReviewedBy(request.getReviewerName());
        invoice.setReviewedAt(LocalDateTime.now());
        invoice.setReviewReason(request.getReason());

        return invoiceRepository.save(invoice);
    }
    
    public String getInvoiceFilePath(Long id) {

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Invoice not found"));

        return invoice.getFilePath();
    }
}