package eu.europa.ec.leos.ai.services;

import eu.europa.ec.leos.ai.model.AnalysisResults;
import eu.europa.ec.leos.ai.model.AnalysisStatus;
import eu.europa.ec.leos.ai.model.ClassificationResponse;
import eu.europa.ec.leos.ai.model.AICategories;
import io.atlassian.fugue.Pair;
import java.util.List;
import java.util.Map;

public interface AIService {
    List<String> getCategories();

    void prepareAnalysis(final String billContent, final String billRef);

    Pair<AnalysisStatus, Map<String, String>> getAnalysisStatus(final String billRef, final String metadataAI);

    void startClassification(final String billRef, final String billDocument);

    ClassificationResponse getClassifications(final String billRef);

    void updateProvision(final String billRef, final String provisionId, final String elementId, final String elementContent);

    void updateClassification(final String classificationId, final List<String> categories, final String explanation, final String elementContent,
                              final boolean validated);

    AnalysisResults prefillDigitalDimensionsLFDS(final String billRef, final AICategories analysisType, final String aiMetadata) throws Exception;

    AnalysisResults prefillAllDigitalDimensionsLFDS(final String billRef, final String aiMetadata) throws Exception;
}
