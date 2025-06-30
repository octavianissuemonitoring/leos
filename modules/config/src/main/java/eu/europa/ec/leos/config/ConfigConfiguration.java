package eu.europa.ec.leos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

@Configuration
public class ConfigConfiguration {

    @Bean
    public PasswordConfigurator passwordConfigurator() {
        PasswordConfigurator configurator = new PasswordConfigurator();
        configurator.setLocation(new ClassPathResource("config.properties"));
        configurator.setNullValue("@null");
        return configurator;
    }
}
