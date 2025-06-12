package eu.europa.ec.leos.integration.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.beans.factory.config.PropertiesFactoryBean;

@Configuration
public class IntegrationPropertiesConfig {

    @Bean(name = "integrationProperties")
    public PropertiesFactoryBean integrationProperties() {
        PropertiesFactoryBean bean = new PropertiesFactoryBean();
        bean.setLocations(
                new ClassPathResource("integration_leos.properties"),
                new ClassPathResource("integration_leos_custom.properties")
        );
        bean.setIgnoreResourceNotFound(true);
        return bean;
    }
}
