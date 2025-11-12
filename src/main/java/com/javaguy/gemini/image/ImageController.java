package com.javaguy.gemini.image;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/image")
public class ImageController {

    @Value("${spring.ai.gemini.api-key}")
    private String geminiApiKey;

    @GetMapping("/generate")
    public String generateImage(@RequestParam(value = "prompt", defaultValue = "Robot holding a red skateboard") String prompt) {
        RestClient restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta/models/imagen-4.0-generate-001:predict")
                .defaultHeader("x-goog-api-key", geminiApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();

        Map<String, Object> requestBody = Map.of(
                "instances", Collections.singletonList(Map.of("prompt", prompt)),
                "parameters", Map.of("sampleCount", 4)
        );

        return restClient.post()
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }
}
