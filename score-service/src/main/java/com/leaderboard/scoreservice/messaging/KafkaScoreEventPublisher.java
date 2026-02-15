package com.leaderboard.scoreservice.messaging;

import com.leaderboard.scoreservice.event.ScoreEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaScoreEventPublisher implements ScoreEventPublisher {

    private static final String TOPIC = "score-topic";

    private final KafkaTemplate<String, ScoreEvent> kafkaTemplate;

    public KafkaScoreEventPublisher(KafkaTemplate<String, ScoreEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(ScoreEvent event) {
        kafkaTemplate.send(TOPIC, event.getUserId(), event);
    }
}
