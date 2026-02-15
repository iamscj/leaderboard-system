package com.leaderboard.scoreservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic scoreTopic() {
        return new NewTopic("score-topic", 3, (short) 1);
    }
}
