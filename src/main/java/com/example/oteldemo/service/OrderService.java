package com.example.oteldemo.service;

import io.micrometer.core.instrument.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Simulates order processing.
 *
 * Metrics  — Counter, Timer, Gauge via Micrometer
 * Logging  — Structured JSON via SLF4J + Logback + Loki4j → Loki
 *
 * MDC fields added to every log line within placeOrder():
 *   orderId, category, currency, amountCents
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private static final String[] CATEGORIES = {"electronics", "clothing", "books", "food"};
    private static final String[] CURRENCIES  = {"USD", "EUR", "SEK"};

    private final MeterRegistry registry;
    private final AtomicLong activeOrders = new AtomicLong(0);

    public OrderService(MeterRegistry registry) {
        this.registry = registry;
        Gauge.builder("orders.active", activeOrders, AtomicLong::get)
                .description("Orders currently being processed")
                .register(registry);
    }

    public record OrderResult(String orderId, String category, long processingMs, long amountCents) {}

    public OrderResult placeOrder() {
        String category = CATEGORIES[ThreadLocalRandom.current().nextInt(CATEGORIES.length)];
        String currency  = CURRENCIES[ThreadLocalRandom.current().nextInt(CURRENCIES.length)];
        long   amount    = ThreadLocalRandom.current().nextLong(500, 50_000);
        String orderId   = "ORD-" + System.nanoTime();

        // MDC fields are included automatically in every JSON log line
        MDC.put("orderId",     orderId);
        MDC.put("category",    category);
        MDC.put("currency",    currency);
        MDC.put("amountCents", String.valueOf(amount));

        Tags tags = Tags.of("category", category, "currency", currency);
        activeOrders.incrementAndGet();
        long start = System.currentTimeMillis();

        try {
            log.info("Order received");

            long workMs = ThreadLocalRandom.current().nextLong(5, 300);
            Thread.sleep(workMs);
            long elapsed = System.currentTimeMillis() - start;

            // Metrics
            Counter.builder("orders.created")
                    .description("Total orders created")
                    .tags(tags)
                    .register(registry)
                    .increment();

            Timer.builder("orders.processing")
                    .description("Order processing latency")
                    .tags(tags)
                    .publishPercentiles(0.5, 0.95, 0.99)
                    .publishPercentileHistogram()
                    .register(registry)
                    .record(elapsed, TimeUnit.MILLISECONDS);

            Counter.builder("orders.revenue.cents")
                    .description("Total revenue in cents")
                    .tags(Tags.of("currency", currency))
                    .register(registry)
                    .increment(amount);

            MDC.put("processingMs", String.valueOf(elapsed));
            log.info("Order completed");

            return new OrderResult(orderId, category, elapsed, amount);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Order processing interrupted", e);

            Counter.builder("orders.errors")
                    .description("Total order errors")
                    .tags(Tags.of("reason", "interrupted"))
                    .register(registry)
                    .increment();

            throw new RuntimeException("Order processing interrupted", e);
        } finally {
            activeOrders.decrementAndGet();
            MDC.clear(); // always clean up MDC
        }
    }
}
