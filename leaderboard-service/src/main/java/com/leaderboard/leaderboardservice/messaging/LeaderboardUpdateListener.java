package com.leaderboard.leaderboardservice.messaging;

import com.leaderboard.leaderboardservice.dto.LeaderboardEntry;
import com.leaderboard.leaderboardservice.event.LeaderboardUpdatedEvent;
import com.leaderboard.leaderboardservice.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LeaderboardUpdateListener {

    private final LeaderboardService leaderboardService;
    private final SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void handleLeaderboardUpdate(LeaderboardUpdatedEvent event) {
        List<LeaderboardEntry> topUsers =
                leaderboardService.getTop(10);

        messagingTemplate.convertAndSend(
                "/topic/leaderboard",
                topUsers
        );
    }
}
