package com.sinu.invoiceguard.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class InvoiceFileStorageService {

    @Value("${invoice.storage.directory}")
    private String storageDirectory;

    public String storeFile(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("File size cannot exceed 10 MB");
        }

        String contentType = file.getContentType();

        String extension;

        if ("application/pdf".equals(contentType)) {
            extension = ".pdf";
        } else if ("image/jpeg".equals(contentType)) {
            extension = ".jpg";
        } else if ("image/png".equals(contentType)) {
            extension = ".png";
        } else {
            throw new IllegalArgumentException("Unsupported file type");
        }

        Path uploadPath = Paths.get(storageDirectory)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(uploadPath);

        String uniqueFileName = UUID.randomUUID() + extension;

        Path destination = uploadPath.resolve(uniqueFileName);

        Files.copy(file.getInputStream(), destination);

        return destination.toString();
    }
}