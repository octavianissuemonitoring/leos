package eu.europa.ec.leos.integration.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import eu.europa.ec.leos.domain.ai.AICategories;
import eu.europa.ec.leos.domain.ai.AnalysisProvision;
import eu.europa.ec.leos.domain.ai.AnalysisResults;
import eu.europa.ec.leos.domain.ai.AnalysisStatus;
import eu.europa.ec.leos.domain.ai.ClassificationResponse;
import eu.europa.ec.leos.integration.AIProvider;
import io.atlassian.fugue.Pair;
import lombok.Data;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestOperations;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;
import org.w3c.dom.Document;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AIClientImpl implements AIProvider {
    private static final String AI_URL_MUST_NOT_BE_NULL = "AI url must not be null!";
    private static final String AI_LOGIN_MUST_NOT_BE_NULL = "AI login must not be null!";
    private static final String AI_PWD_MUST_NOT_BE_NULL = "AI pwd must not be null!";

    private static final String pipeline = "ml";

    private static final Logger LOG = LoggerFactory.getLogger(AIClientImpl.class);

    private static final String tokenUri = "login";

    private String token;

    @Value("#{integrationProperties['leos.ai.url']}")
    private String aiUrl;

    @Value("#{integrationProperties['leos.ai.username']}")
    private String aiLogin;

    @Value("${leos.ai.auth}")
    private boolean aiAuth;

    @Value("${leos.ai.password}")
    private String aiPwd;

    @Value("${leos.ai.prepare.analysis}")
    private String prepareAnalysisUri;

    @Value("${leos.ai.start.classifications}")
    private String startClassificationUri;

    @Value("${leos.ai.classifications}")
    private String getClassificationUri;

    @Value("${leos.ai.update.provision}")
    private String updateProvisionUri;

    @Value("${leos.ai.update.classification}")
    private String updateClassificationUri;

    @Value("${leos.ai.categories}")
    private String getCategoriesUri;

    @Value("${leos.ai.status}")
    private String getStatusUri;

    @Value("${leos.ai.analysis}")
    private String getAnalysisUri;

    @Value("${leos.ai.analysis.category}")
    private String getAnalysisFromCategoryUri;

    @Value("#{integrationProperties['leos.ai.client.id']}")
    private String aiClientId;

    @Value("#{integrationProperties['leos.ai.client.secret']}")
    private String aiClientSecret;

    @Autowired
    private RestOperations restTemplate;

    @Data
    private class AnalysisStatusAndMetadata {
        AnalysisStatus analysisStatus;
        Map<String, String> metadataAI;
    }

    @Data
    private static class TaskResult {
        private String execution_id;
        private int document_count;
        private List<LinkedHashMap> output_data;
    }

    @Data
    private static class TasksResponse {
        private String task_id;
        private String status;
        private int progress;
        private String message;
        private TaskResult result;
        private String error;
        public String created_at;
        public String updated_at;
    }

    @Data
    private static class TokenResponse {
        private String access_token;
        private String refresh_token;
        private String token_type;
    }

    private static class Provision {
        public String article_heading;
        public String eId;
        public String text;
        public int id;
    }

    @Data
    private static class ImportResponse {
        private String celex;
        private List<Provision> results;
    }

    @Data
    private static class ImportRequest {
        private String celex;
        private List<Provision> provisions;
    }

    @Data
    private static class GetResourceResultsResponse {
        private String celex;
        private String eli;
        private String preface;
        private String year;
        private String act_type;
        private int provisions_count;
    }

    @Data
    private static class GetResourceResponse {
        private int total;
        private int limit;
        private int offset;
        private List<GetResourceResultsResponse> results;
    }

    @Data
    private static class StartClassificationResponse {
        private String message;
        private String task_id;
        private String celex;
        private String pipeline;
    }

    @Data
    private static class StartAnalysisRequest {
        private List<AnalysisProvision> provisions;
    }

    @Data
    private static class StartAnalysisResponse {
        private int id;
        private String message;
        private String task_id;
        private String celex;
        private String pipeline;
        private String analysis_type;
    }

    @Data
    private static class AnalysisResponse {
        private int total;
        private int limit;
        private int offset;
        private List<LinkedHashMap> results;
    }

    @Data
    public class UpdateClassificationRequest {
        private String classificationId;
        private List<String> categories;
        private String explanation;
        private String content;
        private boolean validated;
    }

    @Override
    public void prepareAnalysis(final String billRef, final byte[] billContent) {
        startClassification(billRef, billContent);
    }

    @Override
    public void startClassification(final String billRef, final byte[] billContent) {
        if (billContent == null || billRef == null || billContent.length == 0) {
            throw new RestClientException("Error starting classification. - ");
        }
        String billXml = new String(billContent, StandardCharsets.UTF_8);
        String uri = aiUrl + startClassificationUri;

        UriComponents uriComponents = UriComponentsBuilder.fromHttpUrl(uri)
                .buildAndExpand(billRef);

        HttpHeaders headers = getDefaultHttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE);

        HttpEntity<?> request = new HttpEntity<>(billXml, headers);
        try {
            ResponseEntity<String> entity = restTemplate.exchange(uriComponents.toUriString(), HttpMethod.PUT, request,
                    String.class);
        } catch (Exception ex) {
            throw new RestClientException("Error starting classification. - ", ex);
        }
    }

    @Override
    public ClassificationResponse getClassifications(final String billRef) {
        return getClassification(billRef);
    }


    @Override
    public void updateProvision(final String billRef, final String provisionId, final String elementId, final String elementContent) {
        String uri = aiUrl + updateProvisionUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE);

        UriComponents uriComponents = UriComponentsBuilder.fromHttpUrl(uri)
                .buildAndExpand(billRef, elementId, provisionId);

        HttpEntity<?> request = new HttpEntity<>(elementContent, headers);
        try {
            ResponseEntity<Object> entity = restTemplate.exchange(uriComponents.toUriString(), HttpMethod.PUT, request,
                    Object.class);
        } catch (Exception ex) {
            throw new RestClientException("Error updating classification. - ", ex);
        }
    }

    @Override
    public void updateClassification(final String classificationId, final List<String> categories, final String explanation, final String elementContent,
                                     final boolean validated) {
        String uri = aiUrl + updateClassificationUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

        UpdateClassificationRequest updateClassificationRequest = new UpdateClassificationRequest();
        updateClassificationRequest.setContent(elementContent);
        updateClassificationRequest.setExplanation(explanation);
        updateClassificationRequest.setCategories(categories);
        updateClassificationRequest.setValidated(validated);

        HttpEntity<?> request = new HttpEntity<>(updateClassificationRequest, headers);
        try {
            ResponseEntity<String> entity = restTemplate.exchange(uri, HttpMethod.PUT, request,
                    String.class);
        } catch (Exception ex) {
            throw new RestClientException("Error updating classification. - ", ex);
        }
    }

    @Override
    public List<String> getCategories() {
        String uri = aiUrl + getCategoriesUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri);

        HttpEntity<?> request = new HttpEntity<>(headers);
        List<String> categories = new ArrayList<>();
        try {
            ResponseEntity<List> entity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, request, List.class);
            if (entity.getStatusCode().is2xxSuccessful() && entity.getBody() != null && entity.getBody().size() > 0) {
                for (Object category: entity.getBody()) {
                    categories.add(category.toString());
                }
            }
        } catch (RestClientException ex) {
            throw new RestClientException("Error getting categories. - ", ex);
        }
        return categories;
    }

    @Override
    public Pair<AnalysisStatus, Map<String, String>> getAnalysisStatus(final String billRef, final String metadataAI) {
        String uri = aiUrl + getStatusUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        UriComponents builder = UriComponentsBuilder.fromHttpUrl(uri).queryParam("metadataAI", metadataAI).buildAndExpand(billRef);

        HttpEntity<?> request = new HttpEntity<>(headers);
        Pair<AnalysisStatus, Map<String, String>> response = new Pair<>(AnalysisStatus.NOT_YET_IMPORTED, new LinkedHashMap<String, String>());;
        try {
            ResponseEntity<Object> entity;
            entity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET,
                    request, Object.class);
            if (entity.getStatusCode().is2xxSuccessful() && entity.getBody() != null) {
                LinkedHashMap<String, Object> analysisStatusAndMetadata = (LinkedHashMap<String, Object>) entity.getBody();
                return new Pair<>(AnalysisStatus.valueOf((String) analysisStatusAndMetadata.get("analysisStatus")),
                        (LinkedHashMap<String, String>)analysisStatusAndMetadata.get("metadataAI"));
            }
        } catch (Exception ex) {
            throw new RestClientException("Error getting status. - ", ex);
        }
        return response;
    }

    @Override
    public AnalysisResults prefillAllDigitalDimensionsLFDS(final String billRef, final String aiMetadata) throws Exception {
        String uri = aiUrl + getAnalysisUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        UriComponents builder = UriComponentsBuilder.fromHttpUrl(uri).queryParam("metadataAI", aiMetadata).buildAndExpand(billRef);

        HttpEntity<?> request = new HttpEntity<>(headers);
        try {
            ResponseEntity<AnalysisResults> entity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, request, AnalysisResults.class);
            if (entity.getStatusCode().is2xxSuccessful() && entity.getBody() != null) {
                return entity.getBody();
            }
        } catch (RestClientException ex) {
            throw new RestClientException("Error getting analysis results. - ", ex);
        }
        return null;
    }

    @Override
    public AnalysisResults prefillDigitalDimensionsLFDS(final String billRef, final AICategories analysisType,
                                                                               final String aiMetadata) throws Exception {
        String uri = aiUrl + getAnalysisFromCategoryUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        UriComponents builder = UriComponentsBuilder.fromHttpUrl(uri)
                .queryParam("metadataAI", aiMetadata)
                .buildAndExpand(billRef, analysisType.getTechniqueName());

        HttpEntity<?> request = new HttpEntity<>(headers);
        try {
            ResponseEntity<AnalysisResults> entity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, request, AnalysisResults.class);
            if (entity.getStatusCode().is2xxSuccessful() && entity.getBody() != null) {
                return entity.getBody();
            }
        } catch (RestClientException ex) {
            throw new RestClientException("Error getting analysis results. - ", ex);
        }
        return null;
    }

    private void getToken() {
        Validate.notNull(aiUrl, AI_URL_MUST_NOT_BE_NULL);
        Validate.notNull(aiLogin, AI_LOGIN_MUST_NOT_BE_NULL);
        Validate.notNull(aiPwd, AI_PWD_MUST_NOT_BE_NULL);

        String uri = aiUrl + tokenUri;

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE);
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("grant_type", "password");
        map.add("username", aiLogin);
        map.add("password", aiPwd);
        map.add("scope", null);
        map.add("client_id", aiClientId);
        map.add("client_secret", aiClientSecret);

        HttpEntity<?> request = new HttpEntity<>(map, headers);
        try {
            ResponseEntity<TokenResponse> entity = restTemplate.exchange(uri, HttpMethod.POST, request, TokenResponse.class);
            TokenResponse result = entity.getBody();
            this.token = result.getAccess_token();
        } catch (Exception ex) {
            throw new RestClientException("Error getting token of ai API. - ", ex);
        }
    }

    private ClassificationResponse getClassification(final String billRef) {
        String uri = aiUrl + getClassificationUri;

        HttpHeaders headers = getDefaultHttpHeaders();

        uri = UriComponentsBuilder.fromHttpUrl(uri)
                .buildAndExpand(billRef).toUriString();

        HttpEntity<?> request = new HttpEntity<>(headers);
        try {
            ResponseEntity<ClassificationResponse> entity = restTemplate.exchange(uri, HttpMethod.GET, request,
                    ClassificationResponse.class);
            return entity.getBody();
        } catch (Exception ex) {
            throw new RestClientException("Error getting classification. - ", ex);
        }
    }

    private HttpHeaders getDefaultHttpHeaders() {
        HttpHeaders headers = new HttpHeaders();
        if (aiAuth) {
            this.getToken();
            String token  = encodeParam(this.token);
            headers.set("Authorization", "Bearer " + token);
        }
        headers.set("Accept", "application/json");
        return headers;
    }

    public static String encodeParam(String value) {
        return UriUtils.encodePath(value, StandardCharsets.UTF_8);
    }
}
