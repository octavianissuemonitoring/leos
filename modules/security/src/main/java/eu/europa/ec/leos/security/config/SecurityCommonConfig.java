package eu.europa.ec.leos.security.config;

import eu.europa.ec.leos.api.auth.LeosApiAuthSuccessHandler;
import eu.europa.ec.leos.api.auth.LeosApiAuthenticationFilter;
import eu.europa.ec.leos.api.auth.LeosApiAuthenticationProvider;
import eu.europa.ec.leos.security.JwtTokenService;
import eu.europa.ec.leos.security.LeosPermissionEvaluator;
import eu.europa.ec.leos.security.SecurityUserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityCommonConfig {

    @Value("${leos.api.filter.processor.url}")
    private String apiFilterProcessorUrl;

    @Autowired
    private LeosPermissionEvaluator leosPermissionEvaluator;

    @Autowired
    private LeosApiAuthenticationProvider leosApiAuthenticationProvider;

    @Autowired
    private SecurityUserProvider securityUserProvider;

    @PostConstruct
    public void init() {
        SecurityContextHolder.setStrategyName(SecurityContextHolder.MODE_INHERITABLETHREADLOCAL);
    }

    @Bean
    public CorsConfigurationSource corsSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowCredentials(true);
        configuration.addAllowedHeader("*");
        configuration.addAllowedMethod("*");
        configuration.addAllowedOriginPattern("*");
        configuration.setMaxAge(1800L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        Map<String, CorsConfiguration> corsConfigurations = new HashMap<>();
        corsConfigurations.put("/**", configuration);
        source.setCorsConfigurations(corsConfigurations);
        return source;
    }

    @Bean
    public AuthenticationManager leosApiAuthenticationManager() throws Exception {
        return new ProviderManager(
                Arrays.asList(leosApiAuthenticationProvider)
        );
    }

    @Bean
    public LeosApiAuthenticationFilter leosApiAuthenticationFilter() throws Exception {
        LeosApiAuthenticationFilter filter = new LeosApiAuthenticationFilter(apiFilterProcessorUrl, tokenService(), securityUserProvider);
        filter.setAuthenticationManager(leosApiAuthenticationManager());
        filter.setAuthenticationSuccessHandler(leosApiAuthSuccessHandler());
        return filter;
    }

    @Bean
    public JwtTokenService tokenService() {
        return new JwtTokenService();
    }

    @Bean
    public LeosApiAuthSuccessHandler leosApiAuthSuccessHandler() {
        return new LeosApiAuthSuccessHandler();
    }

    @Bean
    public DefaultMethodSecurityExpressionHandler expressionHandler() {
        DefaultMethodSecurityExpressionHandler handler = new DefaultMethodSecurityExpressionHandler();
        if (leosPermissionEvaluator != null) {
            handler.setPermissionEvaluator(leosPermissionEvaluator);
        }
        handler.setDefaultRolePrefix("");
        return handler;
    }
}
