package eu.europa.ec.leos.services.config;

import net.sf.saxon.Configuration;
import net.sf.saxon.TransformerFactoryImpl;
import org.springframework.context.annotation.Bean;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamSource;
import java.io.InputStream;

@org.springframework.context.annotation.Configuration
public class XsltConfig {

    @Bean
    public TransformerFactory transformerFactory() throws Exception {
        // Load Saxon configuration XML
        try (InputStream configStream = getClass().getClassLoader().getResourceAsStream(
                "eu/europa/ec/leos/xslt/saxonConfig.xml")) {
            if (configStream == null) {
                throw new IllegalStateException("Cannot find saxonConfig.xml on classpath");
            }
            // Saxon Configuration.readConfiguration expects a StreamSource
            StreamSource source = new StreamSource(configStream);
            Configuration saxonConfig = Configuration.readConfiguration(source);
            return new TransformerFactoryImpl(saxonConfig);
        }
    }

    @Bean
    public Transformer xsltTransformer(TransformerFactory transformerFactory) throws Exception {
        // Load XSLT file
        try (InputStream xsltStream = getClass().getClassLoader().getResourceAsStream(
                "eu/europa/ec/leos/xslt/templates/fmx2akn-leos.xslt")) {
            if (xsltStream == null) {
                throw new IllegalStateException("Cannot find fmx2akn-leos.xslt on classpath");
            }
            StreamSource xsltSource = new StreamSource(xsltStream);
            return transformerFactory.newTransformer(xsltSource);
        }
    }
}
