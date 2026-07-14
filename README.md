# OTel Demo – Spring Boot + OpenTelemetry

A self-contained demo of **OpenTelemetry metrics, traces, and logs** from a
Spring Boot 3 application, visualised in Grafana with Jaeger for distributed
tracing.

## Architecture

```
┌─────────────────────────┐   OTLP/HTTP    ┌────────────────────────┐
│  Spring Boot App :8080  │ ─────────────► │  OTel Collector :4318  │
│                         │                │                        │
│  OrderService           │                │  Receivers: otlp       │
│  ├─ orders.created      │                │  Processors: batch,    │
│  ├─ orders.processing_ms│                │    resource,           │
│  ├─ orders.active       │                │    memory_limiter      │
│  └─ orders.revenue      │                │  Exporters:            │
│                         │                │  ├─ prometheus :9090   │
│  SystemMetricsService   │                │  ├─ jaeger             │
│  ├─ system.cpu.load     │                │  └─ debug (stdout)     │
│  ├─ jvm.memory.used     │                └────────┬───────────────┘
│  └─ jvm.memory.max      │                         │
└─────────────────────────┘              ┌───────────▼──────────┐
                                         │   Prometheus :9091   │
                                         └───────────┬──────────┘
                                                     │
                                         ┌───────────▼──────────┐
                                         │    Grafana :3000     │
                                         │  (pre-built dashboard│
                                         │   + Jaeger datasource│
                                         └──────────────────────┘
```

## Quick start

```bash
# 1. Clone / enter the project
cd otel-demo

# 2. Start everything (first run builds the app image)
docker compose up --build

# 3. Open UIs
open http://localhost:3000   # Grafana  – admin / admin
open http://localhost:16686  # Jaeger UI
open http://localhost:9091   # Prometheus

# 4. Trigger an order manually
curl -X POST http://localhost:8080/api/orders
```

> The scheduler fires 1–5 orders every 5 seconds automatically, so dashboards
> populate without any manual requests.

## Metrics exposed

| Metric name | Type | Description |
|---|---|---|
| `orders.created` | Counter | Total orders, by `category` + `currency` |
| `orders.processing_ms` | Histogram | Processing latency (ms), explicit buckets |
| `orders.active` | Gauge | Orders in-flight right now |
| `orders.revenue` | Counter | Revenue in cents, by `currency` |
| `system.cpu.load` | Gauge | JVM process CPU load (0–1) |
| `jvm.memory.used_bytes` | Gauge | Heap / non-heap used, by `area` |
| `jvm.memory.max_bytes` | Gauge | Heap / non-heap max, by `area` |

All OTel metric names are prefixed with `otel_` in Prometheus
(e.g. `otel_orders_created_total`).

## Ports

| Service | Host port | Purpose |
|---|---|---|
| Spring Boot app | 8080 | REST API + Actuator |
| OTel Collector (gRPC) | 4317 | OTLP gRPC receiver |
| OTel Collector (HTTP) | 4318 | OTLP HTTP receiver |
| Prometheus | 9091 | Metrics query UI |
| Grafana | 3000 | Dashboards |
| Jaeger UI | 16686 | Trace explorer |

## Stopping

```bash
docker compose down          # keep volumes
docker compose down -v       # also delete Prometheus + Grafana data
```
