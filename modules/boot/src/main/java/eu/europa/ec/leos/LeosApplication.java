package eu.europa.ec.leos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.PropertySource;

@SpringBootApplication(exclude = {
        SecurityAutoConfiguration.class,
        UserDetailsServiceAutoConfiguration.class,
        SecurityFilterAutoConfiguration.class
})
@PropertySource(value = "classpath:application_leos.properties", ignoreResourceNotFound = true)
public class LeosApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        System.out.println("*** SpringBootServletInitializer.configure() called! ***");

        // Enable debug logging for Spring context loading
//        System.setProperty("logging.level.org.springframework", "DEBUG");
//        System.setProperty("logging.level.org.springframework.beans", "DEBUG");
//        System.setProperty("logging.level.org.springframework.web.servlet.handler", "DEBUG");

        //TODO ANDRE REMOVE THIS AND USE PROFILES TO RUN WITH EMBEDDED SERVERS
        return application.sources(LeosApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(LeosApplication.class);
        // Only use embedded server when running main method
//        app.setWebApplicationType(WebApplicationType.NONE);
        app.run(args);
    }
}