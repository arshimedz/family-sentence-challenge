package com.family.challenge.service;

import com.family.challenge.dto.ResultResponse;
import com.family.challenge.dto.VoteRequest;
import com.family.challenge.entity.Answer;
import com.family.challenge.entity.User;
import com.family.challenge.entity.Vote;
import com.family.challenge.repository.AnswerRepository;
import com.family.challenge.repository.UserRepository;
import com.family.challenge.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VoteService {

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AnswerRepository answerRepository;

    public void castVote(VoteRequest request) {
        if (request.getUserId() == null || request.getAnswerId() == null) {
            throw new IllegalArgumentException("userId and answerId are required");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Answer answer = answerRepository.findById(request.getAnswerId())
                .orElseThrow(() -> new IllegalArgumentException("Answer not found"));

        Long promptId = answer.getPrompt().getId();

        // Rule: one vote per user per prompt (across all answers to that prompt).
        if (voteRepository.existsByUserIdAndAnswer_Prompt_Id(user.getId(), promptId)) {
            throw new IllegalArgumentException("You already voted for this prompt");
        }

        Vote vote = new Vote(user, answer);
        voteRepository.save(vote);
    }

    public List<ResultResponse> getResults(Long promptId) {
        List<Answer> answers = answerRepository.findByPromptId(promptId);

        List<ResultResponse> results = answers.stream()
                .map(answer -> new ResultResponse(
                        answer.getId(),
                        answer.getText(),
                        answer.getUser().getUsername(),
                        voteRepository.countByAnswerId(answer.getId())
                ))
                .sorted(Comparator.comparingLong(ResultResponse::getVoteCount).reversed())
                .collect(Collectors.toList());

        // Assign 1st, 2nd, 3rd... place based on the sorted order.
        for (int i = 0; i < results.size(); i++) {
            results.get(i).setRank(i + 1);
        }

        return results;
    }
}
