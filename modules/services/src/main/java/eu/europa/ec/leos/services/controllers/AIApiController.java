/*
 * Copyright 2024 European Union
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

package eu.europa.ec.leos.services.controllers;

import eu.europa.ec.leos.domain.ai.AnalysisStatus;
import eu.europa.ec.leos.services.ai.AIService;
import eu.europa.ec.leos.services.dto.request.UpdateClassificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

import static eu.europa.ec.leos.services.support.XmlHelper.encodeParam;

@RestController
@RequestMapping(value = "/secured/ai")
public class AIApiController {

    private static final Logger LOG = LoggerFactory.getLogger(AIApiController.class);

    private final AIService aiService;

    @Autowired
    public AIApiController(AIService aiService) {
        this.aiService = Objects.requireNonNull(aiService);
    }

    @RequestMapping(value = "/prepareAnalysis/{proposalRef}", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<Object> prepareAnalysis(@PathVariable String proposalRef) {
        try {
            proposalRef = encodeParam(proposalRef);
            aiService.prepareAnalysis(proposalRef);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Error occurred while preparing analysis - " + e.getMessage());
            return new ResponseEntity<>("Error occurred while preparing proposal analysis: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value = "/getClassifications/{proposalRef}", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<Object> getClassifications(@PathVariable String proposalRef) {
        try {
            proposalRef = encodeParam(proposalRef);
            return new ResponseEntity<>(aiService.getClassifications(proposalRef), HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Error occurred while getting classifications - " + e.getMessage());
            return new ResponseEntity<>("Error occurred while getting classifications: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value = "/startClassification/{proposalRef}", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<Object> startClassification(@PathVariable String proposalRef) {
        try {
            proposalRef = encodeParam(proposalRef);
            aiService.startClassification(proposalRef);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Error occurred while starting classification - " + e.getMessage());
            return new ResponseEntity<>("Error occurred while starting classification: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value = "/update/{proposalRef}/provision/{elementId}/{provisionId}", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<Object> updateProvision(@PathVariable String proposalRef, @PathVariable("elementId") String elementId,
                                                  @PathVariable("provisionId") String provisionId, @RequestBody String content) {
        try {
            proposalRef = encodeParam(proposalRef);
            aiService.updateProvision(proposalRef, elementId, content, provisionId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Error occurred while updating provision - " + e.getMessage());
            return new ResponseEntity<>("Error occurred while updating provision: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @RequestMapping(value = "/update/{proposalRef}/classification", method = RequestMethod.PUT)
    @ResponseBody
    public ResponseEntity<Object> updateClassification(@PathVariable String proposalRef, @RequestBody UpdateClassificationRequest request) {
        try {
            proposalRef = encodeParam(proposalRef);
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

    @RequestMapping(value = "/status/{proposalRef}", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<AnalysisStatus> getAnalysisStatus(
            @PathVariable("proposalRef") String proposalRef) {
        try {
            proposalRef = encodeParam(proposalRef);
            AnalysisStatus results = aiService.getAnalysisStatus(proposalRef);
            return new ResponseEntity<>(results, HttpStatus.OK);
        } catch (Exception e) {
            LOG.error("Unexpected error occurred while trying to get analysis status", e);
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
