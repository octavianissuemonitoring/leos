package eu.europa.ec.leos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

//@Configuration
//@EnableWebSecurity
public class SecurityConfig {

    // SecurityFilterChain for the 'leos-default' profile (e.g., traditional login)
//    @Bean
//    @Profile("leos-default") // This bean is active when 'leos-default' profile is active
//    public SecurityFilterChain leosDefaultSecurityFilterChain(HttpSecurity http) throws Exception {
//        http
//                .authorizeHttpRequests(authorize -> authorize
//                        .requestMatchers(
//                                new AntPathRequestMatcher("/api/secured/**"),
//                                new AntPathRequestMatcher("/ui/**")
//                        ).authenticated()
//                        .requestMatchers(new AntPathRequestMatcher("/ui/api/**")).permitAll()
//                        .anyRequest().authenticated()
//                )
//                .formLogin(formLogin -> formLogin.disable()) // Example: Disable default form login
//                .httpBasic(httpBasic -> {}) // Example: Enable basic authentication
//                .csrf(csrf -> csrf.disable()); // IMPORTANT: Re-enable and configure CSRF in production
//
//        return http.build();
//    }

    // SecurityFilterChain for the 'saml' profile (e.g., SAML authentication)
    @Bean
    @Profile("saml") // This bean is active when 'saml' profile is active
    public SecurityFilterChain samlSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(
                                new AntPathRequestMatcher("/api/secured/**"),
                                new AntPathRequestMatcher("/ui/**"),
                                new AntPathRequestMatcher("/saml/**") // SAML specific endpoint
                        ).authenticated()
                        .requestMatchers(new AntPathRequestMatcher("/ui/api/**")).permitAll()
                        .anyRequest().authenticated()
                )
                // Configure SAML authentication here (e.g., .saml2Login(Customizer.withDefaults()))
                // Requires appropriate Spring Security SAML dependencies
                .csrf(csrf -> csrf.disable()); // IMPORTANT: Re-enable and configure CSRF in production

        return http.build();
    }

    // You would also define your authentication manager, UserDetailsService,
    // and SAML-specific beans (e.g., RelyingPartyRegistrationRepository) within their
    // respective profile-annotated @Configuration classes or methods if they differ.
}