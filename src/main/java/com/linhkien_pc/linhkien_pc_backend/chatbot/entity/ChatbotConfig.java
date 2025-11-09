package com.linhkien_pc.linhkien_pc_backend.chatbot.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "chatbot_config")
public class ChatbotConfig {

    @Id
    private String configKey; // Ví dụ: "GLOBAL_STATUS", "SPAM_THRESHOLD"

    private String configValue;
    private String description;
}