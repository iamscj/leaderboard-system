package com.leaderboard.scoreservice.service;

import com.leaderboard.scoreservice.entity.Score;
import com.leaderboard.scoreservice.repository.ScoreRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class ScoreService {

    private final ScoreRepository scoreRepository;

    public ScoreService(ScoreRepository scoreRepository) {
        this.scoreRepository = scoreRepository;
    }

    public Score submitScore(String userId, Long scoreValue) {
        Score score = Score.builder()
                .userId(userId)
                .score(scoreValue)
                .createdAt(Instant.now())
                .build();

        return scoreRepository.save(score);
    }
}
