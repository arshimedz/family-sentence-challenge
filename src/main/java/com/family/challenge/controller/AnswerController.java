package com.family.challenge.controller;

import com.family.challenge.dto.AnswerRequest;
import com.family.challenge.dto.AnswerResponse;
import com.family.challenge.service.AnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AnswerController {

    @Autowired
    private AnswerService answerService;

    @PostMapping("/answers")
    public ResponseEntity<AnswerResponse> submitAnswer(@RequestBody AnswerRequest request) {
        return ResponseEntity.ok(answerService.submitAnswer(request));
    }

    @GetMapping("/prompts/{id}/answers")
    public ResponseEntity<List<AnswerResponse>> getAnswersForPrompt(@PathVariable Long id) {
        return ResponseEntity.ok(answerService.getAnswersForPrompt(id));
    }

    @DeleteMapping("/answers/{id}")
    public ResponseEntity<Map<String, String>> deleteAnswer(
            @PathVariable Long id,
            @RequestParam String requestingUsername) {
        if (!"arshimedzgoat".equals(requestingUsername)) {
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        }
        answerService.deleteAnswer(id);
        return ResponseEntity.ok(Map.of("message", "Answer deleted successfully"));
    }
}