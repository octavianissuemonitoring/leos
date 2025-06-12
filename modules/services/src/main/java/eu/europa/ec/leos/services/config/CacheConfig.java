package eu.europa.ec.leos.services.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.jcache.JCacheCacheManager;
import org.springframework.cache.jcache.JCacheManagerFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

//@Configuration
//@EnableCaching
public class CacheConfig {

//    @Bean
//    public JCacheManagerFactoryBean cacheManagerFactoryBean() throws IOException {
//        JCacheManagerFactoryBean factoryBean = new JCacheManagerFactoryBean();
//        factoryBean.setCacheManagerUri(new ClassPathResource("eu/europa/ec/leos/cache/ehcache.xml").getURI());
//        return factoryBean;
//    }
//
//    @Bean
//    public JCacheCacheManager cacheManager() throws IOException {
//        JCacheCacheManager cacheManager = new JCacheCacheManager();
//        cacheManager.setCacheManager(cacheManagerFactoryBean().getObject());
//        return cacheManager;
//    }


}

