package com.linhkien_pc.linhkien_pc_backend.chatbot.repository;

import com.linhkien_pc.linhkien_pc_backend.chatbot.entity.ChatLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatLogRepository extends JpaRepository<ChatLog, Long> {
}