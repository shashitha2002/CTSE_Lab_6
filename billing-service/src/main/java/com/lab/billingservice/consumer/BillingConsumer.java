package com.lab.billingservice.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class BillingConsumer {

    private static final Logger log = LoggerFactory.getLogger(BillingConsumer.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "order-topic", groupId = "billing-group")
    public void consumeOrderEvent(ConsumerRecord<String, String> record) {
        try {
            log.info("═══════════════════════════════════════════════════");
            log.info("💰 BILLING SERVICE — Received Order Event");
            log.info("═══════════════════════════════════════════════════");
            log.info("  Topic     : {}", record.topic());
            log.info("  Partition : {}", record.partition());
            log.info("  Offset    : {}", record.offset());

            // Parse the JSON payload
            JsonNode order = objectMapper.readTree(record.value());
            String orderId = order.get("orderId").asText();
            String item = order.get("item").asText();
            int quantity = order.get("quantity").asInt();

            // === BUSINESS LOGIC: Generate Invoice ===
            String invoiceId = "INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

            log.info("  ┌─────────────── INVOICE ───────────────┐");
            log.info("  │ Invoice ID : {}                  │", invoiceId);
            log.info("  │ Order ID   : {}                       │", orderId);
            log.info("  │ Item       : {}                       │", item);
            log.info("  │ Quantity   : {}                            │", quantity);
            log.info("  │ Generated  : {} │", timestamp);
            log.info("  └────────────────────────────────────────┘");
            log.info("  ✅ Invoice generated successfully!");
            log.info("═══════════════════════════════════════════════════");

        } catch (Exception e) {
            log.error("❌ Error generating invoice: {}", e.getMessage(), e);
        }
    }
}
