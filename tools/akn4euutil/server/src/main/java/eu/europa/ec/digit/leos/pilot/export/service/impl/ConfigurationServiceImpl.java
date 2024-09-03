package eu.europa.ec.digit.leos.pilot.export.service.impl;

import eu.europa.ec.digit.leos.pilot.export.service.ConfigurationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ConfigurationServiceImpl implements ConfigurationService {
    private final ConfigurationManager configurationManager;

    public ConfigurationServiceImpl(ConfigurationManager configurationManager) {
        this.configurationManager = configurationManager;
    }

    @Override
    public String getLegisWriteUrl() {
        return this.configurationManager.getLegisWriteUrl();
    }

    @Override
    public String getLegisWriteConverterUri() {
        return this.configurationManager.getLegisWriteConverterUri();
    }

    @Component
    private static class ConfigurationManager {
        @Value("${leos.legiswrite.url}")
        private String leosLegisWriteUrl;

        @Value("${leos.legiswrite.converter.uri}")
        private String leosLegisWriteConverterUri;

        public ConfigurationManager(){}

        public String getLegisWriteUrl() {
            return (StringUtils.hasLength(this.leosLegisWriteUrl)) ? this.leosLegisWriteUrl : "";
        }

        public String getLegisWriteConverterUri() {
            return (StringUtils.hasLength(this.leosLegisWriteConverterUri)) ? this.leosLegisWriteConverterUri : "";
        }
    }
}
