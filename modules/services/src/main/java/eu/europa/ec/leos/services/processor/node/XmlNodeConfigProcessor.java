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
package eu.europa.ec.leos.services.processor.node;

import eu.europa.ec.leos.domain.repository.LeosCategory;
import eu.europa.ec.leos.domain.repository.metadata.AnnexMetadata;
import eu.europa.ec.leos.domain.repository.metadata.BillMetadata;
import eu.europa.ec.leos.domain.repository.metadata.ExplanatoryMetadata;
import eu.europa.ec.leos.domain.repository.metadata.FinancialStatementMetadata;
import eu.europa.ec.leos.domain.repository.metadata.LeosMetadata;
import eu.europa.ec.leos.domain.repository.metadata.MemorandumMetadata;
import eu.europa.ec.leos.domain.repository.metadata.ProposalMetadata;
import eu.europa.ec.leos.domain.repository.metadata.ResolutionMetadata;
import org.apache.commons.lang3.Validate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public interface XmlNodeConfigProcessor {

    String DOC_LANGUAGE = "docLanguage";
    String DOC_TEMPLATE = "docTemplate";
    String DOC_SPECIFIC_TEMPLATE = "docSpecificTemplate";

    String DOC_REF_META = "docRef";
    String DOC_OBJECT_ID = "objectId";
    String DOC_PURPOSE_META = "docPurposeMeta";
    String DOC_STAGE_META = "docStageMeta";
    String DOC_TYPE_META = "docTypeMeta";
    String DOC_EEA_RELEVANCE_META = "eeaRelevanceMeta";

    String DOC_PURPOSE_COVER = "docPurposeCover";
    String DOC_STAGE_COVER = "docStageCover";
    String DOC_TYPE_COVER = "docTypeCover";
    String DOC_LANGUAGE_COVER = "docLanguageCover";
    String DOC_EEA_RELEVANCE_COVER = "eeaRelevanceCover";

    String DOC_PURPOSE_PREFACE = "docPurposePreface";
    String DOC_STAGE_PREFACE = "docStagePreface";
    String DOC_TYPE_PREFACE = "docTypePreface";
    String DOC_EEA_RELEVANCE_PREFACE = "eeaRelevancePreface";

    String FILE_CUID_PRESERVATION = "fileCUID";
    String DOC_CUID_PRESERVATION = "docCUID";

    String DOC_VERSION = "docVersion";
    String DOC_REF_COVER = "coverPage";

    String PROPOSAL_DOC_COLLECTION = "docCollectionName";

    String ANNEX_INDEX_META = "annexIndexMeta";
    String ANNEX_NUMBER_META = "annexNumberMeta";
    String ANNEX_TITLE_META = "annexTitleMeta";
    String ANNEX_CLONED_REF_META = "annexClonedRef";
    String ANNEX_NUMBER_COVER = "annexNumberCover";
    String ANNEX_NUMBER_PREFACE = "annexNumberPreface";
    String ANNEX_TITLE_PREFACE = "annexTitlePreface";

    String EXPLANATORY_TITLE_PREFACE = "explanatoryTitlePreface";
    String FIN_STMT_TITLE_PREFACE = "financialStatementTitlePreface";
    String DOC_TITLE_META = "docTitleMeta";

    List<String> docEEATagList = Arrays.asList(DOC_EEA_RELEVANCE_COVER, DOC_EEA_RELEVANCE_PREFACE, DOC_EEA_RELEVANCE_META);
    //KLUGE:Only for Committee documents. To be removed
    List<String> docCoverTags = Arrays.asList(DOC_TYPE_COVER, DOC_PURPOSE_COVER);

    Map<String, XmlNodeConfig> getConfig(LeosCategory proposal);
    Map<String, XmlNodeConfig> getOldPrefaceOfAnnexConfig();

    String getCollectionBodyComponent(String attributeName, List<String> refersToList);

    default Map<String, XmlNodeConfig> getProposalComponentsConfig(LeosCategory leosCategory, String attributeName) {
        Validate.notNull(leosCategory);
        Validate.notNull(attributeName);

        Map<String, XmlNodeConfig> componentRefConfig = new HashMap<>();
        String showAs;
        List<String> refersToList = new ArrayList<String>() {{ add("#" + leosCategory.name().toLowerCase()); add("#_" + leosCategory.name().toLowerCase()); }};

        //A better way to set showAs as it might be dependent of lang and docType.
        switch (leosCategory) {
            case BILL:
                showAs = "Regulation of the European Parliament and of the Council";
                refersToList.addAll(Arrays.asList("~DEC", "~REG", "~DIR"));
                break;
            case MEMORANDUM:
                showAs = "Explanatory Memorandum";
                refersToList.add("~EXPL_MEMORANDUM");
                break;
            case COUNCIL_EXPLANATORY:
                showAs = "Council Explanatory";
                break;
            case STAT_DIGIT_FINANC_LEGIS:
                showAs = "Legislative Financial Statement";
                refersToList.add("~STAT_DIGIT_FINANC_LEGIS");
                break;
            case RESOLUTION:
                showAs = "Resolution of the committee";
                refersToList.add("~RES");
                break;
            case OPINION:
                showAs = "Opinion of the committee";
                refersToList.add("~OPIN");
                break;
            default:
                showAs = "Other supporting documents";
                refersToList.add("~SUPPORTING_DOCUMENTS");
        }
        componentRefConfig.put(leosCategory.name() + "_" + attributeName,
                new XmlNodeConfig(getCollectionBodyComponent(attributeName, refersToList), true,
                        Arrays.asList(new XmlNodeConfig.Attribute("showAs", showAs, "documentRef"))));
        return componentRefConfig;
    }

    static Map<String, String> createValueMap(AnnexMetadata metadata) {
        Map<String, String> keyValueMap = new LinkedHashMap<>();

        keyValueMap.putAll(createValueMapWithoutPreface(metadata));
        keyValueMap.putAll(createPrefaceValueMap(metadata));

        return keyValueMap;
    }

    static Map<String, String> createValueMap(ExplanatoryMetadata metadata) {
        Map<String, String> keyValueMap = new HashMap<>();

        keyValueMap.put(DOC_STAGE_META, metadata.getStage());
        keyValueMap.put(DOC_TYPE_META, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_META, metadata.getPurpose());
        keyValueMap.put(DOC_LANGUAGE, metadata.getLanguage().toLowerCase());
        keyValueMap.put(DOC_TEMPLATE, metadata.getTemplate());
        keyValueMap.put(DOC_SPECIFIC_TEMPLATE, metadata.getDocTemplate());
        keyValueMap.put(DOC_REF_META, metadata.getRef());
        keyValueMap.put(DOC_EEA_RELEVANCE_META, String.valueOf(metadata.getEeaRelevance()));

        keyValueMap.put(EXPLANATORY_TITLE_PREFACE, metadata.getTitle());
        keyValueMap.put(DOC_TITLE_META, metadata.getTitle());

        keyValueMap.put(DOC_OBJECT_ID, metadata.getObjectId());

        keyValueMap.put(DOC_STAGE_COVER, metadata.getStage());
        keyValueMap.put(DOC_TYPE_COVER, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_COVER, metadata.getPurpose());
        keyValueMap.put(DOC_LANGUAGE_COVER, metadata.getLanguage().toUpperCase());
        keyValueMap.put(DOC_VERSION, metadata.getDocVersion());
        keyValueMap.put(EXPLANATORY_TITLE_PREFACE, metadata.getTitle());

        if (metadata.getPackageRef() != null) {
            keyValueMap.put(FILE_CUID_PRESERVATION, metadata.getRef().split("-")[1]);
            keyValueMap.put(DOC_CUID_PRESERVATION, metadata.getPackageRef().split("-")[1]);
        }

        return keyValueMap;
    }

    static Map<String, String> createValueMap(FinancialStatementMetadata metadata) {
        Map<String, String> keyValueMap = new HashMap<>();

        keyValueMap.put(DOC_STAGE_META, metadata.getStage());
        keyValueMap.put(DOC_TYPE_META, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_META, metadata.getPurpose());
        keyValueMap.put(DOC_LANGUAGE, metadata.getLanguage().toLowerCase());
        keyValueMap.put(DOC_TEMPLATE, metadata.getTemplate());
        keyValueMap.put(DOC_SPECIFIC_TEMPLATE, metadata.getDocTemplate());
        keyValueMap.put(DOC_REF_META, metadata.getRef());
        keyValueMap.put(DOC_EEA_RELEVANCE_META, String.valueOf(metadata.getEeaRelevance()));

        keyValueMap.put(FIN_STMT_TITLE_PREFACE, metadata.getTitle());
        keyValueMap.put(DOC_TITLE_META, metadata.getTitle());

        keyValueMap.put(DOC_OBJECT_ID, metadata.getObjectId());

        keyValueMap.put(DOC_STAGE_COVER, metadata.getStage());
        keyValueMap.put(DOC_TYPE_COVER, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_COVER, metadata.getPurpose());
        keyValueMap.put(DOC_LANGUAGE_COVER, metadata.getLanguage().toUpperCase());
        keyValueMap.put(DOC_VERSION, metadata.getDocVersion());

        if (metadata.getPackageRef() != null) {
            keyValueMap.put(FILE_CUID_PRESERVATION, metadata.getRef().split("-")[1]);
            keyValueMap.put(DOC_CUID_PRESERVATION, metadata.getPackageRef().split("-")[1]);
        }

        return keyValueMap;
    }

    static Map<String, String> createValueMap(ProposalMetadata metadata) {
        Map<String, String> keyValueMap = new HashMap<>();

        keyValueMap.put(DOC_STAGE_META, metadata.getStage());
        keyValueMap.put(DOC_TYPE_META, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_META, metadata.getPurpose());
        keyValueMap.put(DOC_EEA_RELEVANCE_META, String.valueOf(metadata.getEeaRelevance()));
        keyValueMap.put(DOC_LANGUAGE, metadata.getLanguage().toLowerCase());
        keyValueMap.put(DOC_TEMPLATE, metadata.getTemplate());
        keyValueMap.put(DOC_SPECIFIC_TEMPLATE, metadata.getDocTemplate());
        keyValueMap.put(DOC_REF_META, metadata.getRef());
        keyValueMap.put(DOC_OBJECT_ID, metadata.getObjectId());
        keyValueMap.put(DOC_STAGE_COVER, metadata.getStage());
        keyValueMap.put(DOC_TYPE_COVER, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_COVER, metadata.getPurpose());
        keyValueMap.put(DOC_LANGUAGE_COVER, metadata.getLanguage().toUpperCase());
        keyValueMap.put(DOC_VERSION, metadata.getDocVersion());
        keyValueMap.put(DOC_EEA_RELEVANCE_COVER, String.valueOf(metadata.getEeaRelevance()));

        keyValueMap.put(FILE_CUID_PRESERVATION, metadata.getRef().split("-")[1]);
        keyValueMap.put(DOC_CUID_PRESERVATION, metadata.getRef().split("-")[1]);

        return keyValueMap;
    }

    static Map<String, String> createValueMapWithoutCoverpageEEARelevance(ProposalMetadata metadata) {
        Map<String, String> keyValueMap = new HashMap<>();

        keyValueMap.put(DOC_STAGE_META, metadata.getStage());
        keyValueMap.put(DOC_TYPE_META, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_META, metadata.getPurpose());
        keyValueMap.put(DOC_EEA_RELEVANCE_META, String.valueOf(metadata.getEeaRelevance()));
        keyValueMap.put(DOC_LANGUAGE, metadata.getLanguage().toLowerCase());
        keyValueMap.put(DOC_TEMPLATE, metadata.getTemplate());
        keyValueMap.put(DOC_SPECIFIC_TEMPLATE, metadata.getDocTemplate());
        keyValueMap.put(DOC_REF_META, metadata.getRef());
        keyValueMap.put(DOC_OBJECT_ID, metadata.getObjectId());
        keyValueMap.put(DOC_STAGE_COVER, metadata.getStage());
        keyValueMap.put(DOC_TYPE_COVER, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_COVER, metadata.getPurpose());
        keyValueMap.put(DOC_LANGUAGE_COVER, metadata.getLanguage().toUpperCase());
        keyValueMap.put(DOC_VERSION, metadata.getDocVersion());

        keyValueMap.put(FILE_CUID_PRESERVATION, metadata.getRef().split("-")[1]);
        keyValueMap.put(DOC_CUID_PRESERVATION, metadata.getRef().split("-")[1]);

        return keyValueMap;
    }

    static Map<String, String> createCoverpageEEARelevanceValueMap(ProposalMetadata metadata) {
        Map<String, String> keyValueMap = new HashMap<>();

        keyValueMap.put(DOC_EEA_RELEVANCE_COVER, String.valueOf(metadata.getEeaRelevance()));

        return keyValueMap;
    }

    static Map<String, String> createValueMap(BillMetadata metadata) {
        Map<String, String> keyValueMap = new HashMap<>();

        keyValueMap.put(DOC_STAGE_PREFACE, metadata.getStage());
        keyValueMap.put(DOC_TYPE_PREFACE, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_PREFACE, metadata.getPurpose());
        keyValueMap.put(DOC_EEA_RELEVANCE_PREFACE, String.valueOf(metadata.getEeaRelevance()));
        keyValueMap.put(DOC_STAGE_META, metadata.getStage());
        keyValueMap.put(DOC_TYPE_META, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_META, metadata.getPurpose());
        keyValueMap.put(DOC_EEA_RELEVANCE_META, String.valueOf(metadata.getEeaRelevance()));
        keyValueMap.put(DOC_LANGUAGE, metadata.getLanguage().toLowerCase());
        keyValueMap.put(DOC_TEMPLATE, metadata.getTemplate());
        keyValueMap.put(DOC_SPECIFIC_TEMPLATE, metadata.getDocTemplate());
        keyValueMap.put(DOC_REF_META, metadata.getRef());
        keyValueMap.put(DOC_OBJECT_ID, metadata.getObjectId());
        keyValueMap.put(DOC_STAGE_COVER, metadata.getStage());
        keyValueMap.put(DOC_TYPE_COVER, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_COVER, metadata.getPurpose());
        keyValueMap.put(DOC_LANGUAGE_COVER, metadata.getLanguage().toUpperCase());

        keyValueMap.put(DOC_VERSION, metadata.getDocVersion());

        if (metadata.getPackageRef() != null) {
            keyValueMap.put(FILE_CUID_PRESERVATION, metadata.getRef().split("-")[1]);
            keyValueMap.put(DOC_CUID_PRESERVATION, metadata.getPackageRef().split("-")[1]);
        }

        return keyValueMap;
    }

    static Map<String, String> createValueMap(MemorandumMetadata metadata) {
        Map<String, String> keyValueMap = new HashMap<>();

        keyValueMap.put(DOC_STAGE_META, metadata.getStage());
        keyValueMap.put(DOC_TYPE_META, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_META, metadata.getPurpose());
        keyValueMap.put(DOC_EEA_RELEVANCE_META, String.valueOf(metadata.getEeaRelevance()));
        keyValueMap.put(DOC_LANGUAGE, metadata.getLanguage().toLowerCase());
        keyValueMap.put(DOC_TEMPLATE, metadata.getTemplate());
        keyValueMap.put(DOC_SPECIFIC_TEMPLATE, metadata.getDocTemplate());
        keyValueMap.put(DOC_REF_META, metadata.getRef());
        keyValueMap.put(DOC_OBJECT_ID, metadata.getObjectId());

        keyValueMap.put(DOC_STAGE_COVER, metadata.getStage());
        keyValueMap.put(DOC_TYPE_COVER, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_COVER, metadata.getPurpose());
        keyValueMap.put(DOC_LANGUAGE_COVER, metadata.getLanguage().toUpperCase());
        keyValueMap.put(DOC_VERSION, metadata.getDocVersion());

        if (metadata.getPackageRef() != null) {
            keyValueMap.put(FILE_CUID_PRESERVATION, metadata.getRef().split("-")[1]);
            keyValueMap.put(DOC_CUID_PRESERVATION, metadata.getPackageRef().split("-")[1]);
        }

        return keyValueMap;
    }

    static Map<String, String> createValueMap(LeosMetadata metadata) {
        Map<String, String> keyValueMap = new HashMap<>();

        keyValueMap.put(DOC_STAGE_PREFACE, metadata.getStage());
        keyValueMap.put(DOC_TYPE_PREFACE, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_PREFACE, metadata.getPurpose());
        keyValueMap.put(DOC_EEA_RELEVANCE_PREFACE, String.valueOf(metadata.getEeaRelevance()));
        keyValueMap.put(DOC_STAGE_META, metadata.getStage());
        keyValueMap.put(DOC_TYPE_META, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_META, metadata.getPurpose());
        keyValueMap.put(DOC_EEA_RELEVANCE_META, String.valueOf(metadata.getEeaRelevance()));
        keyValueMap.put(DOC_LANGUAGE, metadata.getLanguage().toLowerCase());
        keyValueMap.put(DOC_TEMPLATE, metadata.getTemplate());
        keyValueMap.put(DOC_SPECIFIC_TEMPLATE, metadata.getDocTemplate());
        keyValueMap.put(DOC_REF_META, metadata.getRef());
        keyValueMap.put(DOC_OBJECT_ID, metadata.getObjectId());
        keyValueMap.put(DOC_STAGE_COVER, metadata.getStage());
        keyValueMap.put(DOC_TYPE_COVER, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_COVER, metadata.getPurpose());
        keyValueMap.put(DOC_LANGUAGE_COVER, metadata.getLanguage().toUpperCase());

        keyValueMap.put(DOC_VERSION, metadata.getDocVersion());

        if (metadata.getPackageRef() != null) {
            keyValueMap.put(FILE_CUID_PRESERVATION, metadata.getRef().split("-")[1]);
            keyValueMap.put(DOC_CUID_PRESERVATION, metadata.getPackageRef().split("-")[1]);
        }

        return keyValueMap;
    }

    static Map<String, String> createPrefaceValueMap(AnnexMetadata metadata) {
        Map<String, String> keyValueMap = new LinkedHashMap<>();

        keyValueMap.put(ANNEX_NUMBER_PREFACE, metadata.getNumber());
        keyValueMap.put(ANNEX_TITLE_PREFACE, metadata.getTitle());

        return keyValueMap;
    }

    static Map<String, String> createValueMapWithoutPreface(AnnexMetadata metadata) {
        Map<String, String> keyValueMap = new LinkedHashMap<>();

        keyValueMap.put(DOC_STAGE_META, metadata.getStage());
        keyValueMap.put(DOC_TYPE_META, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_META, metadata.getPurpose());
        keyValueMap.put(DOC_LANGUAGE, metadata.getLanguage().toLowerCase());
        keyValueMap.put(DOC_TEMPLATE, metadata.getTemplate());
        keyValueMap.put(DOC_SPECIFIC_TEMPLATE, metadata.getDocTemplate());
        keyValueMap.put(DOC_REF_META, metadata.getRef());
        keyValueMap.put(DOC_OBJECT_ID, metadata.getObjectId());
        keyValueMap.put(DOC_EEA_RELEVANCE_META, String.valueOf(metadata.getEeaRelevance()));

        keyValueMap.put(ANNEX_INDEX_META, Integer.toString(metadata.getIndex()));
        keyValueMap.put(ANNEX_NUMBER_META, metadata.getNumber());
        keyValueMap.put(ANNEX_TITLE_META, metadata.getTitle());
        keyValueMap.put(ANNEX_CLONED_REF_META, metadata.getClonedRef());

        keyValueMap.put(DOC_STAGE_COVER, metadata.getStage());
        keyValueMap.put(DOC_TYPE_COVER, metadata.getType());
        keyValueMap.put(DOC_PURPOSE_COVER, metadata.getPurpose());
        keyValueMap.put(DOC_LANGUAGE_COVER, metadata.getLanguage().toUpperCase());
        keyValueMap.put(DOC_VERSION, metadata.getDocVersion());

        keyValueMap.put(ANNEX_NUMBER_COVER, metadata.getNumber());

        if (metadata.getPackageRef() != null) {
            keyValueMap.put(FILE_CUID_PRESERVATION, metadata.getRef().split("-")[1]);
            keyValueMap.put(DOC_CUID_PRESERVATION, metadata.getPackageRef().split("-")[1]);
        }

        return keyValueMap;
    }

    static List<String> getDocEEATagList() {
        return docEEATagList;
    }

    static List<String> getDocCoverTagsList() {
        return docCoverTags;
    }
}
