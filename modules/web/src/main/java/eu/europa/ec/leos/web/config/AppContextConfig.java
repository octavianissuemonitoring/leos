package eu.europa.ec.leos.web.config;

import com.google.common.eventbus.EventBus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.util.List;
import java.util.Properties;

@Configuration
public class AppContextConfig {

    // Property placeholder for application_leos.properties
    @Bean
    public static PropertySourcesPlaceholderConfigurer applicationPropertiesPlaceholderConfigurer() {
        PropertySourcesPlaceholderConfigurer configurer = new PropertySourcesPlaceholderConfigurer();
        configurer.setLocation(
                new org.springframework.core.io.ClassPathResource("application_leos.properties")
        );
        configurer.setIgnoreUnresolvablePlaceholders(true); // matches XML
        return configurer;
    }

    // Application Properties as a bean, if needed elsewhere
    @Bean
    public Properties applicationProperties() throws Exception {
        Properties props = new Properties();
        try (var is = getClass().getClassLoader().getResourceAsStream("application_leos.properties")) {
            if (is != null) props.load(is);
        }
        return props;
    }

    // Application language tags
    @Bean
    public List<String> applicationLanguageTags() {
        return List.of("en-UK");
    }


    // Message Source (same id as your XML)
    @Bean("webMessageSource")
    public ReloadableResourceBundleMessageSource webMessageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasenames("classpath:message_leos", "classpath:messages/message");
        messageSource.setCacheSeconds(-1);
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setUseCodeAsDefaultMessage(true);
        messageSource.setFallbackToSystemLocale(false);
        return messageSource;
    }


    // Application-wide EventBus
    @Bean("leosApplicationEventBus")
    public EventBus leosApplicationEventBus() {
        return new EventBus();
    }

    // If you want to import other context configs, just @Import their config classes:
    // @Import({IntegrationConfig.class, ServicesConfig.class, SecurityConfig.class, ConfigConfig.class})
}
