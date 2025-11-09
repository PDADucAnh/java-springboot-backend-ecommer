package com.linhkien_pc.linhkien_pc_backend.chatbot.repository;

import com.linhkien_pc.linhkien_pc_backend.chatbot.entity.UserSpamScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserSpamScoreRepository extends JpaRepository<UserSpamScore, Long> {
    Optional<UserSpamScore> findByUserId(Long userId);
}