package com.leaderboard.leaderboardservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LeaderboardEntry {

    private String userId;
    private Double score;
    private Long rank;
}
