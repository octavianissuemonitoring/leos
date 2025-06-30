package eu.europa.ec.leos.configuration;

import com.google.common.eventbus.EventBus;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

@Configuration
public class ApplicationConfig {

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        PropertySourcesPlaceholderConfigurer configurer = new PropertySourcesPlaceholderConfigurer();
        configurer.setIgnoreUnresolvablePlaceholders(true);
        return configurer;
    }

    @Bean(name = "applicationProperties")
    public Properties applicationProperties() throws IOException {
        Properties properties = new Properties();
        try {
            properties.load(new ClassPathResource("application_leos.properties").getInputStream());
        } catch (IOException e) {
            // Ignore if not found (ignore-resource-not-found="true")
        }
        return properties;
    }

    @Bean(name = "applicationLanguageTags")
    public List<String> applicationLanguageTags() {
        return Arrays.asList("en-UK");
    }

    @Bean(name = "webMessageSource")
    public MessageSource webMessageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setCacheSeconds(-1);
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setUseCodeAsDefaultMessage(true);
        messageSource.setFallbackToSystemLocale(false);
        messageSource.setBasenames("classpath:message_leos", "classpath:messages/message");
        return messageSource;
    }


    @Bean(name = "leosApplicationEventBus")
    public EventBus leosApplicationEventBus() {
        return new EventBus();
    }
}
