package com.sinu.invoiceguard.service;

import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.content.Media;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.MimeType;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sinu.invoiceguard.dto.InvoiceExtractionDto;

@Service
public class GeminiExtractionService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public GeminiExtractionService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule());
    }

    
    
    public InvoiceExtractionDto extractInvoice(MultipartFile file) throws IOException {

        byte[] pdfBytes = file.getBytes();

        String prompt = """
                You are an invoice data extraction assistant.

                Extract the following information from this invoice:

                - vendorName
                - invoiceNumber
                - invoiceDate
                - dueDate
                - subtotal
                - taxAmount
                - totalAmount
                - currency
                - items:
                    - description
                    - quantity
                    - unitPrice
                    - amount

                Return only valid JSON.

                Rules:
                1. Do not guess missing values.
                2. Return null for missing fields.
                3. Dates must use YYYY-MM-DD format.
                4. Amounts must be numeric.
                5. Preserve the original invoice values.
                6. Do not calculate or correct totals.
                """;

        var userMessage = UserMessage.builder()
                .text(prompt)
                .media(List.of(
                		new Media(
                			    new MimeType("application", "pdf"),
                			    new ByteArrayResource(pdfBytes)
                			)
                ))
                .build();

        String response;

        try {
            response = chatClient.prompt()
                    .messages(userMessage)
                    .call()
                    .content();

        } catch (Exception e) {
            System.err.println("========== GEMINI API ERROR ==========");
            System.err.println("Error: " + e.getMessage());

            if (e.getCause() != null) {
                System.err.println("Root cause: " + e.getCause().getMessage());
            }

            e.printStackTrace();
            throw new RuntimeException("Gemini API call failed", e);
        }

        try {
        	String cleanedResponse = cleanJsonResponse(response);

        	return objectMapper.readValue(
        	        cleanedResponse,
        	        InvoiceExtractionDto.class
        	);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(
                    "Failed to parse Gemini invoice response", e
            );
        }
        
    }
    private String cleanJsonResponse(String response) {

        response = response.trim();

        if (response.startsWith("```json")) {
            response = response.substring(7);
        } else if (response.startsWith("```")) {
            response = response.substring(3);
        }

        if (response.endsWith("```")) {
            response = response.substring(0, response.length() - 3);
        }

        return response.trim();
    }
   
}