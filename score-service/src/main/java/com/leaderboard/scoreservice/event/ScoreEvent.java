package com.leaderboard.scoreservice.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.Instant;

@Getter
@RequiredArgsConstructor
public class ScoreEvent {

    private final String userId;
    private final Long score;
    private final Instant timestamp;
}
