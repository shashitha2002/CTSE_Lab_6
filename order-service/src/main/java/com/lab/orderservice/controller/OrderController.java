package com.lab.orderservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.orderservice.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private static final String TOPIC = "order-topic";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OrderController(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = new ObjectMapper();
    }
    @PostMapping
    public ResponseEntity<Map<String, String>> createOrder(@RequestBody Order order) {
        try {
            String orderJson = objectMapper.writeValueAsString(order);

            // Send asynchronously — kafkaTemplate.send() returns a CompletableFuture
            CompletableFuture<SendResult<String, String>> future =
                kafkaTemplate.send(TOPIC, order.orderId(), orderJson);

            // Add callback for logging (non-blocking)
            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("❌ Failed to publish order: {}", order.orderId(), ex);
                } else {
                    log.info("✅ Order published successfully: {} | Partition: {} | Offset: {}",
                        order.orderId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
                }
            });

            return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "message", "Order Created & Event Published",
                "orderId", order.orderId()
            ));

        } catch (Exception e) {
            log.error("Error creating order", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "status", "ERROR",
                "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Order Service is running!");
    }
}
