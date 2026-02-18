package com.leaderboard.leaderboardservice.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LeaderboardUpdatedEvent {

    private final String userId;
    private final Double newScore;
}
