package com.leaderboard.leaderboardservice.messaging;

import com.leaderboard.leaderboardservice.event.ScoreEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ScoreEventConsumer {

    @KafkaListener(
            topics = "score-topic",
            groupId = "leaderboard-group"
    )
    public void consume(ScoreEvent event) {

        System.out.println("Received event:");
        System.out.println("User: " + event.getUserId());
        System.out.println("Score: " + event.getScore());
        System.out.println("Timestamp: " + event.getTimestamp());
    }
}
