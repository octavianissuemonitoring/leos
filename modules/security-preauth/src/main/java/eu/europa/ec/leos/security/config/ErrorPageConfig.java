package eu.europa.ec.leos.security.config;

import org.springframework.boot.web.server.ErrorPage;
import org.springframework.boot.web.server.ErrorPageRegistrar;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

@Configuration
public class ErrorPageConfig {

    @Bean
    public ErrorPageRegistrar errorPageRegister() {
        return registry -> registry.addErrorPages(
                new ErrorPage(HttpStatus.UNAUTHORIZED, "/error/401.html"),
                new ErrorPage(HttpStatus.FORBIDDEN, "/error/403.html"),
                new ErrorPage(HttpStatus.NOT_FOUND, "/error/404.html"),
                new ErrorPage(HttpStatus.INTERNAL_SERVER_ERROR, "/error/500.html")
        );
    }
}
