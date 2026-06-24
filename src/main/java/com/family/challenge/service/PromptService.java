package com.family.challenge.service;

import com.family.challenge.dto.PromptRequest;
import com.family.challenge.dto.PromptResponse;
import com.family.challenge.entity.Prompt;
import com.family.challenge.entity.User;
import com.family.challenge.repository.AnswerRepository;
import com.family.challenge.repository.PromptRepository;
import com.family.challenge.repository.UserRepository;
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

    @Autowired
    private UserRepository userRepository;

    public PromptResponse createPrompt(PromptRequest request) {
        if (request.getQuestion() == null || request.getQuestion().isBlank()) {
            throw new IllegalArgumentException("Question is required");
        }
        Prompt prompt = new Prompt(request.getQuestion());
        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId()).orElse(null);
            prompt.setCreatedBy(user);
        }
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
        String createdBy = prompt.getCreatedBy() != null ? prompt.getCreatedBy().getUsername() : "unknown";
        return new PromptResponse(prompt.getId(), prompt.getQuestion(), prompt.getCreatedAt(), createdBy);
    }
}