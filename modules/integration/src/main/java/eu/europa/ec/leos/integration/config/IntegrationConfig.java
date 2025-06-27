package eu.europa.ec.leos.integration.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestOperations;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.Properties;

@Configuration
public class IntegrationConfig {

    @Bean(name = "RestOperations")
    public RestOperations restOperations() {
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setReadTimeout(30000);
        factory.setConnectTimeout(30000);

        return new RestTemplate(factory);
    }

    @Bean(name = "integrationProperties")
    public Properties integrationProperties() {
        Properties properties = new Properties();

        // Load integration_leos.properties (ignore if not found)
        try {
            properties.load(new ClassPathResource("integration_leos.properties").getInputStream());
        } catch (IOException e) {
            // Ignore - resource not found (matches ignore-resource-not-found="true")
        }

        // Load integration_leos_custom.properties (ignore if not found, will override first)
        try {
            Properties customProps = new Properties();
            customProps.load(new ClassPathResource("integration_leos_custom.properties").getInputStream());
            properties.putAll(customProps);
        } catch (IOException e) {
            // Ignore - resource not found (matches ignore-resource-not-found="true")
        }

        return properties;
    }
}