/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.elasticsearch.health;

import co.elastic.clients.elasticsearch._types.HealthStatus;
import co.elastic.clients.elasticsearch.cluster.HealthResponse;
import reactor.core.publisher.Mono;

import org.springframework.boot.health.contributor.AbstractReactiveHealthIndicator;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.boot.health.contributor.Status;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchClient;

/**
 * {@link HealthIndicator} for an Elasticsearch cluster using a
 * {@link ReactiveElasticsearchClient}.
 *
 * @author Brian Clozel
 * @author Aleksander Lech
 * @author Scott Frederick
 * @since 4.0.0
 */
public class DataElasticsearchReactiveHealthIndicator extends AbstractReactiveHealthIndicator {

	private final ReactiveElasticsearchClient client;

	public DataElasticsearchReactiveHealthIndicator(ReactiveElasticsearchClient client) {
		super("Elasticsearch health check failed");
		this.client = client;
	}

	@Override
	protected Mono<Health> doHealthCheck(Health.Builder builder) {
		return this.client.cluster().health((b) -> b).map((response) -> processResponse(builder, response));
	}

	private Health processResponse(Health.Builder builder, HealthResponse response) {
		if (!response.timedOut()) {
			HealthStatus status = response.status();
			builder.status((HealthStatus.Red == status) ? Status.OUT_OF_SERVICE : Status.UP);
			builder.withDetail("cluster_name", response.clusterName());
			builder.withDetail("status", response.status().jsonValue());
			builder.withDetail("timed_out", response.timedOut());
			builder.withDetail("number_of_nodes", response.numberOfNodes());
			builder.withDetail("number_of_data_nodes", response.numberOfDataNodes());
			builder.withDetail("active_primary_shards", response.activePrimaryShards());
			builder.withDetail("active_shards", response.activeShards());
			builder.withDetail("relocating_shards", response.relocatingShards());
			builder.withDetail("initializing_shards", response.initializingShards());
			builder.withDetail("unassigned_shards", response.unassignedShards());
			builder.withDetail("delayed_unassigned_shards", response.delayedUnassignedShards());
			builder.withDetail("number_of_pending_tasks", response.numberOfPendingTasks());
			builder.withDetail("number_of_in_flight_fetch", response.numberOfInFlightFetch());
			builder.withDetail("task_max_waiting_in_queue_millis", response.taskMaxWaitingInQueueMillis());
			builder.withDetail("active_shards_percent_as_number", response.activeShardsPercentAsNumber());
			builder.withDetail("unassigned_primary_shards", response.unassignedPrimaryShards());
			return builder.build();
		}
		return builder.down().build();
	}

}
