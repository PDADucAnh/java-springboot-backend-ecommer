package com.linhkien_pc.linhkien_pc_backend.chatbot.service;

import com.linhkien_pc.linhkien_pc_backend.chatbot.entity.UserSpamScore;
import com.linhkien_pc.linhkien_pc_backend.chatbot.repository.UserSpamScoreRepository;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class SpamClassifierService {

    private final UserSpamScoreRepository spamScoreRepository;
    private static final int SPAM_THRESHOLD_PER_MINUTE = 10; // Ngưỡng: 10 tin/phút

    @Transactional
    public boolean isSpam(User user, String message) {
        if (user == null) {
            return false; // Bỏ qua kiểm tra spam cho khách
        }

        UserSpamScore score = spamScoreRepository.findByUserId(user.getId())
                .orElseGet(() -> UserSpamScore.builder().user(user).messageCount(0).build());

        // 1. Kiểm tra nội dung (Đơn giản)
        if (message.contains("http://") || message.contains("www.")) {
             score.setFlaggedAsSpam(true);
             spamScoreRepository.save(score);
             return true;
        }

        // 2. Kiểm tra tần suất (Frequency Check)
        if (score.getLastMessageAt() != null) {
            long secondsSinceLastMessage = ChronoUnit.SECONDS.between(score.getLastMessageAt(), ZonedDateTime.now());
            if (secondsSinceLastMessage < (60.0 / SPAM_THRESHOLD_PER_MINUTE)) {
                // Nếu gửi tin nhắn quá nhanh (VD: < 6 giây)
                score.setFlaggedAsSpam(true);
                spamScoreRepository.save(score);
                return true;
            }
        }

        score.setMessageCount(score.getMessageCount() + 1);
        score.setLastMessageAt(ZonedDateTime.now());
        score.setFlaggedAsSpam(false);
        spamScoreRepository.save(score);
        return false;
    }
}