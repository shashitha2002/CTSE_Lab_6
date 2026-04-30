package com.lab.orderservice.model;

public record Order(
    String orderId,
    String item,
    int quantity
) {}
