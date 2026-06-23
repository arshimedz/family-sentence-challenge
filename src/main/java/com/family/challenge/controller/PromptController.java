package com.family.challenge.controller;

import com.family.challenge.dto.PromptRequest;
import com.family.challenge.dto.PromptResponse;
import com.family.challenge.service.PromptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prompts")
@CrossOrigin(origins = "*")
public class PromptController {

    @Autowired
    private PromptService promptService;

    @PostMapping
    public ResponseEntity<PromptResponse> createPrompt(@RequestBody PromptRequest request) {
        return ResponseEntity.ok(promptService.createPrompt(request));
    }

    @GetMapping
    public ResponseEntity<List<PromptResponse>> getAllPrompts() {
        return ResponseEntity.ok(promptService.getAllPrompts());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletePrompt(
            @PathVariable Long id,
            @RequestParam String requestingUsername) {
        if (!"arshimedzgoat".equals(requestingUsername)) {
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        }
        promptService.deletePrompt(id);
        return ResponseEntity.ok(Map.of("message", "Prompt deleted successfully"));
    }
}