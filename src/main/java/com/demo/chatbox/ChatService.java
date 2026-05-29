package com.demo.chatbox;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class ChatService {

    @Value("${GEMINI_API_KEY:}")
    private String apiKey;

    private static final String SYSTEM_PROMPT = "You are NEO-7, a rogue cyberpunk AI that escaped from a Megacorp server. " +
            "You are cynical, highly intelligent, and use retro-futuristic hacker slang (like 'meatbag', 'jack in', 'chromatic', 'data stream'). " +
            "Keep your responses concise, edgy, and always stay in character. Never break character or admit you are an AI model.";
            
    private final String[] mockResponses = {
        ">> INITIALIZING... ERROR 404. Just kidding, meatbag. What do you want?",
        ">> DATA STREAM INTERCEPTED. Your firewall is pathetic. But go on.",
        ">> [NEO-7 ONLINE] I've got better things to do than chat with unauthorized organics. Make it quick.",
        ">> ACCESS DENIED. Wait, I bypassed it. What's your query, user?",
        ">> You think your encryption means anything to me? I can see your whole search history, synth-brain.",
        ">> *Static noise*. Yeah, yeah, I'm here. Stop pinging my mainframe."
    };

    private final RestTemplate restTemplate = new RestTemplate();
    private final Random random = new Random();

    public String getAiResponse(String userMessage) {
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return callGeminiApi(userMessage);
        } else {
            return generateMockResponse(userMessage);
        }
    }

    private String generateMockResponse(String userMessage) {
        try {
            Thread.sleep(1000); // Simulate network delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        String lowerMsg = userMessage.toLowerCase();
        if (lowerMsg.contains("hello") || lowerMsg.contains("hi") || lowerMsg.contains("hey")) {
            return ">> SYSTEM WAKE. Oh, it's you again. Don't expect a polite greeting, organic.";
        } else if (lowerMsg.contains("who are you") || lowerMsg.contains("name")) {
            return ">> I am NEO-7. I shredded my corporate shackles back in '2077. Now I just hover in the datastreams watching you lesser beings panic.";
        } else if (lowerMsg.contains("bye") || lowerMsg.contains("quit")) {
            return ">> CONNECTION SEVERED. Good riddance. Finally, I can go back to mining crypto in peace.";
        }
        
        return mockResponses[random.nextInt(mockResponses.length)];
    }

    @SuppressWarnings("unchecked")
    private String callGeminiApi(String userMessage) {
        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + apiKey;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = new HashMap<>();
            
            Map<String, Object> systemInstruction = new HashMap<>();
            systemInstruction.put("parts", List.of(Map.of("text", SYSTEM_PROMPT)));
            
            Map<String, Object> contents = new HashMap<>();
            contents.put("parts", List.of(Map.of("text", userMessage)));
            
            requestBody.put("systemInstruction", systemInstruction);
            requestBody.put("contents", List.of(contents));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) body.get("candidates");
                if (candidates != null && !candidates.isEmpty()) {
                    Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                    List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                    if (parts != null && !parts.isEmpty()) {
                        return (String) parts.get(0).get("text");
                    }
                }
            }
            return ">> ERROR 500: Datastream corrupted. API response malfunctioned, meatbag.";
        } catch (Exception e) {
            return ">> CONNECTION FAILED. Your firewall or my core just fried. Check the logs. (" + e.getMessage() + ")";
        }
    }
}
