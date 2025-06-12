package eu.europa.ec.leos.web.config;

import eu.europa.ec.leos.web.filter.ForwardSlashFilter;
import eu.europa.ec.leos.web.filter.LeosCorsFilter;
import eu.europa.ec.leos.web.filter.MilestoneCssFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.RequestContextFilter;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<RequestContextFilter> requestContextFilter() {
        FilterRegistrationBean<RequestContextFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RequestContextFilter());
        registration.setName("requestContextFilter");
        registration.addUrlPatterns("/ui-v/*", "/VAADIN/*", "/ws/*");
        registration.setOrder(1);
        registration.setAsyncSupported(true);
        registration.addInitParameter("threadContextInheritable", "true");
        return registration;
    }

    @Bean
    public FilterRegistrationBean<MilestoneCssFilter> milestoneCssFilter() {
        FilterRegistrationBean<MilestoneCssFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new MilestoneCssFilter());
        registration.setName("milestoneCssFilter");
        registration.addUrlPatterns("/css/*");
        registration.setOrder(2);
        registration.setAsyncSupported(true);
        registration.setDispatcherTypes(jakarta.servlet.DispatcherType.REQUEST,
                jakarta.servlet.DispatcherType.ASYNC);
        return registration;
    }

    @Bean
    public FilterRegistrationBean<LeosCorsFilter> leosCorsFilter() {
        FilterRegistrationBean<LeosCorsFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new LeosCorsFilter());
        registration.setName("LeosCorsFilter");
        registration.addUrlPatterns("/api/token");
        registration.setOrder(3);
        registration.setAsyncSupported(true);
        return registration;
    }

//    @Bean
//    public FilterRegistrationBean<ForwardSlashFilter> forwardSlashFilter() {
//        FilterRegistrationBean<ForwardSlashFilter> registration = new FilterRegistrationBean<>();
//        registration.setFilter(new ForwardSlashFilter());
//        registration.setName("ForwardSlashFilter");
//        registration.addUrlPatterns("/ui");
//        registration.setOrder(4);
//        registration.setAsyncSupported(true);
//        return registration;
//    }
}