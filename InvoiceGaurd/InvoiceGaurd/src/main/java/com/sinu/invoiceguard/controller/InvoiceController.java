package com.sinu.invoiceguard.controller;

import com.sinu.invoiceguard.ResourceNotFoundException;
import com.sinu.invoiceguard.dto.InvoiceDetailsResponseDto;

import com.sinu.invoiceguard.dto.InvoiceExtractionResponseDto;
import com.sinu.invoiceguard.dto.InvoiceReviewRequestDto;
import com.sinu.invoiceguard.entity.Invoice;
import com.sinu.invoiceguard.service.InvoiceFileStorageService;
import com.sinu.invoiceguard.service.InvoiceService;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoiceFileStorageService fileStorageService;

    public InvoiceController(InvoiceService invoiceService,InvoiceFileStorageService fileStorageService) {
        this.invoiceService = invoiceService;
        this.fileStorageService=fileStorageService;
    }

    @GetMapping
    public List<Invoice> getAllInvoices() {
        return invoiceService.getAllInvoices();
    }
    
    @PostMapping
    public Invoice createInvoice(@Valid @RequestBody Invoice invoice) {
        return invoiceService.saveInvoice(invoice);
    }
    
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public InvoiceExtractionResponseDto uploadInvoice(
    	        @RequestParam("file") MultipartFile file) throws IOException {

    	    return invoiceService.processInvoice(file);
    	}
    
    @GetMapping("/{id}")
    public InvoiceDetailsResponseDto getInvoiceById(
            @PathVariable Long id) {

        return invoiceService.getInvoiceById(id);
    }
    
    @PostMapping("/{id}/approve")
    public Invoice approveInvoice(
            @PathVariable Long id,
            @Valid @RequestBody InvoiceReviewRequestDto request) {

        return invoiceService.approveInvoice(id, request);
    }


    @PostMapping("/{id}/reject")
    public Invoice rejectInvoice(
            @PathVariable Long id,
            @Valid @RequestBody InvoiceReviewRequestDto request) {

        return invoiceService.rejectInvoice(id, request);
    }
    
    
    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> getInvoiceFile(@PathVariable Long id) {

        String filePath = invoiceService.getInvoiceFilePath(id);

        Path path = Path.of(filePath);

        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("Invoice PDF file not found");
        }

        Resource resource = new FileSystemResource(path);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + path.getFileName() + "\"")
                .body(resource);
    }
}