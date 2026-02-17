/*
 * Copyright 2018 European Commission
 *
 * Licensed under the EUPL, Version 1.2 or – as soon they will be approved by the European Commission - subsequent versions of the EUPL (the "Licence");
 * You may not use this work except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 *
 *     https://joinup.ec.europa.eu/software/page/eupl
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the Licence is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the Licence for the specific language governing permissions and limitations under the Licence.
 */

package eu.europa.ec.leos.ai.controllers;

import eu.europa.ec.leos.ai.controllers.dto.PrepareAnalysisRequest;
import eu.europa.ec.leos.ai.controllers.dto.UpdateClassificationRequest;
import eu.europa.ec.leos.ai.model.AnalysisStatus;
import eu.europa.ec.leos.ai.services.AIService;
import eu.europa.ec.leos.ai.services.AIServiceImpl;
import io.atlassian.fugue.Pair;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.w3c.dom.Document;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Objects;

import static eu.europa.ec.leos.ai.services.AIServiceImpl.encodeParam;

@Controller
@RequestMapping("/")
public class AppController {
    @Value("${leos-ai.client.basePath}")
    private String defaultBasePath;

    private static final Logger LOG = LoggerFactory.getLogger(AppController.class);

    private final AIService aiService;

    @Autowired
    public AppController(AIService aiService) {
        this.aiService = Objects.requireNonNull(aiService);
    }

    @RequestMapping(value = "/prepareAnalysis/{billRef}", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<Object> prepareAnalysis(@PathVariable String billRef, @RequestBody PrepareAnalysisRequest prepareAnalysisRequest) {
        try {
            billRef = encodeParam(billRef);
            aiService.prepareAnalysis(prepareAnalysisRequest.getBillContent(), billRef, prepareAnalysisRequest.getBillDocument());
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Error occurred while preparing analysis - " + e.getMessage());
            return new ResponseEntity<>("Error occurred while preparing proposal analysis: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value = "/getClassifications/{billRef}", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<Object> getClassifications(@PathVariable String billRef) {
        try {
            billRef = encodeParam(billRef);
            return new ResponseEntity<>(aiService.getClassifications(billRef), HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Error occurred while getting classifications - " + e.getMessage());
            return new ResponseEntity<>("Error occurred while getting classifications: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value = "/startClassification/{billRef}", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<Object> startClassification(@PathVariable String billRef, @RequestBody Document billDocument) {
        try {
            billRef = encodeParam(billRef);
            aiService.startClassification(billRef, billDocument);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Error occurred while starting classification - " + e.getMessage());
            return new ResponseEntity<>("Error occurred while starting classification: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value = "/update/{billRef}/provision/{elementId}/{provisionId}", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<Object> updateProvision(@PathVariable String billRef, @PathVariable("elementId") String elementId,
                                                  @PathVariable("provisionId") String provisionId, @RequestBody String content) {
        try {
            billRef = encodeParam(billRef);
            aiService.updateProvision(billRef, elementId, content, provisionId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Error occurred while updating provision - " + e.getMessage());
            return new ResponseEntity<>("Error occurred while updating provision: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value = "/update/classification", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<Object> updateClassification(@RequestBody UpdateClassificationRequest request) {
        try {
            aiService.updateClassification(request.getClassificationId(), request.getCategories(), request.getExplanation(), request.getContent(), request.isValidated());
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Error occurred while starting classification - " + e.getMessage());
            return new ResponseEntity<>("Error occurred while starting classification: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @RequestMapping(value = "/categories", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<Object> getCategories() {
        try {
            return new ResponseEntity<>(aiService.getCategories(), HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Error occurred while getting categories - " + e.getMessage());
            return new ResponseEntity<>("Error occurred while getting categories: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value = "/status/{billRef}", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<Pair<AnalysisStatus, LinkedHashMap<String, String>>> getAnalysisStatus(
            @PathVariable("billRef") String billRef, @RequestParam String metadataAI) {
        try {
            billRef = encodeParam(billRef);
            Pair<AnalysisStatus, LinkedHashMap<String, String>> results = aiService.getAnalysisStatus(billRef, metadataAI);
            return new ResponseEntity<>(results, HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Unexpected error occurred while trying to get analysis status", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value = "/test", method = RequestMethod.GET)
    public String test() {
        return "Test RESTful service"; }

    @GetMapping(value = "app.html")
    public ModelAndView getAppHtml(final HttpServletRequest request, final HttpServletResponse response) {
        String basePath = request.getParameter("basePath");
        if (!StringUtils.hasLength(basePath)) {
            basePath = defaultBasePath;
        }
        if (!basePath.startsWith("/")) {
            basePath = "/" + basePath;
        }
        if (!basePath.endsWith("/")) {
            basePath =  basePath + "/";
        }

        final ModelAndView modelAndView = new ModelAndView("app");
        final ModelMap model = new ModelMap();
        model.addAttribute("basePath", basePath);
        model.addAttribute("version", String.valueOf(Instant.now().toEpochMilli()));
        modelAndView.addAllObjects(model);
        return modelAndView;
    }
}