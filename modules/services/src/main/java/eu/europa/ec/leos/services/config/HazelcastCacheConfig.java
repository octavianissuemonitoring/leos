package eu.europa.ec.leos.services.config;

import com.hazelcast.config.*;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.spring.cache.HazelcastCacheManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@EnableCaching
public class HazelcastCacheConfig {

    @Value("${leos.cache.cluster.enabled:false}")
    private boolean clusterEnabled;

    @Value("${leos.cache.cluster.members:127.0.0.1}")
    private String clusterMembers;

    @Bean
    public Config hazelcastConfig() {
        Config config = new Config();
        config.setInstanceName("leos-cache-instance");
        config.setProperty("hazelcast.logging.type", "slf4j");

        // Network configuration
        NetworkConfig networkConfig = config.getNetworkConfig();
        networkConfig.setPort(5701);
        networkConfig.setPortAutoIncrement(true);
        networkConfig.setPortCount(20);

        JoinConfig joinConfig = networkConfig.getJoin();

        if (clusterEnabled) {
            // Multicast configuration (similar to JGroups)
            joinConfig.getMulticastConfig()
                    .setEnabled(true)
                    .setMulticastGroup("224.0.0.1")
                    .setMulticastPort(45000)
                    .setMulticastTimeToLive(32)
                    .setMulticastTimeoutSeconds(2);

            // TCP/IP configuration as fallback
            joinConfig.getTcpIpConfig()
                    .setEnabled(false)
                    .setMembers(java.util.Arrays.asList(clusterMembers.split(",")));
        } else {
            // Disable all cluster discovery for local development
            joinConfig.getMulticastConfig().setEnabled(false);
            joinConfig.getTcpIpConfig().setEnabled(false);
        }

        // Configure all caches
        configureCaches(config);

        // Configure distributed execution
        config.getExecutorConfig("leos-executor")
                .setPoolSize(16)
                .setQueueCapacity(100);

        // Configure serialization
        SerializationConfig serializationConfig = config.getSerializationConfig();
        serializationConfig.setEnableCompression(true);
        serializationConfig.setEnableSharedObject(true);

        return config;
    }

    private void configureCaches(Config config) {
        // User cache
        config.addMapConfig(createMapConfig("users", 50, 600, 3600));

        // LEOS Light Profile cache
        config.addMapConfig(createMapConfig("lightProfile", 50, 600, 3600));

        // TOC structure caches
        config.addMapConfig(createMapConfig("tocStructureList", 25, 600, 3600));
        config.addMapConfig(createMapConfig("tocStructureTocRulesMap", 25, 600, 3600));
        config.addMapConfig(createMapConfig("tocStructureTocRulesOrdersMap", 25, 600, 3600));
        config.addMapConfig(createMapConfig("tocStructureDocumentRulesMap", 25, 600, 3600));
        config.addMapConfig(createMapConfig("tocStructureNumConfList", 25, 600, 3600));
        config.addMapConfig(createMapConfig("refConfigs", 25, 600, 3600));
        config.addMapConfig(createMapConfig("alternateConfList", 25, 600, 3600));

        // Document version cache
        MapConfig docVersionsConfig = createMapConfig("docVersions", 100, 600, 0);
        docVersionsConfig.setTimeToLiveSeconds(0); // No TTL, only idle timeout
        config.addMapConfig(docVersionsConfig);

        // Official Journal cache
        config.addMapConfig(createMapConfig("aknCache", 25, 600, 3600));

        // Search Engine caches
        config.addMapConfig(createMapConfig("searchEngineCache", 25, 600, 3600));
        config.addMapConfig(createMapConfig("searchEngineCacheHighlight", 25, 600, 3600));

        // Reference label caches (short TTL)
        config.addMapConfig(createMapConfig("referenceLabelTargetDocumentCache", 25, 5, 5));
        config.addMapConfig(createMapConfig("referenceLabelTargetDocumentTypeCache", 25, 5, 5));

        // Repository caches
        config.addMapConfig(createMapConfig("cmisRepositoryFolderCache", 50, 600, 3600));
        config.addMapConfig(createMapConfig("documentByVersionCache", 50, 600, 3600));
        config.addMapConfig(createMapConfig("restRepositoryFolderCache", 50, 600, 3600));
        config.addMapConfig(createMapConfig("documentFirstVersionCache", 50, 600, 3600));
        config.addMapConfig(createMapConfig("documentCache", 50, 600, 3600));
        config.addMapConfig(createMapConfig("configCache", 50, 600, 3600));
        config.addMapConfig(createMapConfig("documentByIdCache", 50, 600, 3600));
        config.addMapConfig(createMapConfig("documentByNameCache", 50, 600, 3600));

        // CoEdition cache with special configuration
        config.addMapConfig(createCoEditionMapConfig());
    }

    private MapConfig createMapConfig(String name, int maxSize, int maxIdleSeconds, int timeToLiveSeconds) {
        MapConfig mapConfig = new MapConfig(name);

        // Eviction configuration
        EvictionConfig evictionConfig = new EvictionConfig()
                .setEvictionPolicy(EvictionPolicy.LFU)
                .setMaxSizePolicy(MaxSizePolicy.PER_NODE)
                .setSize(maxSize);

        mapConfig.setEvictionConfig(evictionConfig);
        mapConfig.setMaxIdleSeconds(maxIdleSeconds);
        mapConfig.setTimeToLiveSeconds(timeToLiveSeconds);

        // Backup configuration for fault tolerance
        mapConfig.setBackupCount(1);
        mapConfig.setAsyncBackupCount(1);

        // Statistics
        mapConfig.setStatisticsEnabled(true);

        // Near cache for frequently accessed data
        if (name.equals("users") || name.equals("lightProfile")) {
            NearCacheConfig nearCacheConfig = new NearCacheConfig()
                    .setMaxIdleSeconds(300)
                    .setEvictionConfig(new EvictionConfig()
                            .setEvictionPolicy(EvictionPolicy.LRU)
                            .setMaxSizePolicy(MaxSizePolicy.ENTRY_COUNT)
                            .setSize(10));
            mapConfig.setNearCacheConfig(nearCacheConfig);
        }

        return mapConfig;
    }

    private MapConfig createCoEditionMapConfig() {
        MapConfig mapConfig = new MapConfig("coEditionCache");

        // Eviction configuration
        EvictionConfig evictionConfig = new EvictionConfig()
                .setEvictionPolicy(EvictionPolicy.LFU)
                .setMaxSizePolicy(MaxSizePolicy.PER_NODE)
                .setSize(50);

        mapConfig.setEvictionConfig(evictionConfig);
        mapConfig.setMaxIdleSeconds(600);
        mapConfig.setTimeToLiveSeconds(0); // No TTL as per original config

        // Ensure strong consistency for co-edition
        mapConfig.setBackupCount(2);
        mapConfig.setAsyncBackupCount(0);
        mapConfig.setReadBackupData(true);

        // Add entry listeners for co-edition events
        mapConfig.addEntryListenerConfig(
                new EntryListenerConfig("eu.europa.ec.leos.services.config.CoEditionCacheEntryListener", false, true)
        );

        // Configure indexes if needed for queries
        mapConfig.addIndexConfig(new IndexConfig(IndexType.HASH, "userId"));
        mapConfig.addIndexConfig(new IndexConfig(IndexType.HASH, "documentId"));

        return mapConfig;
    }

    @Bean
    public HazelcastInstance hazelcastInstance() {
        return Hazelcast.newHazelcastInstance(hazelcastConfig());
    }

    @Bean
    @Primary
    public CacheManager cacheManager(HazelcastInstance hazelcastInstance) {
        return new HazelcastCacheManager(hazelcastInstance);
    }
}
