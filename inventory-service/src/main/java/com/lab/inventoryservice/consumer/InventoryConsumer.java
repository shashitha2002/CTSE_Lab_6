package com.lab.inventoryservice.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class InventoryConsumer {

    private static final Logger log = LoggerFactory.getLogger(InventoryConsumer.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "order-topic", groupId = "inventory-group")
    public void consumeOrderEvent(ConsumerRecord<String, String> record) {
        try {
            log.info("═══════════════════════════════════════════════════");
            log.info("📦 INVENTORY SERVICE — Received Order Event");
            log.info("═══════════════════════════════════════════════════");
            log.info("  Topic     : {}", record.topic());
            log.info("  Partition : {}", record.partition());
            log.info("  Offset    : {}", record.offset());
            log.info("  Key       : {}", record.key());
            log.info("  Timestamp : {}", record.timestamp());

            // Parse the JSON payload
            JsonNode order = objectMapper.readTree(record.value());
            String orderId = order.get("orderId").asText();
            String item = order.get("item").asText();
            int quantity = order.get("quantity").asInt();

            log.info("  Order ID  : {}", orderId);
            log.info("  Item      : {}", item);
            log.info("  Quantity  : {}", quantity);
            log.info("  ✅ Stock updated: Deducted {} unit(s) of '{}'", quantity, item);
            log.info("═══════════════════════════════════════════════════");

        } catch (Exception e) {
            log.error("❌ Error processing order event: {}", e.getMessage(), e);
        }
    }
}
