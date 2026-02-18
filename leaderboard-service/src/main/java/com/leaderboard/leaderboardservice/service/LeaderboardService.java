package com.leaderboard.leaderboardservice.service;

import com.leaderboard.leaderboardservice.dto.LeaderboardEntry;
import com.leaderboard.leaderboardservice.event.LeaderboardUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private static final String LEADERBOARD_KEY = "leaderboard";

    private final RedisTemplate<String, String> redisTemplate;
    private final ApplicationEventPublisher eventPublisher;

    public List<LeaderboardEntry> getTop(int limit) {

        Set<String> users = redisTemplate.opsForZSet()
                .reverseRange(LEADERBOARD_KEY, 0, limit - 1);

        List<LeaderboardEntry> result = new ArrayList<>();

        if (users != null) {
            for (String user : users) {
                Double score = redisTemplate.opsForZSet()
                        .score(LEADERBOARD_KEY, user);

                Long rank = redisTemplate.opsForZSet()
                        .reverseRank(LEADERBOARD_KEY, user);

                result.add(new LeaderboardEntry(user, score, rank));
            }
        }

        return result;
    }

    public Optional<Long> getRank(String userId) {
        Long rank = redisTemplate.opsForZSet()
                .reverseRank(LEADERBOARD_KEY, userId);

        return Optional.ofNullable(rank);
    }

    public void incrementScore(String userId, Long delta) {
        Double newScore = redisTemplate.opsForZSet()
                .incrementScore(LEADERBOARD_KEY, userId, delta);

        eventPublisher.publishEvent(
                new LeaderboardUpdatedEvent(userId, newScore)
        );
    }
}
