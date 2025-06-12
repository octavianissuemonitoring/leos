package eu.europa.ec.leos.security.config;

import eu.europa.ec.leos.api.auth.*;
import eu.europa.ec.leos.integration.rest.UsersClientImpl;
import eu.europa.ec.leos.security.*;
import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.Http403ForbiddenEntryPoint;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.cors.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${leos.api.filter.processor.url}")
    private String apiFilterProcessorUrl;

    @Value("${leos.content.script.security.policy:}")
    private String contentScriptSecurityPolicy;

    @Autowired
    private LeosSecurityUserService leosSecurityUserService;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UsersClientImpl usersClient;

    // Ensure inheritable thread-local context
    static {
        SecurityContextHolder.setStrategyName(SecurityContextHolder.MODE_INHERITABLETHREADLOCAL);
    }

    // API Security (JWT / Token-based)
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(apiFilterProcessorUrl)
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers
                        .xssProtection(xss -> xss.disable())
                        .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'none'"))
                )
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(restAuthenticationEntryPoint()))
                .addFilterAfter(leosApiAuthenticationFilter(), BasicAuthenticationFilter.class);

        return http.build();
    }

    // UI & Web Security (Basic Auth with custom handlers)
    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http,
                                                      AuthenticationConfiguration authConfig) throws Exception {
        // Create custom basic auth filter with success/failure handlers
        CustomBasicAuthenticationFilter customBasicAuthFilter = new CustomBasicAuthenticationFilter(
                authenticationManager(authConfig),
                basicAuthenticationEntryPoint(),
                basicAuthSuccessHandler(),
                basicAuthFailureHandler());

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/token", "/ui/api/**").permitAll()
                        .requestMatchers("/ui-v/**", "/VAADIN/**", "/ui/**").authenticated()
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                        .xssProtection(xss -> xss.disable())
                        .contentSecurityPolicy(csp -> csp.policyDirectives(buildContentSecurityPolicy()))
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(basicAuthenticationEntryPoint())
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
                        })
                )
                // Replace default basic auth filter with our custom one
                .addFilterAt(customBasicAuthFilter, BasicAuthenticationFilter.class);

        return http.build();
    }

    // Authentication components for Basic Auth
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(leosSecurityUserService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Use appropriate encoder based on your password storage
        // return new BCryptPasswordEncoder(); // For encrypted passwords
        return NoOpPasswordEncoder.getInstance(); // For plain text (not recommended for production)
    }

    @Bean
    public BasicAuthenticationEntryPoint basicAuthenticationEntryPoint() {
        BasicAuthenticationEntryPoint entryPoint = new BasicAuthenticationEntryPoint();
        entryPoint.setRealmName("LEOS Application");
        return entryPoint;
    }

    // Success Handler - Similar behavior to JeePreAuthSuccessHandler
    @Bean
    public AuthenticationSuccessHandler basicAuthSuccessHandler() {
        return new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request,
                                                HttpServletResponse response,
                                                Authentication authentication) throws IOException, ServletException {
                // Log successful authentication
                logger.debug("Successful authentication for user: " + authentication.getName());

                // Set session attributes if needed
                request.getSession().setAttribute("authenticated", true);
                request.getSession().setAttribute("userPrincipal", authentication.getPrincipal());

                Cookie ngAccessCookie = tokenService.getNgAccessCookie(authentication.getName(), request.getContextPath());
                response.addCookie(ngAccessCookie);
            }

            private final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(this.getClass());
        };
    }

    // Failure Handler - Similar to your J2EE configuration
    @Bean
    public SimpleUrlAuthenticationFailureHandler basicAuthFailureHandler() {
        SimpleUrlAuthenticationFailureHandler handler = new SimpleUrlAuthenticationFailureHandler() {
            @Override
            public void onAuthenticationFailure(HttpServletRequest request,
                                                HttpServletResponse response,
                                                AuthenticationException exception) throws IOException, ServletException {
                logger.error("Authentication failed for user: " + exception.getMessage());

                if (isUseForward()) {
                    request.setAttribute("SPRING_SECURITY_LAST_EXCEPTION", exception);
                    request.getRequestDispatcher("/error/403.html").forward(request, response);
                } else {
                    super.onAuthenticationFailure(request, response, exception);
                }
            }

            private final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(this.getClass());
        };

        handler.setUseForward(true);
        // Optionally set a default failure URL
        // handler.setDefaultFailureUrl("/WEB-INF/html/403.html");

        return handler;
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return web -> {
            web.ignoring().requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico");
        };
    }

    private String buildContentSecurityPolicy() {
        return String.format(
                "default-src 'self' https://cdn.mathjax.org %s; " +
                        "script-src 'self' https://cdn.mathjax.org %s 'unsafe-inline' 'unsafe-eval' blob:; " +
                        "style-src 'self' https://cdn.mathjax.org %s 'unsafe-inline'; " +
                        "img-src 'self' https://cdn.mathjax.org %s data:",
                contentScriptSecurityPolicy,
                contentScriptSecurityPolicy,
                contentScriptSecurityPolicy,
                contentScriptSecurityPolicy
        );
    }

    // CORS Support
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowCredentials(true);
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("*"));
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setMaxAge(1800L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    // REST entry point for API
    @Bean
    public RestAuthenticationEntryPoint restAuthenticationEntryPoint() {
        return new RestAuthenticationEntryPoint();
    }

    // 403 for web access
    @Bean
    public Http403ForbiddenEntryPoint http403EntryPoint() {
        return new Http403ForbiddenEntryPoint();
    }

    // JWT Auth Filter for API
    @Bean
    public LeosApiAuthenticationFilter leosApiAuthenticationFilter() {
        LeosApiAuthenticationFilter filter = new LeosApiAuthenticationFilter(apiFilterProcessorUrl, jwtTokenService, usersClient);
        filter.setAuthenticationManager(leosApiAuthenticationManager());
        filter.setAuthenticationSuccessHandler(leosApiAuthSuccessHandler());
        return filter;
    }

    @Bean
    public LeosApiAuthSuccessHandler leosApiAuthSuccessHandler() {
        return new LeosApiAuthSuccessHandler();
    }

    @Bean
    public AuthenticationManager leosApiAuthenticationManager() {
        return new ProviderManager(Collections.singletonList(leosApiAuthenticationProvider()));
    }

    @Bean
    public LeosApiAuthenticationProvider leosApiAuthenticationProvider() {
        return new LeosApiAuthenticationProvider();
    }

    // Optional: if using @PreAuthorize with permission evaluator
    @Bean
    public DefaultMethodSecurityExpressionHandler methodSecurityExpressionHandler(
            LeosPermissionEvaluator leosPermissionEvaluator) {
        DefaultMethodSecurityExpressionHandler handler = new DefaultMethodSecurityExpressionHandler();
        handler.setPermissionEvaluator(leosPermissionEvaluator);
        handler.setDefaultRolePrefix("");
        return handler;
    }
}