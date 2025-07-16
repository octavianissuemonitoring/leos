package eu.europa.ec.digit.leos.pilot.export.service;

import java.util.Map;

public interface LeosPrefinalisationService {
    byte[] applyMetadata(Map<String, Object> zipContent);
    String applyMetadataAsync(Map<String, Object> zipContent, String callbackUrl);
}