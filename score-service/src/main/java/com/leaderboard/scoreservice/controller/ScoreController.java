package com.leaderboard.scoreservice.controller;

import com.leaderboard.scoreservice.dto.SubmitScoreRequest;
import com.leaderboard.scoreservice.entity.Score;
import com.leaderboard.scoreservice.service.ScoreService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/score")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @PostMapping
    public ResponseEntity<Score> submitScore(
            @Valid @RequestBody SubmitScoreRequest request) {

        Score saved = scoreService.submitScore(
                request.getUserId(),
                request.getScore()
        );

        return ResponseEntity.ok(saved);
    }
}
