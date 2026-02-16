package com.leaderboard.leaderboardservice.messaging;

import com.leaderboard.leaderboardservice.event.ScoreEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class ScoreEventConsumer {

    private static final String LEADERBOARD_KEY = "leaderboard";

    private final RedisTemplate<String, String> redisTemplate;

    public ScoreEventConsumer(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @KafkaListener(
            topics = "score-topic",
            groupId = "leaderboard-group"
    )
    public void consume(ScoreEvent event) {

        System.out.println("Processing event for user: " + event.getUserId());

        // ZINCRBY leaderboard <delta> <userId>
        Double newScore = redisTemplate.opsForZSet()
                .incrementScore(
                        LEADERBOARD_KEY,
                        event.getUserId(),
                        event.getScore()
                );

        System.out.println("New total score: " + newScore);
    }
}
