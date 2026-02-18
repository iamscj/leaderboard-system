package com.leaderboard.leaderboardservice.controller;

import com.leaderboard.leaderboardservice.dto.LeaderboardEntry;
import com.leaderboard.leaderboardservice.service.LeaderboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/leaderboard")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @GetMapping("/top")
    public ResponseEntity<List<LeaderboardEntry>> getTop(
            @RequestParam(defaultValue = "10") int limit
    ) {
        List<LeaderboardEntry> result = leaderboardService.getTop(limit);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/rank/{userId}")
    public ResponseEntity<?> getRank(@PathVariable String userId) {

        return leaderboardService.getRank(userId)
                .<ResponseEntity<?>>map(rank ->
                        ResponseEntity.ok().body(
                                new RankResponse(userId, rank + 1)
                        )
                )
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    record RankResponse(String userId, Long rank) {}
}
