package eu.europa.ec.digit.leos.pilot.export.service;

import org.springframework.web.multipart.MultipartFile;

public interface LeosPrefinalisationService {
    byte[] applyMetadata(MultipartFile inputFile);
    String applyMetadataAsync(MultipartFile inputFile, String callbackUrl);
}