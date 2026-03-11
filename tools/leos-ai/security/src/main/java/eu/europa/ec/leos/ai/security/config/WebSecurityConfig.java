package eu.europa.ec.leos.ai.security.config;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.CachingUserDetailsService;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserCache;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.cache.SpringCacheBasedUserCache;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import org.springframework.web.client.RestTemplate;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import eu.europa.ec.leos.ai.security.service.JwtUserDetailsService;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@ImportResource("classpath:eu/europa/ec/leos/ai/configContext.xml")
public class WebSecurityConfig {

	@Value("${ai.jwt.auth.enabled}")
	private boolean jwtAuthEnabled;

	@Value("${ai.jwt.auth.user.details.cache.expiration.min}")
	private int userDetailsCacheExpirationInMin;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.headers((headers) -> headers
						.frameOptions((frameOptions) -> frameOptions
								.disable()
						)
				);
		http.csrf(AbstractHttpConfigurer::disable);
		return http.build();
	}

	@Bean
	public JwtAuthenticationEntryPoint JwtAuthenticationEntryPoint() {
		return new JwtAuthenticationEntryPoint();
	}

	@Bean
	public UserDetailsService JwtUserDetailsService() {
		return new JwtUserDetailsService();
	}

	@Bean
	UserCache JwtUserCache() {
		Cache<Object, Object> userCache = Caffeine.newBuilder()
				.expireAfterWrite(userDetailsCacheExpirationInMin, TimeUnit.MINUTES)
				.maximumSize(100)
				.build();
		return new SpringCacheBasedUserCache(new CaffeineCache("userCache", userCache));
	}

	@Bean
	public UserDetailsService CachingUserDetailsService(JwtUserDetailsService userDetailsService) {
		CachingUserDetailsService cachingUserDetailsService = new CachingUserDetailsService(userDetailsService);
		cachingUserDetailsService.setUserCache(JwtUserCache());
		return cachingUserDetailsService;
	}

	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		// Replace with a real encoder for production!
		return new PasswordEncoder() {
			@Override
			public String encode(CharSequence charSequence) {
				return charSequence.toString();
			}
			@Override
			public boolean matches(CharSequence charSequence, String s) {
				return true;
			}
		};
	}

	@Bean
	public StrictHttpFirewall httpFirewall() {
		return new StrictHttpFirewall();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
		return authConfig.getAuthenticationManager();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		/*if (jwtAuthEnabled) {
			http.authorizeHttpRequests(authz -> authz
					.requestMatchers("/token").permitAll()
					.anyRequest().authenticated()
			);
		} else {
			http.anonymous(anon -> anon.disable())
					.authorizeHttpRequests(authz -> authz
							.requestMatchers("/**").permitAll()
					);
		}*/
		http.anonymous(anon -> anon.disable())
				.authorizeHttpRequests(authz -> authz
						.requestMatchers("/**").permitAll()
						.requestMatchers("/api/**").permitAll()
						.requestMatchers("/client").permitAll()
						.requestMatchers("/client/**").permitAll()
				);

		return http.build();
	}
}
