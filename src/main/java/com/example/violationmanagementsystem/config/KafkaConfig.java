package com.example.violationmanagementsystem.config;

import com.example.violationmanagementsystem.exception.InvalidViolationMessageException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;

@Configuration
public class KafkaConfig {


    // @Bean
    // public RecordMessageConverter kafkaMessageConverter() { return new StringJacksonJsonMessageConverter(); }


    // Creates the DLT on startup (via Spring Boot's KafkaAdmin)
    @Bean
    public NewTopic violationsDlt() {
        return TopicBuilder.name("violations.DLT").partitions(3).replicas(1).build();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaOperations<?, ?> kafkaTemplate) {

        // After retries run out (or right away for non-retryable errors): publish the record to the DLT
        DefaultErrorHandler handler = buildErrorHandler(kafkaTemplate);

        // Permanent errors: retrying can't help, go straight to the DLT
        handler.addNotRetryableExceptions(
                InvalidViolationMessageException.class
        );

        return handler;
    }

    private static @NonNull DefaultErrorHandler buildErrorHandler(KafkaOperations<?, ?> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, ex) -> new TopicPartition(record.topic() + ".DLT", -1) // -1 = let Kafka pick the partition
        );

        // Temporary errors: 3 retries, waiting 1s, 2s, 4s (capped at 10s)
        ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(3);
        backOff.setInitialInterval(1_000);
        backOff.setMultiplier(2.0);
        backOff.setMaxInterval(10_000);

        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, backOff);
        return handler;
    }


}
