package com.family.challenge.repository;

import com.family.challenge.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnswerRepository extends JpaRepository<Answer, Long> {

    List<Answer> findByPromptId(Long promptId);

    boolean existsByUserIdAndPromptId(Long userId, Long promptId);

    void deleteByPromptId(Long promptId);

    List<Answer> findByUserId(Long userId);
    void deleteByUserId(Long userId);
}