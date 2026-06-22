package com.family.challenge.repository;

import com.family.challenge.entity.Prompt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PromptRepository extends JpaRepository<Prompt, Long> {

    List<Prompt> findAllByOrderByCreatedAtDesc();
}
