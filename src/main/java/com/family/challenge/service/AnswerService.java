package com.family.challenge.service;

import org.springframework.transaction.annotation.Transactional;
import com.family.challenge.dto.AnswerRequest;
import com.family.challenge.dto.AnswerResponse;
import com.family.challenge.entity.Answer;
import com.family.challenge.entity.Prompt;
import com.family.challenge.entity.User;
import com.family.challenge.repository.AnswerRepository;
import com.family.challenge.repository.PromptRepository;
import com.family.challenge.repository.UserRepository;
import com.family.challenge.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Transactional
@Service
public class AnswerService {

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PromptRepository promptRepository;

    @Autowired
    private VoteRepository voteRepository;

    public AnswerResponse submitAnswer(AnswerRequest request) {
        if (request.getText() == null || request.getText().isBlank()) {
            throw new IllegalArgumentException("Answer text is required");
        }
        if (request.getUserId() == null || request.getPromptId() == null) {
            throw new IllegalArgumentException("userId and promptId are required");
        }
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Prompt prompt = promptRepository.findById(request.getPromptId())
                .orElseThrow(() -> new IllegalArgumentException("Prompt not found"));
        if (answerRepository.existsByUserIdAndPromptId(user.getId(), prompt.getId())) {
            throw new IllegalArgumentException("You already submitted an answer for this prompt");
        }
        Answer answer = new Answer(request.getText(), user, prompt);
        Answer saved = answerRepository.save(answer);
        return toResponse(saved);
    }

    public List<AnswerResponse> getAnswersForPrompt(Long promptId) {
        return answerRepository.findByPromptId(promptId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public void deleteAnswer(Long answerId) {
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new IllegalArgumentException("Answer not found"));
        voteRepository.deleteByAnswerId(answerId);
        answerRepository.delete(answer);
    }

    private AnswerResponse toResponse(Answer answer) {
        User user = userRepository.findById(answer.getUser().getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Prompt prompt = promptRepository.findById(answer.getPrompt().getId())
                .orElseThrow(() -> new IllegalArgumentException("Prompt not found"));
        return new AnswerResponse(
                answer.getId(),
                answer.getText(),
                user.getId(),
                user.getUsername(),
                prompt.getId()
        );
    }
}