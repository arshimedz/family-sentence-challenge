package com.family.challenge.controller;

import com.family.challenge.dto.AnswerRequest;
import com.family.challenge.dto.AnswerResponse;
import com.family.challenge.service.AnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
}
