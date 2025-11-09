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
@Table(name = "user_spam_scores")
public class UserSpamScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private int messageCount; // Tổng số tin nhắn
    private ZonedDateTime lastMessageAt; // Thời điểm tin nhắn cuối
    private boolean isFlaggedAsSpam; // Bị đánh dấu là spam
}