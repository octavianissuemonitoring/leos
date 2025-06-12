package eu.europa.ec.leos.services.config;

import com.hazelcast.core.HazelcastInstance;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class HazelcastHealthIndicator implements HealthIndicator {

    private final HazelcastInstance hazelcastInstance;

    public HazelcastHealthIndicator(HazelcastInstance hazelcastInstance) {
        this.hazelcastInstance = hazelcastInstance;
    }

    @Override
    public Health health() {
        if (hazelcastInstance.getLifecycleService().isRunning()) {
            return Health.up()
                    .withDetail("name", hazelcastInstance.getName())
                    .withDetail("cluster-size", hazelcastInstance.getCluster().getMembers().size())
                    .withDetail("cluster-state", hazelcastInstance.getCluster().getClusterState())
                    .build();
        }
        return Health.down().build();
    }
}
