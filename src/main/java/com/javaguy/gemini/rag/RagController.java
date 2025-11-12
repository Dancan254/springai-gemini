package com.javaguy.gemini.rag;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/rag")
public class RagController {

    @Value("${spring.ai.gemini.api-key}")
    private String geminiApiKey;

    private final Map<String, byte[]> uploadedDocuments = new HashMap<>();

    @PostMapping("/upload-pdf")
    public String uploadPdf(@RequestParam("file") MultipartFile file) throws IOException {
        String documentId = UUID.randomUUID().toString();
        uploadedDocuments.put(documentId, file.getBytes());
        return "Document uploaded with ID: " + documentId;
    }

    @GetMapping("/summarize-document")
    public String summarizeDocument(@RequestParam("documentId") String documentId,
                                  @RequestParam(value = "prompt", defaultValue = "Summarize this document") String prompt) throws IOException {

        byte[] pdfBytes = uploadedDocuments.get(documentId);
        if (pdfBytes == null) {
            return "Document with ID " + documentId + " not found.";
        }

        String encodedPdf = Base64.getEncoder().encodeToString(pdfBytes);

        RestClient restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent")
                .defaultHeader("x-goog-api-key", geminiApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();

        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("inline_data", Map.of("mime_type", "application/pdf", "data", encodedPdf)),
                                Map.of("text", prompt)
                        })
                }
        );

        return restClient.post()
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }
}
