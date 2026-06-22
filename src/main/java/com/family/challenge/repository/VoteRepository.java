package com.family.challenge.repository;

import com.family.challenge.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoteRepository extends JpaRepository<Vote, Long> {

    // Walks the relationship Vote -> Answer -> Prompt to check
    // whether this user has already voted on ANY answer for this prompt.
    boolean existsByUserIdAndAnswer_Prompt_Id(Long userId, Long promptId);

    long countByAnswerId(Long answerId);
}
