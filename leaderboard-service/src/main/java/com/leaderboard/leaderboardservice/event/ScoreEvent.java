package com.leaderboard.leaderboardservice.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ScoreEvent {

    private String userId;
    private Long score;
    private Instant timestamp;
}
