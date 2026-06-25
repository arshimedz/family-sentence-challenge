package com.family.challenge.repository;

import com.family.challenge.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VoteRepository extends JpaRepository<Vote, Long> {

    boolean existsByUserIdAndAnswer_Prompt_Id(Long userId, Long promptId);

    long countByAnswerId(Long answerId);

    void deleteByAnswerId(Long answerId);

    void deleteByAnswer_Prompt_Id(Long promptId);

    void deleteByUserId(Long userId);

    List<Vote> findByAnswerId(Long answerId);

    Vote findByUserIdAndAnswer_Prompt_Id(Long userId, Long promptId);

    void deleteByUserIdAndAnswer_Prompt_Id(Long userId, Long promptId);
}