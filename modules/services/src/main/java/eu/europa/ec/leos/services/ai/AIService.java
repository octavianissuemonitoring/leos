package eu.europa.ec.leos.services.ai;

import eu.europa.ec.leos.domain.ai.AnalysisStatus;
import eu.europa.ec.leos.domain.ai.ClassificationResponse;
import eu.europa.ec.leos.domain.repository.document.FinancialStatement;

import java.util.List;

public interface AIService {
    List<String> getCategories();

    void prepareAnalysis(final String proposalRef);

    void startClassification(final String proposalRef);

    ClassificationResponse getClassifications(final String proposalRef);

    void updateClassification(final String classificationId, final List<String> categories, final String explanation, final String elementContent,
                              final boolean validated);

    void updateProvision(final String proposalRef, final String elementId, final String elementContent, final String provisionId);

    AnalysisStatus getAnalysisStatus(final String proposalRef);

    void startClassification(final String proposalRef);

    ClassificationResponse getClassifications(final String proposalRef);

    void updateClassification(final String classificationId, final List<String> categories, final String explanation, final String elementContent,
                              final boolean validated);

    void updateProvision(final String proposalRef, final String elementId, final String elementContent, final String provisionId);

    FinancialStatement prefillDigitalDimensionsLFDS(final String proposalRef, final String analysisType) throws Exception;
}
