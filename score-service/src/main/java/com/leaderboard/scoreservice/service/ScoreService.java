package com.leaderboard.scoreservice.service;

import com.leaderboard.scoreservice.entity.Score;
import com.leaderboard.scoreservice.event.ScoreEvent;
import com.leaderboard.scoreservice.messaging.ScoreEventPublisher;
import com.leaderboard.scoreservice.repository.ScoreRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class ScoreService {

    private final ScoreRepository scoreRepository;
    private final ScoreEventPublisher eventPublisher;

    public ScoreService(ScoreRepository scoreRepository,
                        ScoreEventPublisher eventPublisher) {
        this.scoreRepository = scoreRepository;
        this.eventPublisher = eventPublisher;
    }

    public Score submitScore(String userId, Long scoreValue) {
        Score score = Score.builder()
                .userId(userId)
                .score(scoreValue)
                .createdAt(Instant.now())
                .build();

        Score saved = scoreRepository.save(score);

        ScoreEvent event = new ScoreEvent(
                userId,
                scoreValue,
                Instant.now()
        );

        eventPublisher.publish(event);

        return saved;
    }
}
