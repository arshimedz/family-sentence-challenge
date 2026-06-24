package com.family.challenge.controller;

import com.family.challenge.dto.ResultResponse;
import com.family.challenge.dto.VoteRequest;
import com.family.challenge.service.VoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class VoteController {

    @Autowired
    private VoteService voteService;

    @PostMapping("/votes")
    public ResponseEntity<Map<String, String>> castVote(@RequestBody VoteRequest request) {
        voteService.castVote(request);
        return ResponseEntity.ok(Map.of("message", "Vote recorded successfully"));
    }

    @GetMapping("/prompts/{id}/results")
    public ResponseEntity<List<ResultResponse>> getResults(@PathVariable Long id) {
        return ResponseEntity.ok(voteService.getResults(id));
    }

    @GetMapping("/answers/{id}/voters")
    public ResponseEntity<List<String>> getVoters(@PathVariable Long id) {
        return ResponseEntity.ok(voteService.getVotersForAnswer(id));
    }
}