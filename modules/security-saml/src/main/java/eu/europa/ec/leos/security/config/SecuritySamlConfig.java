package eu.europa.ec.leos.security.config;

import eu.europa.ec.leos.security.LeosSecuritySAMLUserService;
import eu.europa.ec.leos.security.SAMLAuthenticationSuccessHandler;
import eu.europa.ec.leos.security.SecurityUserProvider;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.MultiThreadedHttpConnectionManager;
import org.apache.velocity.app.VelocityEngine;
import org.opensaml.saml2.metadata.provider.MetadataProvider;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.xml.parse.StaticBasicParserPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.saml.*;
import org.springframework.security.saml.context.SAMLContextProviderImpl;
import org.springframework.security.saml.key.JKSKeyManager;
import org.springframework.security.saml.log.SAMLDefaultLogger;
import org.springframework.security.saml.metadata.*;
import org.springframework.security.saml.parser.ParserPoolHolder;
import org.springframework.security.saml.processor.*;
import org.springframework.security.saml.util.VelocityFactory;
import org.springframework.security.saml.websso.*;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.util.*;

@Configuration
@EnableWebSecurity
@ComponentScan(basePackages = "org.springframework.security.saml")
public class SecuritySamlConfig extends WebSecurityConfigurerAdapter {

    @Value("${leos.mapping.url}")
    private String leosMappingUrl;

    @Value("${leos.content.script.security.policy}")
    private String contentScriptSecurityPolicy;

    @Autowired
    private SecurityUserProvider securityUserProvider;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .authorizeRequests()
                .anyRequest().authenticated()
                .and()
                .exceptionHandling()
                .authenticationEntryPoint(samlEntryPoint())
                .and()
                .addFilterBefore(metadataGeneratorFilter(), org.springframework.security.web.context.request.async.WebAsyncManagerIntegrationFilter.class)
                .addFilterAfter(samlFilter(), org.springframework.security.web.authentication.preauth.AbstractPreAuthenticatedProcessingFilter.class)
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
        auth.authenticationProvider(samlAuthenticationProvider());
    }

    @Bean
    public SAMLEntryPoint samlEntryPoint() {
        SAMLEntryPoint entryPoint = new SAMLEntryPoint();
        WebSSOProfileOptions profileOptions = new WebSSOProfileOptions();
        profileOptions.setIncludeScoping(false);
        entryPoint.setDefaultProfileOptions(profileOptions);
        return entryPoint;
    }

    @Bean
    public FilterChainProxy samlFilter() throws Exception {
        List<SecurityFilterChain> chains = new ArrayList<>();
        chains.add(new DefaultSecurityFilterChain(new AntPathRequestMatcher("/saml/metadata/**"), metadataDisplayFilter()));
        chains.add(new DefaultSecurityFilterChain(new AntPathRequestMatcher("/saml/SSO/**"), samlWebSSOProcessingFilter()));
        return new FilterChainProxy(chains);
    }

    @Bean
    public SAMLDefaultLogger samlLogger() {
        return new SAMLDefaultLogger();
    }

    @Bean
    public JKSKeyManager keyManager() {
        Map<String, String> passwords = new HashMap<>();
        passwords.put("apollo", "nalle123");
        return new JKSKeyManager(
                new ClassPathResource("eu/europa/ec/leos/samlKeystore.jks"),
                "nalle123",
                passwords,
                "apollo"
        );
    }

    @Bean
    public MetadataGeneratorFilter metadataGeneratorFilter() {
        MetadataGenerator generator = new MetadataGenerator();
        generator.setEntityId(leosMappingUrl + "/saml/metadata");
        generator.setEntityBaseURL(leosMappingUrl);

        ExtendedMetadata extendedMetadata = new ExtendedMetadata();
        extendedMetadata.setSignMetadata(false);
        extendedMetadata.setIdpDiscoveryEnabled(false);
        generator.setExtendedMetadata(extendedMetadata);

        return new MetadataGeneratorFilter(generator);
    }

    @Bean
    public MetadataDisplayFilter metadataDisplayFilter() {
        return new MetadataDisplayFilter();
    }

    @Bean
    public CachingMetadataManager metadata() throws MetadataProviderException {
        List<MetadataProvider> providers = new ArrayList<>();
        return new CachingMetadataManager(providers);
    }

    @Bean
    public SAMLAuthenticationProvider samlAuthenticationProvider() {
        SAMLAuthenticationProvider provider = new SAMLAuthenticationProvider();
        provider.setUserDetails(leosSecuritySAMLUserService());
        provider.setForcePrincipalAsString(false);
        return provider;
    }

    @Bean
    public LeosSecuritySAMLUserService leosSecuritySAMLUserService() {
        return new LeosSecuritySAMLUserService(securityUserProvider);
    }

    @Bean
    public SAMLContextProviderImpl contextProvider() {
        return new SAMLContextProviderImpl();
    }

    @Bean
    public SAMLProcessingFilter samlWebSSOProcessingFilter() throws Exception {
        SAMLProcessingFilter filter = new SAMLProcessingFilter();
        filter.setAuthenticationManager(authenticationManager());
        filter.setAuthenticationSuccessHandler(successRedirectHandler());
        filter.setAuthenticationFailureHandler(failureRedirectHandler());
        return filter;
    }

    @Bean
    public SAMLAuthenticationSuccessHandler successRedirectHandler() {
        return new SAMLAuthenticationSuccessHandler();
    }

    @Bean
    public SimpleUrlAuthenticationFailureHandler failureRedirectHandler() {
        SimpleUrlAuthenticationFailureHandler handler = new SimpleUrlAuthenticationFailureHandler();
        handler.setUseForward(true);
        return handler;
    }

    @Bean
    public SAMLProcessorImpl processor() {
        List<SAMLBinding> bindings = Arrays.asList(
                redirectBinding(),
                postBinding(),
                artifactBinding(),
                soapBinding(),
                paosBinding()
        );
        return new SAMLProcessorImpl(bindings);
    }

    @Bean
    public WebSSOProfileConsumerImpl webSSOprofileConsumer() {
        return new WebSSOProfileConsumerImpl();
    }

    @Bean
    public WebSSOProfileConsumerHoKImpl hokWebSSOprofileConsumer() {
        return new WebSSOProfileConsumerHoKImpl();
    }

    @Bean
    public WebSSOProfileImpl webSSOprofile() {
        return new WebSSOProfileImpl();
    }

    @Bean
    public WebSSOProfileConsumerHoKImpl hokWebSSOProfile() {
        return new WebSSOProfileConsumerHoKImpl();
    }

    @Bean
    public WebSSOProfileECPImpl ecpprofile() {
        return new WebSSOProfileECPImpl();
    }

    @Bean
    public SingleLogoutProfileImpl logoutprofile() {
        return new SingleLogoutProfileImpl();
    }

    @Bean
    public HTTPPostBinding postBinding() {
        return new HTTPPostBinding(parserPool(), velocityEngine());
    }

    @Bean
    public HTTPRedirectDeflateBinding redirectBinding() {
        return new HTTPRedirectDeflateBinding(parserPool());
    }

    @Bean
    public HTTPArtifactBinding artifactBinding() {
        ArtifactResolutionProfileImpl artifactResolutionProfile = new ArtifactResolutionProfileImpl(httpClient());
        artifactResolutionProfile.setProcessor(new SAMLProcessorImpl(soapBinding()));
        return new HTTPArtifactBinding(parserPool(), velocityEngine(), artifactResolutionProfile);
    }

    @Bean
    public HTTPSOAP11Binding soapBinding() {
        return new HTTPSOAP11Binding(parserPool());
    }

    @Bean
    public HTTPPAOS11Binding paosBinding() {
        return new HTTPPAOS11Binding(parserPool());
    }

    @Bean
    public HttpClient httpClient() {
        return new HttpClient(new MultiThreadedHttpConnectionManager());
    }

    @Bean
    public SAMLBootstrap samlBootstrap() {
        return new SAMLBootstrap();
    }

    @Bean
    public VelocityEngine velocityEngine() {
        return VelocityFactory.getEngine();
    }

    @Bean(initMethod = "initialize")
    public StaticBasicParserPool parserPool() {
        return new StaticBasicParserPool();
    }

    @Bean
    public ParserPoolHolder parserPoolHolder() {
        return new ParserPoolHolder();
    }
}