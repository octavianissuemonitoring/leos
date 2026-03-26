package eu.europa.ec.leos.ai.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import eu.europa.ec.leos.ai.model.AICategories;
import eu.europa.ec.leos.ai.model.AnalysisProvision;
import eu.europa.ec.leos.ai.model.AnalysisResults;
import eu.europa.ec.leos.ai.model.AnalysisStatus;
import eu.europa.ec.leos.ai.model.ClassificationResponse;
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
import org.springframework.web.client.HttpServerErrorException;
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
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AIServiceImpl implements AIService {
    private static final String AI_URL_MUST_NOT_BE_NULL = "AI url must not be null!";
    private static final String AI_LOGIN_MUST_NOT_BE_NULL = "AI login must not be null!";
    private static final String AI_PWD_MUST_NOT_BE_NULL = "AI pwd must not be null!";

    private static final String pipeline = "ml";

    private static final Logger LOG = LoggerFactory.getLogger(AIServiceImpl.class);

    private static final String tokenUri = "/api/auth/login";
    private static final String importUri = "/api/v1/resources/import";
    private static final String updateProvisionUri = "/api/v1/provisions";
    private static final String getResourceUri = "/api/v1/resources";
    private static final String getProvisionsUri = "/api/v1/provisions";
    private static final String startClassificationUri = "/api/v1/classifications";
    private static final String updateClassificationUri = "/api/v1/classifications";
    private static final String getClassificationUri = "/api/v1/classifications";
    private static final String startAnalysisUri = "/api/v1/analyses";
    private static final String getAnalysisUri = "/api/v1/analyses";
    private static final String getCategoriesUri = "/api/v1/categories";
    private static final String checkTasksUri = "/api/v1/system/tasks";

    private String token;

    @Value("${leos.ai.url}")
    private String aiUrl;

    @Value("${leos.ai.username}")
    private String aiLogin;

    @Value("${leos.ai.password}")
    private String aiPwd;

    @Value("${leos.ai.client.id}")
    private String aiClientId;

    @Value("${leos.ai.client.secret}")
    private String aiClientSecret;

    @Value("${leos.ai.auth}")
    private boolean aiAuth;

    @Autowired
    private RestOperations restTemplate;
    @Autowired
    private ToAknService aknService;

    @Data
    public static class UpdateClassificationRequest {
        private String article_heading;
        private String text;
        private String explanation;
        private List<String> categories;
        private boolean validated;
        private String updated_at;
    }

    private static class UpdateProvisionRequest {
        public String celex;
        public String article_heading;
        public String eId;
        public String text;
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

    @Override
    public void prepareAnalysis(String billContent, final String billRef) {
        billContent = aknService.toAkn(billContent);
        String celex = billRef;
        LOG.info("Prepare Analysis: " + celex);
        deleteResource(celex);
        importBill(billContent.getBytes(StandardCharsets.UTF_8), celex);
        GetResourceResponse getResourceResponse = getResource(celex);
        ImportResponse importResponse = getProvisions(getResourceResponse);
        StartClassificationResponse startClassificationResponse = startClassification(importResponse);
    }


    @Override
    public void startClassification(final String billRef, String billContent) {
        billContent = aknService.toAkn(billContent);
        String celex = billRef;
        deleteResource(celex);
        importBill(billContent.getBytes(StandardCharsets.UTF_8), celex);
        GetResourceResponse getResourceResponse = getResource(celex);
        ImportResponse importResponse = getProvisions(getResourceResponse);
        startClassification(importResponse);
    }

    @Override
    public ClassificationResponse getClassifications(final String billRef) {
        return getClassification(billRef);
    }


    @Override
    public void updateProvision(final String billRef, final String provisionId, final String elementId, final String elementContent) {
        String uri = aiUrl + updateProvisionUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

        UriComponents uriComponents = UriComponentsBuilder.fromHttpUrl(uri)
                .path("/{provision_id}")
                .buildAndExpand(provisionId);


        UpdateProvisionRequest updateProvisionRequest = new UpdateProvisionRequest();
        updateProvisionRequest.celex = billRef;
        updateProvisionRequest.article_heading = "";
        updateProvisionRequest.eId = elementId;
        updateProvisionRequest.text = elementContent;

        HttpEntity<?> request = new HttpEntity<>(updateProvisionRequest, headers);
        try {
            ResponseEntity<String> entity = restTemplate.exchange(uriComponents.toUriString(), HttpMethod.PUT, request,
                    String.class);
            return;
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

        UriComponents uriComponents = UriComponentsBuilder.fromHttpUrl(uri)
                .path("/{classification_id}")
                .buildAndExpand(classificationId);

        UpdateClassificationRequest updateClassificationRequest = new UpdateClassificationRequest();
        updateClassificationRequest.setArticle_heading("");
        updateClassificationRequest.setText(elementContent);
        updateClassificationRequest.setExplanation(explanation);
        updateClassificationRequest.setCategories(categories);
        updateClassificationRequest.setValidated(validated);
        updateClassificationRequest.setUpdated_at(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));

        HttpEntity<?> request = new HttpEntity<>(updateClassificationRequest, headers);
        try {
            ResponseEntity<String> entity = restTemplate.exchange(uriComponents.toUriString(), HttpMethod.PUT, request,
                    String.class);
            return;
        } catch (Exception ex) {
            throw new RestClientException("Error updating classification. - ", ex);
        }
    }

    private Instant convertToInstant(final String date) {
        LocalDateTime localDateTime = LocalDateTime.parse(date, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        OffsetDateTime odt = OffsetDateTime.now(ZoneId.of("UTC"));
        return localDateTime.toInstant(odt.getOffset());
    }

    private AnalysisResults convertToAnalysisResults(AnalysisResults results, final AnalysisResponse analysisResponse, final AICategories analysisType) {
        if (analysisResponse == null) {
            return null;
        }
        assert analysisResponse != null;
        for (LinkedHashMap result : analysisResponse.getResults()) {
            AICategories section = AICategories.getCategory(result.get("analysis_type").toString());
            if (section != null && section.equals(analysisType)) {
                results.addAnalysisResult(section, result);
            }
        }
        return results;
    }

    private Set<String> fetchCategoriesFromClassifications(final ClassificationResponse classificationResponse) {
        Set<String> categories = new HashSet<>();
        if (classificationResponse != null && classificationResponse.getResults() != null && !classificationResponse.getResults().isEmpty()) {
            for (AnalysisProvision classification : classificationResponse.getResults()) {
                if (classification.getCategory() != null && !classification.getCategory().isEmpty()) {
                    for (String category : classification.getCategory()) {
                        categories.add(category);
                    }
                }
            }
        }
        return categories;
    }

    private LinkedHashMap<String, String> getValuesAIs(final String valuesAIs) {
        LinkedHashMap<String, String> taskIds = new LinkedHashMap<>();
        if (StringUtils.isEmpty(valuesAIs)) {
            return taskIds;
        } else {
            try {
                taskIds = (new ObjectMapper()).readValue(valuesAIs, LinkedHashMap.class);
            } catch(JsonProcessingException ex) {
                LOG.debug("Error parsing metadata AI", ex);
                return new LinkedHashMap<>();
            }
        }
        return taskIds;
    }

    @Override
    public AnalysisResults prefillAllDigitalDimensionsLFDS(final String billRef, final String aiMetadata) throws Exception {
        String celex = billRef;
        LOG.info("Pre fill Digital Dimensions LFDS: " + celex);
        LinkedHashMap<String, String> taskIds = getValuesAIs(aiMetadata);
        if (taskIds.isEmpty()) {
            throw new Exception("Not Ready to get analysis result");
        }
        AnalysisResults analysisResults = new AnalysisResults();
        try {
            for (String analysisType : taskIds.keySet()) {
                Pair<Boolean, Integer> result = checkTask(taskIds.get(analysisType));
                if (result != null && result.left() && result.right() > 0) {
                    AnalysisResponse results = getAnalysis(celex, analysisType);
                    analysisResults = convertToAnalysisResults(analysisResults, results, AICategories.getCategory(analysisType));
                }
            }
        } catch (Exception e) {
            LOG.debug("Error getting AI result: ", e);
        }
        return analysisResults;
    }

    @Override
    public AnalysisResults prefillDigitalDimensionsLFDS(final String billRef, final AICategories analysisType,
                                                        final String aiMetadata) throws Exception {
        String celex = billRef;
        LOG.info("Pre fill Digital Dimensions LFDS: " + celex);
        LinkedHashMap<String, String> taskIds = getValuesAIs(aiMetadata);
        if (taskIds.isEmpty()) {
            throw new Exception("Not Ready to get analysis result");
        }
        AnalysisResults analysisResults = new AnalysisResults();
        try {
            Pair<Boolean, Integer> result = checkTask(taskIds.get(analysisType.getTechniqueName()));
            if (result != null && result.left() && result.right() > 0) {
                AnalysisResponse results = getAnalysis(celex, analysisType.getTechniqueName());
                analysisResults = convertToAnalysisResults(analysisResults, results, analysisType);
            }
        } catch (Exception e) {
            LOG.debug("Error getting AI result: ", e);
        }
        return analysisResults;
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
                    if (category instanceof LinkedHashMap && ((LinkedHashMap<?, ?>) category).containsKey("name")) {
                        categories.add(((LinkedHashMap<?, ?>) category).get("name").toString());
                    }
                }
            }
        } catch (RestClientException ex) {
            throw new RestClientException("Error getting categories. - ", ex);
        }
        return categories;
    }

    @Override
    public Pair<AnalysisStatus, LinkedHashMap<String, String>> getAnalysisStatus(final String billRef, final String metadataAI) {
        String celex = billRef;
        ClassificationResponse getClassificationResponse;
        try {
            getResource(celex);
        } catch (Exception e) {
            return new Pair(AnalysisStatus.NOT_YET_IMPORTED, "");
        }
        try {
            getClassificationResponse = getClassification(celex);
        } catch (Exception e) {
            return new Pair(AnalysisStatus.CLASSIFICATION_STARTED, "");
        }
        LinkedHashMap<String, String> taskIds = getValuesAIs(metadataAI);
        Set<String> classifiedCategories = fetchCategoriesFromClassifications(getClassificationResponse);
        if (taskIds.isEmpty() || taskIds.size() != classifiedCategories.size()) {
            if (getClassificationResponse != null && getClassificationResponse.getResults() != null && !getClassificationResponse.getResults().isEmpty()) {
                taskIds = startAnalysis(getClassificationResponse, celex);
                return new Pair(AnalysisStatus.ANALYSIS_STARTED, taskIds);
            } else {
                return new Pair(AnalysisStatus.CLASSIFICATION_STARTED, "");
            }
        }
        try {
            for (String analysisType : taskIds.keySet()) {
                Pair<Boolean, Integer> result = checkTask(taskIds.get(analysisType));
                if (result != null && result.left() && result.right() > 0) {
                    return new Pair(AnalysisStatus.RESULTS_AVAILABLE, taskIds);
                }
            }
        } catch (Exception e) {
            return new Pair(AnalysisStatus.ANALYSIS_STARTED, taskIds);
        }
        return new Pair(AnalysisStatus.ANALYSIS_STARTED, taskIds);
    }

    private Pair<Boolean, Integer> checkTask(String taskId) {
        Validate.notNull(checkTasksUri, AI_URL_MUST_NOT_BE_NULL);
        String uri = aiUrl + checkTasksUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        UriComponents uriComponents = UriComponentsBuilder.fromHttpUrl(uri)
                .path("/{task_id}")
                .buildAndExpand(taskId);

        HttpEntity<?> request = new HttpEntity<>(headers);
        try {
            ResponseEntity<TasksResponse> taskResponse = restTemplate.exchange(uriComponents.toUriString(), HttpMethod.GET, request, TasksResponse.class);
            if (taskResponse.getStatusCode() == HttpStatus.OK && taskResponse.getBody() != null) {
                return new Pair(taskResponse.getBody().progress == 100,
                        taskResponse.getBody().progress == 100 ?
                                taskResponse.getBody().getResult().getDocument_count() : 0);
            } else {
                return new Pair(false, 0);
            }
        } catch (Exception ex) {
            return new Pair(false, 0);
        }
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

    private void deleteResource(final String celex) {
        String uri = aiUrl + getResourceUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        UriComponents uriComponents = UriComponentsBuilder.fromHttpUrl(uri)
                .path("/{celex}")
                .buildAndExpand(celex);

        HttpEntity<?> request = new HttpEntity<>(headers);
        try {
            restTemplate.exchange(uriComponents.toUriString(), HttpMethod.DELETE, request, Object.class);
        } catch (Exception ex) {
            return;
        }
    }

    private ImportResponse importBill(final byte[] fileContent, final String celex) {
        String uri = aiUrl + importUri;

        File billFileTemp = null;
        try {
            HttpHeaders headers = getDefaultHttpHeaders();
            headers.set(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE);
            billFileTemp = File.createTempFile("tmp_", ".xml");
            FileUtils.writeByteArrayToFile(billFileTemp, fileContent);

            MultiValueMap<String, Object> map = new LinkedMultiValueMap<>();
            map.add("file", new FileSystemResource(billFileTemp));
            map.add("celex", celex);

            HttpEntity<?> request = new HttpEntity<>(map, headers);
            ResponseEntity<ImportResponse> entity = restTemplate.exchange(uri, HttpMethod.POST, request, ImportResponse.class);
            return entity.getBody();
        } catch (HttpServerErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT) {
                return null;
            } else {
                throw new RestClientException("Error importing Bill. - ", ex);
            }
        } catch (Exception ex) {
            throw new RestClientException("Error importing Bill. - ", ex);
        } finally {
            if (billFileTemp != null && billFileTemp.exists()) {
                boolean fileDeleted = billFileTemp.delete();
                if (!fileDeleted) {
                    LOG.warn("File not deleted");
                }
            }
        }
    }

    private GetResourceResponse getResource(final String celex) {
        String uri = aiUrl + getResourceUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri)
                .queryParam("celex", celex);

        HttpEntity<?> request = new HttpEntity<>(headers);
        try {
            ResponseEntity<GetResourceResponse> entity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, request, GetResourceResponse.class);
            return entity.getBody();
        } catch (RestClientException ex) {
            throw new RestClientException("Error getting resource. - ", ex);
        }
    }

    private ImportResponse getProvisions(final GetResourceResponse resourceResponse) {
        if (resourceResponse == null || resourceResponse.getResults().isEmpty()) {
            return null;
        }
        String uri = aiUrl + getProvisionsUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri)
                .queryParam("celex", resourceResponse.getResults().get(0).getCelex());

        HttpEntity<?> request = new HttpEntity<>(headers);
        try {
            ResponseEntity<ImportResponse> entity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, request, ImportResponse.class);
            return entity.getBody();
        } catch (RestClientException ex) {
            throw new RestClientException("Error getting provisions. - ", ex);
        }
    }

    private StartClassificationResponse startClassification(final ImportResponse importResponse) {
        if (importResponse == null) {
            return null;
        }
        String uri = aiUrl + startClassificationUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri)
                .queryParam("celex", importResponse.getCelex())
                .queryParam("pipeline", this.pipeline);

        ImportRequest importRequest = new ImportRequest();
        importRequest.setCelex(importResponse.getCelex());
        importRequest.setProvisions(importResponse.getResults());
        HttpEntity<?> request = new HttpEntity<>(importRequest, headers);
        try {
            ResponseEntity<StartClassificationResponse> entity = restTemplate.exchange(builder.toUriString(), HttpMethod.POST, request,
                    StartClassificationResponse.class);
            return entity.getBody();
        } catch (Exception ex) {
            throw new RestClientException("Error starting classification. - ", ex);
        }
    }

    private ClassificationResponse getClassification(final String celex) {
        String uri = aiUrl + getClassificationUri;

        HttpHeaders headers = getDefaultHttpHeaders();

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri)
                .queryParam("celex", celex);

        HttpEntity<?> request = new HttpEntity<>(headers);
        try {
            ResponseEntity<ClassificationResponse> entity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, request,
                    ClassificationResponse.class);
            return entity.getBody();
        } catch (Exception ex) {
            throw new RestClientException("Error getting classification. - ", ex);
        }
    }

    private String startAnalysisWithAnalisysType(final ClassificationResponse classificationResponse, String analysisType, String celex) {
        String uri = aiUrl + startAnalysisUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri)
                .queryParam("celex", celex)
                .queryParam("analysis_type", analysisType);

        StartAnalysisRequest startAnalysisRequest = new StartAnalysisRequest();
        startAnalysisRequest.setProvisions(classificationResponse.getResults());
        HttpEntity<?> request = new HttpEntity<>(startAnalysisRequest, headers);
        try {
            ResponseEntity<StartAnalysisResponse> startAnalysisResponse = restTemplate.exchange(builder.toUriString(), HttpMethod.POST, request,
                    StartAnalysisResponse.class);
            return startAnalysisResponse.getBody().task_id;
        } catch (Exception ex) {
            throw new RestClientException("Error starting classification. - ", ex);
        }
    }

    private LinkedHashMap<String, String> startAnalysis(final ClassificationResponse classificationResponse, String celex) {
        LinkedHashMap<String, String> tasksIds = new LinkedHashMap<>();

        String uri = aiUrl + startAnalysisUri;

        HttpHeaders headers = getDefaultHttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);


        for (AICategories analysisType : AICategories.values()) {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri)
                    .queryParam("celex", celex)
                    .queryParam("analysis_type", analysisType.getTechniqueName());

            StartAnalysisRequest startAnalysisRequest = new StartAnalysisRequest();
            startAnalysisRequest.setProvisions(classificationResponse.getResults().stream().filter((p) -> p.getCategory() != null && p.getCategory().contains(analysisType.getCategoryName())).collect(Collectors.toList()));
            if (startAnalysisRequest.getProvisions() != null && !startAnalysisRequest.getProvisions().isEmpty()) {
                HttpEntity<?> request = new HttpEntity<>(startAnalysisRequest, headers);
                try {
                    ResponseEntity<StartAnalysisResponse> startAnalysisResponse = restTemplate.exchange(builder.toUriString(), HttpMethod.POST, request,
                            StartAnalysisResponse.class);
                    tasksIds.put(analysisType.getTechniqueName(), startAnalysisResponse.getBody().task_id);
                } catch (Exception ex) {
                    throw new RestClientException("Error starting classification. - ", ex);
                }
            }
        }
        return tasksIds;
    }

    private AnalysisResponse getAnalysis(final String celex, final String analysisType) {
        String uri = aiUrl + getAnalysisUri;

        HttpHeaders headers = getDefaultHttpHeaders();

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(uri)
                .queryParam("celex", celex);
        if (analysisType != null) {
            builder.queryParam("analysis_type", analysisType);
        }

        HttpEntity<?> request = new HttpEntity<>(headers);
        try {
            ResponseEntity<AnalysisResponse> entity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, request,
                    AnalysisResponse.class);
            return entity.getBody();
        } catch (RestClientException ex) {
            throw new RestClientException("Error getting analysis results. - ", ex);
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
