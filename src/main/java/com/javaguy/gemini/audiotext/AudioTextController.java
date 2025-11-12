package com.javaguy.gemini.audiotext;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

@RestController
@RequestMapping("/audiotext")
public class AudioTextController {

    @Value("${spring.ai.gemini.api-key}")
    private String geminiApiKey;

    @GetMapping("/generate-speech")
    public String generateSpeech(@RequestParam(value = "text", defaultValue = "Say cheerfully: Have a wonderful day!") String text) throws IOException {
        RestClient restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-preview-tts:generateContent")
                .defaultHeader("x-goog-api-key", geminiApiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();

        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", text)
                        })
                },
                "generationConfig", Map.of(
                        "responseModalities", new String[]{"AUDIO"},
                        "speechConfig", Map.of(
                                "voiceConfig", Map.of("prebuiltVoiceConfig", Map.of("voiceName", "Kore"))
                        )
                ),
                "model", "gemini-2.5-flash-preview-tts"
        );

        String responseBody = restClient.post()
                .body(requestBody)
                .retrieve()
                .body(String.class);

        String audioBase64 = new JSONObject(responseBody)
                .getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts").getJSONObject(0)
                .getJSONObject("inlineData").getString("data");

        byte[] audioBytes = Base64.getDecoder().decode(audioBase64);

        // Define audio format for WAV (assuming 24000 Hz, 16-bit, mono, signed, little-endian PCM)
        AudioFormat format = new AudioFormat(24000, 16, 1, true, false);
        File wavFile = new File("output.wav");

        try (AudioInputStream ais = new AudioInputStream(
                new ByteArrayInputStream(audioBytes), format, audioBytes.length / format.getFrameSize())) {
            AudioSystem.write(ais, AudioFileFormat.Type.WAVE, wavFile);
        }

        return "Audio file generated: " + wavFile.getName();
    }
}
