package eu.europa.ec.digit.leos.pilot.export.service;

import eu.europa.ec.digit.leos.pilot.export.model.ImportOptionsFormat;
import org.springframework.web.multipart.MultipartFile;

public interface MetadataService {
    byte[] applyMetadata(MultipartFile inputFile);
    byte[] applyMetadataExt(MultipartFile inputFile, String importOptions, ImportOptionsFormat importOptionsFormat);
}