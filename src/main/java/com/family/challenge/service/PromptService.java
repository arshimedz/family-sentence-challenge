package com.family.challenge.service;

import com.family.challenge.dto.PromptRequest;
import com.family.challenge.dto.PromptResponse;
import com.family.challenge.entity.Prompt;
import com.family.challenge.repository.AnswerRepository;
import com.family.challenge.repository.PromptRepository;
import com.family.challenge.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PromptService {

    @Autowired
    private PromptRepository promptRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private VoteRepository voteRepository;

    public PromptResponse createPrompt(PromptRequest request) {
        if (request.getQuestion() == null || request.getQuestion().isBlank()) {
            throw new IllegalArgumentException("Question is required");
        }
        Prompt prompt = new Prompt(request.getQuestion());
        Prompt saved = promptRepository.save(prompt);
        return toResponse(saved);
    }

    public List<PromptResponse> getAllPrompts() {
        return promptRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deletePrompt(Long promptId) {
        Prompt prompt = promptRepository.findById(promptId)
                .orElseThrow(() -> new IllegalArgumentException("Prompt not found"));
        voteRepository.deleteByAnswer_Prompt_Id(promptId);
        answerRepository.deleteByPromptId(promptId);
        promptRepository.delete(prompt);
    }

    private PromptResponse toResponse(Prompt prompt) {
        return new PromptResponse(prompt.getId(), prompt.getQuestion(), prompt.getCreatedAt());
    }
}