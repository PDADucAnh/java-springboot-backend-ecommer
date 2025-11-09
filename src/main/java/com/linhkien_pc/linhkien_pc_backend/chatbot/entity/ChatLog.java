package com.linhkien_pc.linhkien_pc_backend.chatbot.entity;

import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.ZonedDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "chat_logs")
public class ChatLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user; // Có thể null nếu là khách

    @Lob
    private String userMessage;

    @Lob
    private String botResponse;

    private String intentDetected; // Ý định (VD: CHECK_ORDER)
    private boolean wasFlaggedAsSpam; // Tin nhắn này có bị đánh dấu là spam không

    private ZonedDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = ZonedDateTime.now();
    }
}