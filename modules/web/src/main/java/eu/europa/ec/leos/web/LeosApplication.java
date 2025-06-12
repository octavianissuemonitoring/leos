package eu.europa.ec.leos.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.PropertySource;

@SpringBootApplication
@ComponentScan(basePackages = "eu.europa.ec.leos")
@PropertySource("classpath:config.properties")
// Scans for @WebFilter, @WebServlet, @WebListener annotations
@ServletComponentScan
// Imports your existing Spring XML context (consider migrating this to Java config later)
//@ImportResource("classpath:eu/europa/ec/leos/applicationContext.xml")
public class LeosApplication {
    public static void main(String[] args) {
        SpringApplication.run(LeosApplication.class, args);
    }
}