package eu.europa.ec.leos.security.config;

import eu.europa.ec.leos.security.ConfigurableMappableAttributesRetriever;
import eu.europa.ec.leos.security.JeePreAuthSuccessHandler;
import eu.europa.ec.leos.security.LeosSecurityUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.Http403ForbiddenEntryPoint;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationProvider;
import org.springframework.security.web.authentication.preauth.j2ee.J2eeBasedPreAuthenticatedWebAuthenticationDetailsSource;
import org.springframework.security.web.authentication.preauth.j2ee.J2eePreAuthenticatedProcessingFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Value("${leos.content.script.security.policy}")
    private String contentScriptSecurityPolicy;

    @Autowired(required = false)
    private LeosSecurityUserService leosSecurityUserService;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .requestMatchers()
                .antMatchers("/api/secured/*", "/ui/*")
                .and()
                .authorizeRequests()
                .anyRequest().authenticated()
                .and()
                .exceptionHandling()
                .authenticationEntryPoint(http403EntryPoint())
                .and()
                .addFilterAfter(jeePreAuthenticatedFilter(), org.springframework.security.web.authentication.preauth.AbstractPreAuthenticatedProcessingFilter.class)
                .sessionManagement()
                .sessionFixation().none()
                .and()
                .csrf()
                .disable()
                .headers()
                .frameOptions().sameOrigin()
                .httpStrictTransportSecurity().disable()
                .and()
                .headers()
                .contentSecurityPolicy("default-src 'self' https://cdn.mathjax.org " + contentScriptSecurityPolicy + "; " +
                        "script-src 'self' https://cdn.mathjax.org " + contentScriptSecurityPolicy + " 'unsafe-inline' 'unsafe-eval' blob:; " +
                        "style-src 'self' https://cdn.mathjax.org " + contentScriptSecurityPolicy + " 'unsafe-inline'; " +
                        "img-src 'self' https://cdn.mathjax.org " + contentScriptSecurityPolicy + " data:;");
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.authenticationProvider(preauthAuthProvider());
    }

    @Bean
    public AuthenticationEntryPoint http403EntryPoint() {
        return new Http403ForbiddenEntryPoint();
    }

    @Bean
    public J2eePreAuthenticatedProcessingFilter jeePreAuthenticatedFilter() throws Exception {
        J2eePreAuthenticatedProcessingFilter filter = new J2eePreAuthenticatedProcessingFilter();
        filter.setAuthenticationManager(authenticationManager());
        filter.setContinueFilterChainOnUnsuccessfulAuthentication(true);
        filter.setAuthenticationDetailsSource(authenticationDetailsSource());
        filter.setAuthenticationFailureHandler(jeePreAuthFailureHandler());
        filter.setAuthenticationSuccessHandler(jeePreAuthSuccessHandler());
        return filter;
    }

    @Bean
    public J2eeBasedPreAuthenticatedWebAuthenticationDetailsSource authenticationDetailsSource() {
        J2eeBasedPreAuthenticatedWebAuthenticationDetailsSource detailsSource =
                new J2eeBasedPreAuthenticatedWebAuthenticationDetailsSource();
        detailsSource.setMappableRolesRetriever(j2eeMappableRolesRetriever());
        return detailsSource;
    }

    @Bean
    public ConfigurableMappableAttributesRetriever j2eeMappableRolesRetriever() {
        return new ConfigurableMappableAttributesRetriever();
    }

    @Bean
    public PreAuthenticatedAuthenticationProvider preauthAuthProvider() {
        PreAuthenticatedAuthenticationProvider provider = new PreAuthenticatedAuthenticationProvider();
        if (leosSecurityUserService != null) {
            provider.setPreAuthenticatedUserDetailsService(leosSecurityUserService);
        }
        return provider;
    }

    @Bean
    public SimpleUrlAuthenticationFailureHandler jeePreAuthFailureHandler() {
        SimpleUrlAuthenticationFailureHandler handler = new SimpleUrlAuthenticationFailureHandler();
        handler.setUseForward(true);
        return handler;
    }

    @Bean
    public JeePreAuthSuccessHandler jeePreAuthSuccessHandler() {
        return new JeePreAuthSuccessHandler();
    }
}
