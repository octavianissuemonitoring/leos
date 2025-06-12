package eu.europa.ec.leos.services.config;

import freemarker.log.Logger;
import freemarker.template.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.ui.freemarker.FreeMarkerConfigurationFactoryBean;

import java.io.IOException;
import java.util.Properties;

@Configuration
@PropertySource("classpath:eu/europa/ec/leos/freemarker/freemarkerContext.properties")
public class FreemarkerConfig {

    // Property source for freemarkerContext.properties
//    @Bean
//    public static PropertySourcesPlaceholderConfigurer freemarkerPropertiesPlaceHolderConfigurer() {
//        PropertySourcesPlaceholderConfigurer configurer = new PropertySourcesPlaceholderConfigurer();
//        configurer.setLocation(
//                new org.springframework.core.io.ClassPathResource("eu/europa/ec/leos/freemarker/freemarkerContext.properties")
//        );
//        configurer.setIgnoreUnresolvablePlaceholders(true);
//        return configurer;
//    }

    // freemarkerProperties from properties file
    @Bean
    public Properties freemarkerProperties() throws IOException {
        Properties properties = new Properties();
        properties.load(getClass().getClassLoader().getResourceAsStream(
                "eu/europa/ec/leos/freemarker/freemarker.properties"
        ));
        return properties;
    }

    // Freemarker logger setup
    @Bean
    public Logger freemarkerLogger() throws ClassNotFoundException {
        Logger.selectLoggerLibrary(Logger.LIBRARY_SLF4J);
        return Logger.getLogger("freemarker");
    }

    // FreeMarker Configuration Factory
    @Bean
    @Primary
    public FreeMarkerConfigurationFactoryBean freemarkerConfiguration(
            @Value("${leos.freemarker.ftl.path}") String templateLoaderPath,
            @Qualifier("freemarkerProperties") Properties freemarkerProperties
    ) {
        FreeMarkerConfigurationFactoryBean bean = new FreeMarkerConfigurationFactoryBean();
        bean.setTemplateLoaderPath(templateLoaderPath);
        bean.setPreferFileSystemAccess(false);
        bean.setFreemarkerSettings(freemarkerProperties);
        return bean;
    }

    // FreeMarker Version
    @Bean
    public Version version(@Qualifier("freemarkerProperties") Properties freemarkerProperties) {
        String ver = freemarkerProperties.getProperty("incompatible_improvements");
        return new Version(ver);
    }

    // DefaultObjectWrapperBuilder
    @Bean
    public DefaultObjectWrapperBuilder defaultObjectWrapperBuilder(Version version) {
        return new DefaultObjectWrapperBuilder(version);
    }

    // DefaultObjectWrapper
    @Bean
    public DefaultObjectWrapper defaultObjectWrapper(DefaultObjectWrapperBuilder builder) {
        return builder.build();
    }

    // EnumModels
    @Bean
    public TemplateHashModel enumModels(DefaultObjectWrapper defaultObjectWrapper) {
        return defaultObjectWrapper.getEnumModels();
    }
}

