package com.leaderboard.scoreservice.messaging;

import com.leaderboard.scoreservice.event.ScoreEvent;

public interface ScoreEventPublisher {

    void publish(ScoreEvent event);
}
