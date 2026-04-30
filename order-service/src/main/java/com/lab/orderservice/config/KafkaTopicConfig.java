package com.lab.orderservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Kafka Topic Configuration
 * 
 * CONCEPT: TOPICS, PARTITIONS, AND REPLICAS
 * 
 * A TOPIC is a named stream of events (like "order-topic").
 * 
 * PARTITIONS split a topic across multiple brokers for parallelism.
 *   - Think of partitions as lanes on a highway.
 *   - More partitions = more consumers can read in parallel.
 *   - Messages within a partition are strictly ordered.
 *   - Messages across partitions have NO ordering guarantee.
 *   
 *   Example: If "order-topic" has 3 partitions:
 *     Partition 0: [Order-1, Order-4, Order-7, ...]
 *     Partition 1: [Order-2, Order-5, Order-8, ...]
 *     Partition 2: [Order-3, Order-6, Order-9, ...]
 * 
 * REPLICAS are copies of partitions on different brokers for fault tolerance.
 *   - Replication factor of 3 means each partition exists on 3 brokers.
 *   - If one broker dies, data is still available on the other 2.
 *   - We use 1 here because we only have 1 broker in our lab.
 */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic orderTopic() {
        return new NewTopic(
            "order-topic",  // Topic name
            3,              // Number of partitions (parallelism)
            (short) 1       // Replication factor (1 for single-broker lab)
        );
    }
}
