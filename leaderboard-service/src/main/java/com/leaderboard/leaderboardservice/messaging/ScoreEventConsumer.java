package com.leaderboard.leaderboardservice.messaging;

import com.leaderboard.leaderboardservice.dto.LeaderboardEntry;
import com.leaderboard.leaderboardservice.event.ScoreEvent;
import com.leaderboard.leaderboardservice.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ScoreEventConsumer {

    private static final String LEADERBOARD_KEY = "leaderboard";

    private final LeaderboardService leaderboardService;
    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(
            topics = "score-topic",
            groupId = "leaderboard-group"
    )
    public void consume(ScoreEvent event) {
        leaderboardService.incrementScore(event.getUserId(), event.getScore());
    }
}
