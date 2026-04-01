package eu.europa.ec.leos.ai.model;

import lombok.Data;

import java.util.Map;

@Data
public class AnalysisStatusAndMetadata {
    AnalysisStatus analysisStatus;
    Map<String, String> metadataAI;
}
