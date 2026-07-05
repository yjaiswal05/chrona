package com.chrona.service;

import com.chrona.cognee.CogneeClient;
import com.chrona.model.GraphResponse;
import com.chrona.model.MemoryNode;
import com.chrona.model.MemoryRelation;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class DemoDataService {
    private final CogneeClient cogneeClient;

    public DemoDataService(CogneeClient cogneeClient) {
        this.cogneeClient = cogneeClient;
    }

    public GraphResponse seedNimbusCommerce() {
        List<MemoryNode> nodes = List.of(
                node("demo-project-nimbus", "Nimbus Commerce", "Project", "E-commerce platform used by Chrona's demo organization.", "2024-01-10T00:00:00Z"),
                node("demo-service-checkout", "Checkout Service", "Service", "Handles cart checkout, payment authorization, and order creation.", "2024-02-04T00:00:00Z"),
                node("demo-service-catalog", "Catalog Service", "Service", "Manages product metadata, pricing, and inventory availability.", "2024-02-21T00:00:00Z"),
                node("demo-service-promotion", "Promotion Service", "Service", "Applies discounts and promotion rules during cart evaluation.", "2024-03-05T00:00:00Z"),
                node("demo-service-order", "Order Service", "Service", "Orchestrates order lifecycle, invoice generation, and refund initiation.", "2024-03-18T00:00:00Z"),
                node("demo-service-fraud", "Fraud Service", "Service", "Scores orders for fraud risk before payment authorization.", "2024-05-11T00:00:00Z"),
                node("demo-tech-postgresql", "PostgreSQL", "Technology", "Primary relational database selected for transactional consistency and reporting queries.", "2024-03-12T00:00:00Z"),
                node("demo-tech-redis", "Redis", "Technology", "Cache used for session and cart acceleration after checkout latency increased.", "2024-07-09T00:00:00Z"),
                node("demo-tech-kafka", "Kafka", "Technology", "Event streaming backbone for order and promotion events.", "2024-08-20T00:00:00Z"),
                node("demo-tech-clickhouse", "ClickHouse", "Technology", "Analytics store used for audit logs and reporting.", "2024-10-11T00:00:00Z"),
                node("demo-engineer-maya", "Maya Chen", "Engineer", "Principal engineer who proposed PostgreSQL for order consistency.", "2024-03-12T00:00:00Z"),
                node("demo-engineer-luis", "Luis Romero", "Engineer", "Backend architect focused on service reliability and event architecture.", "2024-02-21T00:00:00Z"),
                node("demo-engineer-priya", "Priya Shah", "Engineer", "Product partner coordinating checkout and promotion requirements.", "2024-03-05T00:00:00Z"),
                node("demo-engineer-anya", "Anya Patel", "Engineer", "SRE lead who drove monitoring, alerts, and postmortems.", "2024-09-12T00:00:00Z"),
                node("demo-meeting-db", "Database Strategy Meeting", "Meeting", "The platform team discussed database options for checkout and order history.", "2024-03-12T00:00:00Z"),
                node("demo-meeting-api-version", "API Versioning Workshop", "Meeting", "Teams agreed on API versioning, deprecation policy, and compatibility guarantees.", "2024-03-22T00:00:00Z"),
                node("demo-meeting-promotion", "Promotion Pricing Alignment", "Meeting", "Discussed promotion recalculation, snapshots, and refund handling for orders.", "2024-04-10T00:00:00Z"),
                node("demo-meeting-catalog", "Catalog Import Strategy", "Meeting", "Planned the catalog import pipeline and bulk product metadata updates.", "2024-05-29T00:00:00Z"),
                node("demo-meeting-fraud", "Fraud Scoring Planning", "Meeting", "Reviewed fraud score thresholds and service integration for payments.", "2024-05-11T00:00:00Z"),
                node("demo-meeting-search", "Search and Catalog Indexing", "Meeting", "Discussed product catalog search performance and indexing pipeline needs.", "2024-06-03T00:00:00Z"),
                node("demo-meeting-slo", "Checkout SLO Review", "Meeting", "Set latency and error budget targets for the checkout and order services.", "2024-06-21T00:00:00Z"),
                node("demo-meeting-payments", "Payment Gateway Resilience", "Meeting", "Designed retry strategies and fallback flows for third-party payment failures.", "2024-07-30T00:00:00Z"),
                node("demo-meeting-caching", "Cart Caching Review", "Meeting", "Product and engineering analyzed cart total cache consistency versus performance.", "2024-07-09T00:00:00Z"),
                node("demo-meeting-outbox", "Transactional Outbox Design", "Meeting", "Architecture team designed the outbox pattern to decouple checkout side effects.", "2024-08-05T00:00:00Z"),
                node("demo-meeting-kafka", "Order Event Streaming", "Meeting", "Evaluated Kafka for order event reliability and downstream analytics.", "2024-08-20T00:00:00Z"),
                node("demo-meeting-metrics", "Monitoring and Alerting Sync", "Meeting", "Reviewed observability gaps, alerts, and incident response playbooks.", "2024-09-12T00:00:00Z"),
                node("demo-meeting-retention", "Data Retention Policy", "Meeting", "Agreed on order retention, anonymization, and audit log storage for compliance.", "2024-09-18T00:00:00Z"),
                node("demo-meeting-audit", "Audit Logging Review", "Meeting", "Defined audit log requirements for checkout actions and regulatory traceability.", "2024-10-11T00:00:00Z"),
                node("demo-meeting-feature-flags", "Feature Flag Rollout", "Meeting", "Aligned on how to rollout checkout experiments safely using feature flags.", "2024-10-22T00:00:00Z"),
                node("demo-meeting-gdpr", "Privacy and GDPR Discussion", "Meeting", "Discussed data minimization and order anonymization requirements.", "2024-11-15T00:00:00Z"),
                node("demo-meeting-incident", "Incident Postmortem Review", "Meeting", "Analyzed recent incidents and identified systemic fixes for reliability.", "2024-11-05T00:00:00Z"),
                node("demo-decision-postgres", "Use PostgreSQL for checkout persistence", "Decision", "Nimbus chose PostgreSQL because checkout required ACID transactions, SQL analytics, and mature migration tooling.", "2024-03-15T00:00:00Z"),
                node("demo-decision-api-version", "Standardize API versioning with v2", "Decision", "Teams agreed to version public APIs and provide a 12-month deprecation window for old endpoints.", "2024-03-25T00:00:00Z"),
                node("demo-decision-promotion-snapshots", "Snapshot promotion prices in orders", "Decision", "Promotion pricing is captured with each order to prevent stale promotion references after catalog changes.", "2024-04-12T00:00:00Z"),
                node("demo-decision-catalog-pipeline", "Build catalog import pipeline", "Decision", "The catalog service will use a batch import pipeline with schema validation and incremental updates.", "2024-05-30T00:00:00Z"),
                node("demo-decision-fraud-sidecar", "Move fraud scoring to a sidecar service", "Decision", "Fraud scoring was isolated into a dedicated service to reduce checkout latency and simplify policy updates.", "2024-05-13T00:00:00Z"),
                node("demo-decision-slo", "Set checkout SLOs at 3s p95", "Decision", "The team committed to a 3-second p95 latency objective for checkout requests and a 99.9% success rate.", "2024-06-22T00:00:00Z"),
                node("demo-decision-cache", "Cache cart totals in Redis", "Decision", "Team approved Redis caching for cart totals while keeping PostgreSQL as the source of truth.", "2024-07-10T00:00:00Z"),
                node("demo-decision-payment-retries", "Implement payment retry queue", "Decision", "A retry queue was added for transient payment gateway failures to reduce order failure rates.", "2024-08-01T00:00:00Z"),
                node("demo-decision-outbox", "Adopt transactional outbox", "Decision", "The team chose a transactional outbox to preserve consistency while moving side effects out of checkout requests.", "2024-08-06T00:00:00Z"),
                node("demo-decision-kafka", "Use Kafka for order event streaming", "Decision", "Kafka was chosen for reliable order events, audit streams, and downstream analytics consumers.", "2024-08-21T00:00:00Z"),
                node("demo-decision-metrics", "Use Datadog and Sentry for checkout observability", "Decision", "SRE adopted Datadog APM and Sentry alerts for end-to-end checkout reliability monitoring.", "2024-09-13T00:00:00Z"),
                node("demo-decision-retention", "Retain order data for 3 years", "Decision", "Orders are retained for three years with anonymization after seven years to meet compliance requirements.", "2024-09-20T00:00:00Z"),
                node("demo-decision-clickhouse", "Store audit logs in ClickHouse", "Decision", "ClickHouse was selected for high-volume audit analytics and compliance reporting.", "2024-10-12T00:00:00Z"),
                node("demo-decision-feature-flags", "Roll out checkout feature flags", "Decision", "Feature flags will gate new checkout experiences and allow canary testing before full rollout.", "2024-10-23T00:00:00Z"),
                node("demo-decision-audit", "Track checkout audit events", "Decision", "Checkout actions are stored as immutable audit events for traceability and compliance.", "2024-10-13T00:00:00Z"),
                node("demo-decision-gdpr", "Anonymize old customer data", "Decision", "Customer data older than seven years is anonymized to comply with GDPR and data minimization policies.", "2024-11-16T00:00:00Z"),
                node("demo-pr-postgres", "PR-218 Add PostgreSQL order repository", "Pull Request", "Implemented the order repository, schema migrations, and transaction boundaries for checkout.", "2024-04-02T00:00:00Z"),
                node("demo-pr-api-version", "PR-236 Add API versioning support", "Pull Request", "Added versioned checkout endpoints and deprecation warnings for legacy clients.", "2024-04-05T00:00:00Z"),
                node("demo-pr-promotion-snapshot", "PR-254 Persist promotion snapshots", "Pull Request", "Saved promotion prices inside orders and updated refund logic to use snapshots.", "2024-04-18T00:00:00Z"),
                node("demo-pr-catalog-pipeline", "PR-316 Build catalog import pipeline", "Pull Request", "Implemented batch imports, validation, and incremental catalog updates.", "2024-06-04T00:00:00Z"),
                node("demo-pr-slo-alerts", "PR-309 Add checkout SLO dashboards", "Pull Request", "Created Datadog dashboards, service-level objectives, and alert rules for checkout latency.", "2024-06-30T00:00:00Z"),
                node("demo-pr-fraud-service", "PR-285 Refactor fraud scoring into sidecar", "Pull Request", "Moved fraud scoring logic to a separate sidecar service and reduced checkout latency.", "2024-05-20T00:00:00Z"),
                node("demo-pr-redis", "PR-341 Cache cart totals", "Pull Request", "Added Redis-backed cart total cache with PostgreSQL fallback.", "2024-07-19T00:00:00Z"),
                node("demo-pr-payment-retries", "PR-408 Add payment retry queue", "Pull Request", "Added retry queue and dead-letter handling for transient payment gateway failures.", "2024-08-05T00:00:00Z"),
                node("demo-pr-outbox", "PR-382 Add checkout outbox", "Pull Request", "Implemented an outbox table and async publisher for payment and email side effects.", "2024-08-22T00:00:00Z"),
                node("demo-pr-kafka", "PR-399 Add Kafka order events", "Pull Request", "Published order events to Kafka for downstream analytics and audit consumers.", "2024-08-28T00:00:00Z"),
                node("demo-pr-fix-cache", "PR-402 Fix cart cache invalidation", "Pull Request", "Invalidated Redis keys after promotion updates and added regression coverage.", "2024-09-07T00:00:00Z"),
                node("demo-pr-retention", "PR-459 Add order retention policy", "Pull Request", "Implemented 3-year retention and data anonymization workflows.", "2024-09-25T00:00:00Z"),
                node("demo-pr-clickhouse", "PR-448 Add audit analytics store", "Pull Request", "Added ClickHouse audit ingestion and reporting views for compliance metrics.", "2024-10-24T00:00:00Z"),
                node("demo-pr-audit", "PR-451 Track checkout audit events", "Pull Request", "Added immutable checkout audit event storage and query tooling.", "2024-10-15T00:00:00Z"),
                node("demo-pr-feature-flags", "PR-431 Add checkout feature flags", "Pull Request", "Added runtime feature flags for checkout experiments and canaries.", "2024-10-28T00:00:00Z"),
                node("demo-pr-gdpr", "PR-478 Anonymize old customer data", "Pull Request", "Added anonymization jobs for GDPR retention and data minimization.", "2024-11-18T00:00:00Z"),
                node("demo-pr-fix-payment", "PR-413 Fix payment retry storm", "Pull Request", "Resolved duplicate payments by fixing retry queue idempotency and adding dead-letter monitoring.", "2024-08-03T00:00:00Z"),
                node("demo-pr-fix-outbox", "PR-484 Fix outbox duplicate events", "Pull Request", "Added deduplication and retry guards for outbox event publishing.", "2024-12-04T00:00:00Z"),
                node("demo-incident-cache", "INC-087 Stale cart totals", "Incident", "A cache invalidation bug showed stale cart totals after promotional price changes.", "2024-09-05T00:00:00Z"),
                node("demo-incident-payment", "INC-112 Payment retry storm", "Incident", "A retry queue misconfiguration caused duplicate payment attempts and transient order failures.", "2024-08-02T00:00:00Z"),
                node("demo-incident-fraud", "INC-133 Fraud scoring latency", "Incident", "Fraud-sidecar latency spikes caused checkout timeouts during high traffic.", "2024-05-28T00:00:00Z"),
                node("demo-incident-catalog", "INC-146 Catalog import delay", "Incident", "Invalid catalog schema caused import failures and delayed product updates for customers.", "2024-06-01T00:00:00Z"),
                node("demo-incident-gdpr", "INC-168 GDPR audit gap", "Incident", "A missing audit event exposed a gap in compliance reporting for customer data changes.", "2024-11-16T00:00:00Z"),
                node("demo-incident-outbox", "INC-175 Outbox duplicate events", "Incident", "Incorrect outbox deduplication led to duplicate downstream notifications and manual refunds.", "2024-12-01T00:00:00Z")
        );

        List<MemoryRelation> edges = List.of(
                edge("demo-project-nimbus", "demo-service-checkout", "AFFECTS"),
                edge("demo-project-nimbus", "demo-service-catalog", "AFFECTS"),
                edge("demo-project-nimbus", "demo-service-promotion", "AFFECTS"),
                edge("demo-project-nimbus", "demo-service-order", "AFFECTS"),
                edge("demo-project-nimbus", "demo-service-fraud", "AFFECTS"),
                edge("demo-meeting-db", "demo-decision-postgres", "DISCUSSED_IN"),
                edge("demo-engineer-maya", "demo-decision-postgres", "PROPOSED_BY"),
                edge("demo-decision-postgres", "demo-tech-postgresql", "DEPENDS_ON"),
                edge("demo-decision-postgres", "demo-pr-postgres", "IMPLEMENTED_BY"),
                edge("demo-pr-postgres", "demo-service-checkout", "AFFECTS"),
                edge("demo-meeting-api-version", "demo-decision-api-version", "DISCUSSED_IN"),
                edge("demo-decision-api-version", "demo-pr-api-version", "IMPLEMENTED_BY"),
                edge("demo-meeting-promotion", "demo-decision-promotion-snapshots", "DISCUSSED_IN"),
                edge("demo-decision-promotion-snapshots", "demo-pr-promotion-snapshot", "IMPLEMENTED_BY"),
                edge("demo-decision-promotion-snapshots", "demo-service-promotion", "DEPENDS_ON"),
                edge("demo-meeting-catalog", "demo-decision-catalog-pipeline", "DISCUSSED_IN"),
                edge("demo-decision-catalog-pipeline", "demo-pr-catalog-pipeline", "IMPLEMENTED_BY"),
                edge("demo-decision-catalog-pipeline", "demo-service-catalog", "DEPENDS_ON"),
                edge("demo-meeting-fraud", "demo-decision-fraud-sidecar", "DISCUSSED_IN"),
                edge("demo-decision-fraud-sidecar", "demo-pr-fraud-service", "IMPLEMENTED_BY"),
                edge("demo-decision-fraud-sidecar", "demo-service-fraud", "DEPENDS_ON"),
                edge("demo-meeting-slo", "demo-decision-slo", "DISCUSSED_IN"),
                edge("demo-decision-slo", "demo-pr-slo-alerts", "IMPLEMENTED_BY"),
                edge("demo-decision-slo", "demo-service-checkout", "AFFECTS"),
                edge("demo-meeting-payments", "demo-decision-payment-retries", "DISCUSSED_IN"),
                edge("demo-decision-payment-retries", "demo-pr-payment-retries", "IMPLEMENTED_BY"),
                edge("demo-decision-payment-retries", "demo-service-checkout", "DEPENDS_ON"),
                edge("demo-meeting-caching", "demo-decision-cache", "DISCUSSED_IN"),
                edge("demo-decision-cache", "demo-pr-redis", "IMPLEMENTED_BY"),
                edge("demo-decision-cache", "demo-tech-redis", "DEPENDS_ON"),
                edge("demo-meeting-outbox", "demo-decision-outbox", "DISCUSSED_IN"),
                edge("demo-decision-outbox", "demo-pr-outbox", "IMPLEMENTED_BY"),
                edge("demo-decision-outbox", "demo-service-order", "DEPENDS_ON"),
                edge("demo-meeting-kafka", "demo-decision-kafka", "DISCUSSED_IN"),
                edge("demo-decision-kafka", "demo-pr-kafka", "IMPLEMENTED_BY"),
                edge("demo-decision-kafka", "demo-tech-kafka", "DEPENDS_ON"),
                edge("demo-meeting-metrics", "demo-decision-metrics", "DISCUSSED_IN"),
                edge("demo-decision-metrics", "demo-pr-clickhouse", "IMPLEMENTED_BY"),
                edge("demo-decision-metrics", "demo-pr-audit", "IMPLEMENTED_BY"),
                edge("demo-meeting-retention", "demo-decision-retention", "DISCUSSED_IN"),
                edge("demo-decision-retention", "demo-pr-retention", "IMPLEMENTED_BY"),
                edge("demo-decision-retention", "demo-service-order", "DEPENDS_ON"),
                edge("demo-meeting-audit", "demo-decision-audit", "DISCUSSED_IN"),
                edge("demo-decision-audit", "demo-pr-audit", "IMPLEMENTED_BY"),
                edge("demo-decision-audit", "demo-tech-clickhouse", "DEPENDS_ON"),
                edge("demo-meeting-feature-flags", "demo-decision-feature-flags", "DISCUSSED_IN"),
                edge("demo-decision-feature-flags", "demo-pr-feature-flags", "IMPLEMENTED_BY"),
                edge("demo-decision-feature-flags", "demo-service-checkout", "AFFECTS"),
                edge("demo-meeting-gdpr", "demo-decision-gdpr", "DISCUSSED_IN"),
                edge("demo-decision-gdpr", "demo-pr-gdpr", "IMPLEMENTED_BY"),
                edge("demo-decision-gdpr", "demo-tech-clickhouse", "DEPENDS_ON"),
                edge("demo-meeting-incident", "demo-incident-cache", "DISCUSSING"),
                edge("demo-meeting-incident", "demo-incident-payment", "DISCUSSING"),
                edge("demo-meeting-incident", "demo-incident-fraud", "DISCUSSING"),
                edge("demo-meeting-incident", "demo-incident-catalog", "DISCUSSING"),
                edge("demo-meeting-incident", "demo-incident-gdpr", "DISCUSSING"),
                edge("demo-meeting-incident", "demo-incident-outbox", "DISCUSSING"),
                edge("demo-incident-cache", "demo-service-checkout", "AFFECTS"),
                edge("demo-incident-cache", "demo-pr-fix-cache", "FIXED_BY"),
                edge("demo-pr-fix-cache", "demo-service-checkout", "AFFECTS"),
                edge("demo-incident-payment", "demo-service-checkout", "AFFECTS"),
                edge("demo-incident-payment", "demo-pr-fix-payment", "FIXED_BY"),
                edge("demo-incident-fraud", "demo-service-fraud", "AFFECTS"),
                edge("demo-incident-fraud", "demo-pr-fraud-service", "RELATED_TO"),
                edge("demo-incident-catalog", "demo-service-catalog", "AFFECTS"),
                edge("demo-incident-catalog", "demo-pr-catalog-pipeline", "FIXED_BY"),
                edge("demo-incident-gdpr", "demo-tech-clickhouse", "AFFECTS"),
                edge("demo-incident-gdpr", "demo-pr-gdpr", "FIXED_BY"),
                edge("demo-incident-outbox", "demo-service-order", "AFFECTS"),
                edge("demo-incident-outbox", "demo-pr-fix-outbox", "FIXED_BY")
        );

        cogneeClient.save(nodes, edges);
        return cogneeClient.graph();
    }

    private MemoryNode node(String id, String title, String type, String summary, String timestamp) {
        return new MemoryNode(id, title, type, summary, Instant.parse(timestamp), "demo:nimbus-commerce", Map.of("dataset", "Nimbus Commerce"));
    }

    private MemoryRelation edge(String source, String target, String relationType) {
        return new MemoryRelation(source, target, relationType, 0.95, Instant.now());
    }
}
