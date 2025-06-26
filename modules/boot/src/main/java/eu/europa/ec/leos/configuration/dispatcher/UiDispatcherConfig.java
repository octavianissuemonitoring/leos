package eu.europa.ec.leos.configuration.dispatcher;

import eu.europa.ec.leos.configuration.web.CustomResourceHttpRequestHandler;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.handler.SimpleUrlHandlerMapping;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "eu.europa.ec.leos.configuration.web")
public class UiDispatcherConfig implements WebMvcConfigurer {


    @Bean
    public CustomResourceHttpRequestHandler resourceHttpRequestHandler(ApplicationContext context) {
        CustomResourceHttpRequestHandler handler = new CustomResourceHttpRequestHandler();
        handler.setApplicationContext(context);
        handler.setLocations(Arrays.asList(
                context.getResource("classpath:/ui/"),
                context.getResource("classpath:/META-INF/resources/")
        ));
        return handler;
    }

    @Bean
    public SimpleUrlHandlerMapping customHandlerMapping(CustomResourceHttpRequestHandler handler) {
        Map<String, Object> urlMap = new HashMap<>();
        urlMap.put("/**", handler);

        SimpleUrlHandlerMapping mapping = new SimpleUrlHandlerMapping();
        mapping.setOrder(Integer.MAX_VALUE - 1);
        mapping.setUrlMap(urlMap);
        return mapping;
    }
}
