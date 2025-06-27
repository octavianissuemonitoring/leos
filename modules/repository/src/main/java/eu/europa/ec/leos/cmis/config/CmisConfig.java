package eu.europa.ec.leos.cmis.config;


import eu.europa.ec.leos.cmis.CmisSessionFactoryImpl;
import org.apache.chemistry.opencmis.client.api.Session;
import org.apache.chemistry.opencmis.client.api.SessionFactory;
import org.apache.chemistry.opencmis.client.runtime.SessionFactoryImpl;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;

@Configuration
public class CmisConfig {

    @Bean(name = "cmisSessionFactory")
    public SessionFactory cmisSessionFactory() {
        return SessionFactoryImpl.newInstance();
    }

    @Bean(name = "leosSessionFactory")
    public CmisSessionFactoryImpl leosSessionFactory() {
        return new CmisSessionFactoryImpl();
    }

    @Bean(name = "cmisSession")
    @Lazy
    @Scope(proxyMode = ScopedProxyMode.TARGET_CLASS)
    public Session cmisSession() {
        return leosSessionFactory().createSession();
    }
}
