package eu.europa.ec.leos.integration;

import eu.europa.ec.leos.domain.ai.AnalysisResults;
import eu.europa.ec.leos.domain.ai.AnalysisStatus;
import eu.europa.ec.leos.domain.ai.ClassificationResponse;
import eu.europa.ec.leos.domain.ai.AICategories;
import io.atlassian.fugue.Pair;

import java.util.List;
import java.util.Map;

public interface AIProvider {
    List<String> getCategories();

    void prepareAnalysis(final String billRef, final byte[] billContent);

    void startClassification(final String billRef, final byte[] billContent);

    ClassificationResponse getClassifications(final String billRef);

    Pair<AnalysisStatus, Map<String, String>> getAnalysisStatus(final String billRef, final String metadataAI);

    void updateProvision(final String billRef, final String provisionId, final String elementId, final String elementContent);

    void updateClassification(final String classificationId, final List<String> categories, final String explanation, final String elementContent,
                              final boolean validated);

    AnalysisResults prefillDigitalDimensionsLFDS(final String billRef, final AICategories analysisType, final String aiMetadata) throws Exception;

    AnalysisResults prefillAllDigitalDimensionsLFDS(final String billRef, final String aiMetadata) throws Exception;
}
