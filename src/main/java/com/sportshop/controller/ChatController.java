package com.sportshop.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin
public class ChatController {

    @Value("${openai.api.key}")
    private String apiKey;

    @PostMapping
    public String chat(@RequestBody Map<String, String> body) {

        String message = body.get("message");

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> payload = new HashMap<>();
        payload.put("model", "gpt-4.1-mini");

        List<Map<String, String>> input = new ArrayList<>();
        input.add(Map.of(
                "role", "system",
                "content", "Bạn là nhân viên tư vấn cửa hàng SportShop, trả lời ngắn gọn, thân thiện."
        ));
        input.add(Map.of(
                "role", "user",
                "content", message
        ));

        payload.put("input", input);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(payload, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "https://api.openai.com/v1/responses",
                entity,
                Map.class
        );

        // Lấy nội dung trả lời
        Map output = (Map) ((List) response.getBody().get("output")).get(0);
        List content = (List) output.get("content");
        Map text = (Map) content.get(0);

        return text.get("text").toString();
    }
}