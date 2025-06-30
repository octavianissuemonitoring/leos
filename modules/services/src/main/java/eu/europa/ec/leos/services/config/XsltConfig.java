package eu.europa.ec.leos.services.config;

import net.sf.saxon.Configuration;
import net.sf.saxon.TransformerFactoryImpl;
import net.sf.saxon.trans.XPathException;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamSource;
import java.io.IOException;

@org.springframework.context.annotation.Configuration
public class XsltConfig {

    @Bean(name = "transformerFactory")
    public TransformerFactory transformerFactory() throws IOException, XPathException {
        StreamSource configSource = new StreamSource();
        configSource.setInputStream(new ClassPathResource("eu/europa/ec/leos/xslt/saxonConfig.xml").getInputStream());

        Configuration configuration = Configuration.readConfiguration(configSource);
        return new TransformerFactoryImpl(configuration);
    }

    @Bean(name = "xsltTransformer")
    public Transformer xsltTransformer() throws IOException, TransformerException {
        StreamSource xsltSource = new StreamSource();
        xsltSource.setInputStream(new ClassPathResource("eu/europa/ec/leos/xslt/templates/fmx2akn-leos.xslt").getInputStream());

        return transformerFactory().newTransformer(xsltSource);
    }
}
