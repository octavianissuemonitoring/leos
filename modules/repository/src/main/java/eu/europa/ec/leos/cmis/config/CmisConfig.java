package eu.europa.ec.leos.cmis.config;
import eu.europa.ec.leos.cmis.CmisSessionFactoryImpl;
import org.apache.chemistry.opencmis.client.api.Session;
import org.apache.chemistry.opencmis.client.runtime.SessionFactoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;

@Configuration
public class CmisConfig {

    @Bean
    public SessionFactoryImpl cmisSessionFactory() {
        return SessionFactoryImpl.newInstance();
    }

    @Bean
    public CmisSessionFactoryImpl leosSessionFactory() {
        return new CmisSessionFactoryImpl();
    }

    @Bean
    @Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
    @Lazy
    public Session cmisSession(CmisSessionFactoryImpl leosSessionFactory) {
        return leosSessionFactory.createSession();
    }
}

