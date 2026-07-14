package com.example.oteldemo.config;

import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmHeapPressureMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmThreadMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import io.micrometer.core.instrument.binder.system.UptimeMetrics;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    /**
     * Register standard JVM + system binders — memory, GC, threads, CPU, uptime.
     * Spring Boot auto-wires these into the MeterRegistry automatically.
     */
    @Bean
    public JvmMemoryMetrics jvmMemoryMetrics() { return new JvmMemoryMetrics(); }

    @Bean
    public JvmGcMetrics jvmGcMetrics() { return new JvmGcMetrics(); }

    @Bean
    public JvmHeapPressureMetrics jvmHeapPressureMetrics() { return new JvmHeapPressureMetrics(); }

    @Bean
    public JvmThreadMetrics jvmThreadMetrics() { return new JvmThreadMetrics(); }

    @Bean
    public ProcessorMetrics processorMetrics() { return new ProcessorMetrics(); }

    @Bean
    public UptimeMetrics uptimeMetrics() { return new UptimeMetrics(); }
}
