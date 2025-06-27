package eu.europa.ec.leos.services.config;

import freemarker.template.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ui.freemarker.FreeMarkerConfigurationFactoryBean;

import java.io.IOException;
import java.util.Properties;

@Configuration
@PropertySource(value = "classpath:eu/europa/ec/leos/freemarker/freemarkerContext.properties", ignoreResourceNotFound = true)
public class FreemarkerConfig {

    @Value("${leos.freemarker.ftl.path}")
    private String templateLoaderPath;

    @Bean(name = "freemarkerProperties")
    public Properties freemarkerProperties() throws IOException {
        Properties properties = new Properties();
        properties.load(new ClassPathResource("eu/europa/ec/leos/freemarker/freemarker.properties").getInputStream());
        return properties;
    }

    @Bean(name = "freemarkerLogger")
    public Object freemarkerLogger() throws ClassNotFoundException {
        freemarker.log.Logger.selectLoggerLibrary(freemarker.log.Logger.LIBRARY_SLF4J);
        return new Object();
    }

    @Bean(name = "freemarkerConfiguration")
    @DependsOn("freemarkerLogger")
    public FreeMarkerConfigurationFactoryBean freemarkerConfiguration() throws IOException {
        FreeMarkerConfigurationFactoryBean factory = new FreeMarkerConfigurationFactoryBean();
        factory.setTemplateLoaderPath(templateLoaderPath);
        factory.setPreferFileSystemAccess(false);
        factory.setFreemarkerSettings(freemarkerProperties());
        return factory;
    }

    @Bean(name = "version")
    public Version version() throws IOException {
        Properties props = freemarkerProperties();
        return new Version(props.getProperty("incompatible_improvements"));
    }

    @Bean(name = "defaultObjectWrapperBuilder")
    public DefaultObjectWrapperBuilder defaultObjectWrapperBuilder() throws IOException {
        return new DefaultObjectWrapperBuilder(version());
    }

    @Bean(name = "defaultObjectWrapper")
    public DefaultObjectWrapper defaultObjectWrapper() throws IOException {
        return defaultObjectWrapperBuilder().build();
    }

    @Bean(name = "enumModels")
    public TemplateHashModel enumModels() throws IOException {
        return defaultObjectWrapper().getEnumModels();
    }
}
