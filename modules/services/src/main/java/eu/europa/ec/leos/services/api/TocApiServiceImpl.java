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

package eu.europa.ec.leos.services.api;

import eu.europa.ec.leos.domain.repository.DocumentRuleType;
import eu.europa.ec.leos.domain.repository.LeosCategory;
import eu.europa.ec.leos.domain.repository.document.Annex;
import eu.europa.ec.leos.domain.repository.document.Bill;
import eu.europa.ec.leos.domain.repository.document.Explanatory;
import eu.europa.ec.leos.i18n.MessageHelper;
import eu.europa.ec.leos.model.action.SoftActionType;
import eu.europa.ec.leos.model.action.TrackChangeActionType;
import eu.europa.ec.leos.services.document.AnnexService;
import eu.europa.ec.leos.services.document.BillService;
import eu.europa.ec.leos.services.document.ExplanatoryService;
import eu.europa.ec.leos.services.document.ProposalService;
import eu.europa.ec.leos.services.dto.request.NodeDropValidationRequest;
import eu.europa.ec.leos.services.dto.request.TocValidationRequest;
import eu.europa.ec.leos.services.dto.response.NodeValidationResponse;
import eu.europa.ec.leos.services.processor.content.TableOfContentHelper;
import eu.europa.ec.leos.services.processor.content.XmlContentProcessor;
import eu.europa.ec.leos.services.structure.StructureContext;
import eu.europa.ec.leos.services.structure.lang.DocumentLanguageContext;
import eu.europa.ec.leos.services.support.XPathCatalog;
import eu.europa.ec.leos.services.utils.StructureConfigUtils;
import eu.europa.ec.leos.vo.structure.AknTag;
import eu.europa.ec.leos.vo.structure.DocumentRules;
import eu.europa.ec.leos.vo.structure.HigherDivisionType;
import eu.europa.ec.leos.vo.structure.NumberingConfig;
import eu.europa.ec.leos.vo.structure.TocItem;
import eu.europa.ec.leos.vo.toc.CheckDocumentRulesVO;
import eu.europa.ec.leos.vo.toc.TableOfContentItemVO;
import eu.europa.ec.leos.vo.toc.TocDropResult;
import eu.europa.ec.leos.vo.toc.TocItemPosition;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import javax.inject.Provider;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static eu.europa.ec.leos.services.processor.content.TableOfContentHelper.searchInOrderRules;
import static eu.europa.ec.leos.services.processor.content.TableOfContentHelper.searchInRules;
import static eu.europa.ec.leos.services.processor.content.TableOfContentProcessor.getTagValueFromTocItemVo;
import static eu.europa.ec.leos.services.processor.content.XmlContentProcessorHelper.buildTableOfContentsItemVO;
import static eu.europa.ec.leos.services.support.XercesUtils.createXercesDocument;
import static eu.europa.ec.leos.services.support.XercesUtils.getElementById;
import static eu.europa.ec.leos.services.support.XmlHelper.BLOCK;
import static eu.europa.ec.leos.services.support.XmlHelper.BODY;
import static eu.europa.ec.leos.services.support.XmlHelper.CROSSHEADING;
import static eu.europa.ec.leos.services.support.XmlHelper.DIVISION;
import static eu.europa.ec.leos.services.support.XmlHelper.INDENT;
import static eu.europa.ec.leos.services.support.XmlHelper.LIST;
import static eu.europa.ec.leos.services.support.XmlHelper.MAIN_BODY;
import static eu.europa.ec.leos.services.support.XmlHelper.POINT;
import static eu.europa.ec.leos.services.support.XmlHelper.PREAMBLE;
import static eu.europa.ec.leos.services.support.XmlHelper.RECITALS;
import static eu.europa.ec.leos.services.support.XmlHelper.SOFT_MOVE_PLACEHOLDER_ID_PREFIX;
import static eu.europa.ec.leos.services.support.XmlHelper.SUBPARAGRAPH;

public abstract class TocApiServiceImpl implements TocApiService {

    private static final Logger LOG = LoggerFactory.getLogger(TocApiServiceImpl.class);
    private static final String DOCUMENT_CONTENT_IS_REQUIRED = "Document content is required!";

    protected Provider<StructureContext> structureContextProvider;
    private ProposalService proposalService;
    private BillService billService;
    private AnnexService annexService;
    private MessageHelper messageHelper;
    private ExplanatoryService explanatoryService;
    private DocumentLanguageContext documentLanguageContext;
    private final XPathCatalog xPathCatalog;
    private final XmlContentProcessor xmlContentProcessor;

    @Autowired
    protected TocApiServiceImpl(Provider<StructureContext> structureContextProvider, ProposalService proposalService,
                                BillService billService, AnnexService annexService, MessageHelper messageHelper,
                                ExplanatoryService explanatoryService, DocumentLanguageContext documentLanguageContext,
                                XPathCatalog xPathCatalog, XmlContentProcessor xmlContentProcessor) {
        this.structureContextProvider = structureContextProvider;
        this.proposalService = proposalService;
        this.billService = billService;
        this.annexService = annexService;
        this.messageHelper = messageHelper;
        this.explanatoryService = explanatoryService;
        this.documentLanguageContext = documentLanguageContext;
        this.xPathCatalog = xPathCatalog;
        this.xmlContentProcessor = xmlContentProcessor;
    }

    @Override
    public NodeValidationResponse nodeValidationDrop(NodeDropValidationRequest request) {
        Result output = getDocContentAndSetContext(request.getDocumentRef(), LeosCategory.caseInsensitiveValueOf(request.getDocumentType()));
        TocDropResult result = new TocDropResult(true, false, new ArrayList<>());
        if (output != null) {
            documentLanguageContext.setDocumentLanguage(output.language);
            try {
                result = validateDrop(request, output.xmlContent);
            } catch (Exception e) {
                LOG.error("Failed to validate drop in toc", e);
                throw new RuntimeException(e);
            }
            if (result != null) {
                final String srcItemType = TableOfContentHelper.getDisplayableTocItem(StructureConfigUtils.getTocItemByName(this.structureContextProvider,
                        result.getSourceItem().getTagName()), output.language, messageHelper);
                if (result.getMessageKey().equals("toc.level.only.higher.division.allowed.between")) {
                    result.setSourceItem(null);
                    result.setTargetItem(null);
                } else if (result.getTargetItem() != null) {
                    final String targetItemType = TableOfContentHelper.getDisplayableTocItem(StructureConfigUtils.getTocItemByName(this.structureContextProvider,
                            result.getTargetItem().getTagName()), output.language, messageHelper);
                    result.setMessageKey(messageHelper.getMessage(result.getMessageKey(), srcItemType, targetItemType));
                } else {
                    result.setMessageKey(messageHelper.getMessage("toc.edit.window.drop.error.root.message", srcItemType));
                }
            }
        }
        return new NodeValidationResponse(result);
    }

    private Result getDocContentAndSetContext(String documentRef, LeosCategory category) {
        byte[] xmlContent;
        String language;
        switch (category) {
            case BILL:
                Bill bill = billService.findBillByRef(documentRef);
                xmlContent = bill.getContent().getOrError(() -> DOCUMENT_CONTENT_IS_REQUIRED).getSource().getBytes();
                this.setStructureContext(bill.getMetadata().getOrError(() -> "BIll metadata is required!").getDocTemplate());
                language = bill.getMetadata().get().getLanguage();
                break;
            case ANNEX:
                Annex annex = annexService.findAnnexByRef(documentRef);
                xmlContent = annex.getContent().getOrError(() -> DOCUMENT_CONTENT_IS_REQUIRED).getSource().getBytes();
                this.setStructureContext(annex.getMetadata().getOrError(() -> "Annex metadata is required!").getDocTemplate());
                language = annex.getMetadata().get().getLanguage();
                break;
            case COUNCIL_EXPLANATORY:
                Explanatory explanatory = explanatoryService.findExplanatoryByRef(documentRef);
                xmlContent = explanatory.getContent().getOrError(() -> DOCUMENT_CONTENT_IS_REQUIRED).getSource().getBytes();
                this.setStructureContext(explanatory.getMetadata().getOrError(() -> "Explanatory metadata is required!").getDocTemplate());
                language = explanatory.getMetadata().get().getLanguage();
                break;
            default:
                LOG.error("Invalid document type");
                return null;
        }
        return new Result(xmlContent, language);
    }

    public NodeValidationResponse validateToc(TocValidationRequest request) {
        Result output = getDocContentAndSetContext(request.getDocumentRef(), LeosCategory.caseInsensitiveValueOf(request.getDocumentType()));
        TocDropResult result = new TocDropResult(true, false, new ArrayList<>());
        if (output != null) {
            documentLanguageContext.setDocumentLanguage(output.language);
            Map<String, DocumentRules.Rule> tableOfContentDocumentRules = structureContextProvider.get().getDocumentRules();
            CheckDocumentRulesVO checkDocumentRulesVO = new CheckDocumentRulesVO();

            if (tableOfContentDocumentRules != null && !tableOfContentDocumentRules.isEmpty()) {
                for (String documentRulesKey : tableOfContentDocumentRules.keySet()) {
                    DocumentRules.Rule rule = tableOfContentDocumentRules.get(documentRulesKey);
                    for (TableOfContentItemVO tableOfContentItemVO : request.getTableOfContentItemVOs()) {
                        if (tableOfContentItemVO.getTocItem().getAknTag().value().equals(BODY)
                                || tableOfContentItemVO.getTocItem().getAknTag().value().equals(PREAMBLE)
                                || tableOfContentItemVO.getTocItem().getAknTag().value().equals(BLOCK)) {
                            validateTocStructure(rule, tableOfContentItemVO, checkDocumentRulesVO);
                        }
                    }
                }
            }
            if (!checkDocumentRulesVO.isValidStructure()) {
                //if warning is false set success to false else set to true to allow addition of the node
                result.setSuccess(checkDocumentRulesVO.isWarning());
                result.setWarning(checkDocumentRulesVO.isWarning());
                if (checkDocumentRulesVO.isWarning()) {
                    result.setWarningMessageKeys(checkDocumentRulesVO.getMessageKey());
                } else {
                    result.setWarningMessageKeys(null);
                }
            }
        }
        return new NodeValidationResponse(result);
    }

    private TocDropResult validateDrop(NodeDropValidationRequest request, byte[] xmlContent) {
        Map<TocItem, List<TocItem>> tableOfContentRules = structureContextProvider.get().getTocRules();
        Map<TocItem, List<List<TocItem>>> tableOfContentRulesOrders = structureContextProvider.get().getTocRulesOrders();
        Map<String, DocumentRules.Rule> tableOfContentDocumentRules = structureContextProvider.get().getDocumentRules();
        List<TocItem> tocItems = structureContextProvider.get().getTocItems();
        List<NumberingConfig> numberingConfigs = structureContextProvider.get().getNumberingConfigs();

        Document document = createXercesDocument(xmlContent);
        String language = documentLanguageContext.getDocumentLanguage();

        TableOfContentItemVO draggedTocItemVO = getTableOfContentItemVO(request.getDraggedNodeId().get(0),
                request.getDraggedNodeTagName(), tocItems, numberingConfigs, document, language, messageHelper);
        TableOfContentItemVO targetTocItemVO = getTableOfContentItemVO(request.getTargetNodeId(),
                request.getTargetNodeTagName(), tocItems, numberingConfigs, document, language, messageHelper);
        TableOfContentItemVO parentTocItemVO = getTableOfContentItemVO(request.getParentNodeId(),
                request.getParentNodeTagName(), tocItems, numberingConfigs, document, language, messageHelper);

        TocDropResult result = new TocDropResult(true, false, "toc.edit.window.drop.success.message",
                new ArrayList<>(), draggedTocItemVO, targetTocItemVO);

        if (draggedTocItemVO != null && !isItemDroppedOnSameTarget(result, draggedTocItemVO, targetTocItemVO)) {
            validateAddingItemAsChildOrSibling(result, draggedTocItemVO, targetTocItemVO, tableOfContentRules, tableOfContentRulesOrders,
                    parentTocItemVO, request.getPosition(), language);
        }
        if (result.isSuccess()) {
            validateDocumentRules(result, tableOfContentDocumentRules, draggedTocItemVO, targetTocItemVO, parentTocItemVO,
                    request.getPosition(), request.getTableOfContentItemVOs());
        }

        return result;
    }

    private String getDocumentName(byte[] xmlContent) {
        String docNameXPath = this.xPathCatalog.getXPathDocumentName();
        return this.xmlContentProcessor.getElementValue(xmlContent, docNameXPath, true);
    }

    private void validateDocumentRules(final TocDropResult result, final Map<String, DocumentRules.Rule> tableOfContentDocumentRules,
                                       TableOfContentItemVO sourceItem, final TableOfContentItemVO targetTocItemVO,
                                       TableOfContentItemVO parentTocItemVO, final TocItemPosition position,
                                       final List<TableOfContentItemVO> tableOfContentItemVOs) {

        CheckDocumentRulesVO checkDocumentRulesVO = new CheckDocumentRulesVO();

        // This is a recursive call that will add the realSourceItemVO in checkDocumentRulesVO
        for (TableOfContentItemVO tableOfContentItemVO : tableOfContentItemVOs) {
            if (tableOfContentItemVO.getTagName().equals(AknTag.MAIN_BODY) ||
                    tableOfContentItemVO.getTagName().equals(AknTag.BODY)) {
                // This is a recursive call that will add data in checkDocumentRulesVO
                this.getActualSourceItemVO(tableOfContentItemVO, sourceItem, checkDocumentRulesVO);
            }
        }
        if (checkDocumentRulesVO.getActualSourceItemVO() != null) {
            sourceItem = checkDocumentRulesVO.getActualSourceItemVO();
        }

        if (tableOfContentDocumentRules != null && !tableOfContentDocumentRules.isEmpty()) {
            for (String documentRulesKey : tableOfContentDocumentRules.keySet()) {
                DocumentRules.Rule rule = tableOfContentDocumentRules.get(documentRulesKey);
                for (TableOfContentItemVO tableOfContentItemVO : tableOfContentItemVOs) {
                    if (tableOfContentItemVO.getTagName().equals(AknTag.MAIN_BODY)) {
                        // This is a recursive call that will add data in checkDocumentRulesVO
                        this.checkLevelStructureInItem(rule, tableOfContentItemVO, checkDocumentRulesVO, sourceItem, targetTocItemVO, position);
                    } else if (tableOfContentItemVO.getTagName().equals(AknTag.BODY)) {
                        validateHigherDivisionStructure(rule, tableOfContentItemVO, checkDocumentRulesVO, sourceItem,
                                targetTocItemVO, parentTocItemVO, position);
                    }
                    validateOnlyOneOccurenceElementStructure(result, rule, tableOfContentItemVOs, checkDocumentRulesVO, sourceItem,
                            targetTocItemVO, parentTocItemVO, position);
                }
            }
        }
        if (!checkDocumentRulesVO.isValidStructure()) {
            //if warning is false set success to false else set to true to allow addition of the node
            result.setSuccess(checkDocumentRulesVO.isWarning());
            result.setWarning(checkDocumentRulesVO.isWarning());
            if (checkDocumentRulesVO.isWarning()) {
                result.setWarningMessageKeys(checkDocumentRulesVO.getMessageKey());
                result.setMessageKey("");
            } else {
                result.setMessageKey(checkDocumentRulesVO.getMessageKey().get(0));
            }
        }
    }

    private void getActualSourceItemVO(TableOfContentItemVO tableOfContentItemVOToCheck, TableOfContentItemVO sourceItem, CheckDocumentRulesVO checkDocumentRulesVO) {
        for (TableOfContentItemVO tableOfContentItemVO : tableOfContentItemVOToCheck.getChildItems()) {
            if (tableOfContentItemVO.getId().equals(sourceItem.getId())) {
                checkDocumentRulesVO.setActualSourceItemVO(tableOfContentItemVO);
                return;
            }
            this.getActualSourceItemVO(tableOfContentItemVO, sourceItem, checkDocumentRulesVO);
        }
    }

    private void validateTocStructure(DocumentRules.Rule rule, TableOfContentItemVO tableOfContentItemVO,
                                      CheckDocumentRulesVO checkDocumentRulesVO) {
        AknTag tocItem = rule.getTocItem();
        String ruleTypeString = rule.getType(); // Get the string
        DocumentRuleType ruleType = Arrays.stream(DocumentRuleType.values())
                .filter(r -> r.getRuleType().equals(ruleTypeString))
                .findFirst()
                .orElse(null);
        if (ruleType == null) {
            return;
        }
        switch (ruleType) {
            case STRUCTURE_VALIDATION:
                if (checkHigherDivisionExists(tableOfContentItemVO) && isTocItemOutsideHigherDivision(tocItem, tableOfContentItemVO)) {
                    setInvalidStructureWarning(checkDocumentRulesVO, rule.getErrorMessage());
                }
                break;
            case ONLY_ONE_OCCURENCE_ELEMENT:
                if(checkSeveralOccurences(tableOfContentItemVO, rule)) {
                    setInvalidStructureWarning(checkDocumentRulesVO, rule.getErrorMessage());
                }
                break;
            case NOT_EMPTY_HIGHER_DIVISION:
                if (checkHigherDivisionIsEmpty(tableOfContentItemVO)) {
                    setInvalidStructureWarning(checkDocumentRulesVO, rule.getErrorMessage());
                }
                break;
            case NOT_EMPTY_ELEMENT:
                if (checkElementIsEmpty(tableOfContentItemVO, rule)) {
                    setInvalidStructureWarning(checkDocumentRulesVO, rule.getErrorMessage());
                }
                break;
            case HIERARCHY:
                List<HigherDivisionType> types = rule.getHigherDivisions().getTypes();
                if (!isHierarchyValid(tableOfContentItemVO, tocItem, types)) {
                    setInvalidStructureWarning(checkDocumentRulesVO, rule.getErrorMessage());
                }
                break;
            default:
        }
    }

    private void validateOnlyOneOccurenceElementStructure(final TocDropResult result, DocumentRules.Rule rule,
                                                          List<TableOfContentItemVO> tableOfContentItemVOs,
                                                          CheckDocumentRulesVO checkDocumentRulesVO,
                                                          TableOfContentItemVO sourceItem,
                                                          TableOfContentItemVO targetItem,
                                                          TableOfContentItemVO parentTocItemVO,
                                                          TocItemPosition position) {
        AknTag tocItem = rule.getTocItem();
        String ruleTypeString = rule.getType(); // Get the string
        DocumentRuleType ruleType = Arrays.stream(DocumentRuleType.values())
                .filter(r -> r.getRuleType().equals(ruleTypeString))
                .findFirst()
                .orElse(null);
        if (ruleType == null) {
            return;
        }
        TableOfContentItemVO parentTargetItem = parentTocItemVO;
        if (position.equals(TocItemPosition.AS_CHILDREN)) {
            parentTargetItem = targetItem;
        }
        if (parentTargetItem.getId() != null && ruleType.equals(DocumentRuleType.ONLY_ONE_OCCURENCE_ELEMENT) && parentTargetItem.getTagName().equals(tocItem)) {
            Optional<TableOfContentItemVO> foundTargetItem = TableOfContentHelper.getItemFromTocById(parentTargetItem.getId(), tableOfContentItemVOs);
            if (foundTargetItem.isPresent()) {
                List<TableOfContentItemVO> foundChildren = TableOfContentHelper.getChildrenWithTags(foundTargetItem.get(),
                        Arrays.asList(getTagValueFromTocItemVo(sourceItem)));
                foundChildren =
                        foundChildren.stream().filter(t -> (t.getSoftActionAttr() == null ||
                                (!t.getSoftActionAttr().equals(SoftActionType.DELETE)
                                        && !t.getSoftActionAttr().equals(SoftActionType.MOVE_TO)))
                                && (t.getTrackChangeAction() == null
                                || !t.getTrackChangeAction().equals(TrackChangeActionType.DELETE))).collect(Collectors.toList());
                if ((foundChildren.size() == 1 && !foundChildren.get(0).getId().equals(sourceItem.getId())) || (foundChildren.size() > 1)) {
                    result.setSuccess(false);
                    result.setMessageKey(rule.getErrorMessage());
                    result.setSourceItem(sourceItem);
                    result.setTargetItem(targetItem);
                }
            }
        }
    }

    private void validateHigherDivisionStructure(DocumentRules.Rule rule, TableOfContentItemVO tableOfContentItemVO,
                                                 CheckDocumentRulesVO checkDocumentRulesVO, TableOfContentItemVO sourceItem,
                                                 TableOfContentItemVO targetItem, TableOfContentItemVO parentTocItemVO,
                                                 TocItemPosition position) {
        AknTag tocItem = rule.getTocItem();
        String ruleTypeString = rule.getType(); // Get the string
        DocumentRuleType ruleType = Arrays.stream(DocumentRuleType.values())
                .filter(r -> r.getRuleType().equals(ruleTypeString))
                .findFirst()
                .orElse(null);
        if (ruleType == null) {
            return;
        }
        TocItem sourceTocItem = StructureConfigUtils.getTocItemByName(structureContextProvider, sourceItem.getTagName());
        TocItem targetTocItem = StructureConfigUtils.getTocItemByName(structureContextProvider, targetItem.getTagName());
        TocItem parentTocItem = StructureConfigUtils.getTocItemByName(structureContextProvider, parentTocItemVO.getTagName());
        boolean sourceIsHigherElement = sourceTocItem.isHigherElement();
        boolean targetIsHigherElement = targetTocItem.isHigherElement();
        boolean parentIsNotHigherElement = !parentTocItem.isHigherElement();
        boolean positionAsChildren = position.equals(TocItemPosition.AS_CHILDREN);
        boolean targetAndSourceAreNotHigherElements = !sourceIsHigherElement && !targetIsHigherElement;
        AknTag sourceItemTag = sourceItem.getTagName();

        switch (ruleType) {
            case STRUCTURE_VALIDATION:
                if (sourceItemTag.equals(tocItem)) {
                    if (targetIsHigherElement && positionAsChildren) {
                        return;
                    } else {
                        if ((!sourceIsHigherElement && targetIsHigherElement && !positionAsChildren && parentIsNotHigherElement) ||
                                (targetAndSourceAreNotHigherElements && checkHigherDivisionExists(tableOfContentItemVO) && parentIsNotHigherElement)) {
                            setInvalidStructureWarning(checkDocumentRulesVO, rule.getErrorMessage());
                        }
                    }
                }
                break;
            case NOT_EMPTY_HIGHER_DIVISION:
                if (checkHigherDivisionIsEmpty(tableOfContentItemVO)) {
                    setInvalidStructureWarning(checkDocumentRulesVO, rule.getErrorMessage());
                }
                break;
            case HIERARCHY:
                List<HigherDivisionType> types = rule.getHigherDivisions().getTypes();
                if ((sourceIsHigherElement && targetIsHigherElement && !positionAsChildren && parentIsNotHigherElement) ||
                        (sourceIsHigherElement && !targetIsHigherElement &&
                                !isInHierarchy(sourceItem, tableOfContentItemVO, types, tocItem, position)) ||
                        !isHierarchyValid(tableOfContentItemVO, tocItem, types)) {
                    setInvalidStructureWarning(checkDocumentRulesVO, rule.getErrorMessage());
                }
                break;
            default:
        }
    }

    private boolean isTocItemOutsideHigherDivision(AknTag tocItem, TableOfContentItemVO tableOfContentItemVO) {
        TocItem currentItem = StructureConfigUtils.getTocItemByName(this.structureContextProvider,
                tableOfContentItemVO.getTagName());
        if (!currentItem.isHigherElement() && currentItem.getAknTag().equals(tocItem)) {
            TocItem parentTocItem = StructureConfigUtils.getTocItemByName(this.structureContextProvider,
                    tableOfContentItemVO.getParentItem().getTagName());
            return !parentTocItem.isHigherElement();
        }
        return tableOfContentItemVO.getChildItems().stream()
                .anyMatch(child -> isTocItemOutsideHigherDivision(tocItem, child));
    }

    private boolean checkSeveralOccurences(TableOfContentItemVO tableOfContentItemVO, DocumentRules.Rule rule) {
        AknTag ruleTocItem = rule.getTocItem();
        if(tableOfContentItemVO.getTagName().equals(ruleTocItem)) {
            List<TableOfContentItemVO> childItems =
                    tableOfContentItemVO.getChildItems().stream().filter(t -> (t.getSoftActionAttr() == null ||
                            (!t.getSoftActionAttr().equals(SoftActionType.DELETE)
                            && !t.getSoftActionAttr().equals(SoftActionType.MOVE_TO)))
                            && (t.getTrackChangeAction() == null
                            || !t.getTrackChangeAction().equals(TrackChangeActionType.DELETE))).collect(Collectors.toList());
            return !childItems.stream()
                    .collect(Collectors.groupingBy(t -> t.getTagName().value(), Collectors.toList()))
                    .values()
                    .stream()
                    .filter(i -> i.size() > 1)
                    .flatMap(j -> j.stream())
                    .collect(Collectors.toList()).isEmpty();
        }
        for(TableOfContentItemVO childTableOfContentItemVO : tableOfContentItemVO.getChildItems()) {
            if (checkSeveralOccurences(childTableOfContentItemVO, rule)) {
                return true;
            }
        }
        return false;
    }

    private boolean checkHigherDivisionExists(TableOfContentItemVO tableOfContentItemVO) {
        TocItem tocItem = StructureConfigUtils.getTocItemByName(structureContextProvider, tableOfContentItemVO.getTagName());
        if (tocItem.isHigherElement()) {
            return true;
        }
        for (TableOfContentItemVO childTableOfContentItemVO : tableOfContentItemVO.getChildItems()) {
            if (checkHigherDivisionExists(childTableOfContentItemVO)) {
                return true;
            }
        }
        return false;
    }

    private String getHigherDivisionFromTree(TableOfContentItemVO tableOfContentItemVO) {
        TocItem tocItem = StructureConfigUtils.getTocItemByName(structureContextProvider, tableOfContentItemVO.getTagName());
        if (tocItem.isHigherElement()) {
            return tableOfContentItemVO.getTagName().value();
        }
        for (TableOfContentItemVO childTableOfContentItemVO : tableOfContentItemVO.getChildItems()) {
            if (checkHigherDivisionExists(childTableOfContentItemVO)) {
                return getHigherDivisionFromTree(childTableOfContentItemVO);
            }
        }
        return "";
    }

    private boolean isInHierarchy(TableOfContentItemVO sourceItem, TableOfContentItemVO tableOfContentItemVO,
                                  List<HigherDivisionType> higherDivisionTypes, AknTag tocItem, TocItemPosition position) {
        boolean addedInHierarchy = true;
        if (sourceItem.getTagName().equals(tocItem)) {
            String higherDivision = getHigherDivisionFromTree(tableOfContentItemVO);
            if (!StringUtils.isEmpty(higherDivision)) {
                addedInHierarchy = higherDivisionTypes.stream().anyMatch(higherDivisionType ->
                        higherDivision.equalsIgnoreCase(higherDivisionType.value())
                                && position.equals(TocItemPosition.AS_CHILDREN));
            }
        }
        return addedInHierarchy;
    }

    private boolean isItemExistsInToc(AknTag tocItem, List<TableOfContentItemVO> higherDivisions) {
        TableOfContentItemVO tableOfContentItemVO = higherDivisions.stream().filter(higherDivision ->
                higherDivision.getTagName().equals(tocItem)).findFirst().orElse(null);
        return tableOfContentItemVO != null;
    }

    private boolean isHierarchyValid(TableOfContentItemVO tableOfContentItemVO, AknTag tocItem,
                                     List<HigherDivisionType> higherDivisionTypes) {
        List<TableOfContentItemVO> higherDivisions = getAllHigherDivisionsFromTree(tableOfContentItemVO);
        boolean isHierarchyValid = true;
        List<String> matchedHigherDivisionsWithRule = new ArrayList<>();
        if (higherDivisions != null && higherDivisions.size() > 1 && isItemExistsInToc(tocItem, higherDivisions)) {
            higherDivisions.forEach(higherDivision -> {
                AknTag aknTagValue = higherDivision.getTagName();
                if (higherDivisionTypes.stream().anyMatch(type -> type.value().equals(aknTagValue.value()))) {
                    matchedHigherDivisionsWithRule.add(aknTagValue.value());
                }
            });
            if (!matchedHigherDivisionsWithRule.isEmpty()) {
                List<TableOfContentItemVO> matchedHigherDivisions = higherDivisions.stream().filter(division -> {
                    AknTag aknTagValue = division.getTagName();
                    return aknTagValue.equals(tocItem);
                }).collect(Collectors.toList());

                if (matchedHigherDivisions != null && !matchedHigherDivisions.isEmpty()) {
                    isHierarchyValid = checkValidHierarchy(matchedHigherDivisions);
                } else {
                    isHierarchyValid = true;
                }
            }
        }
        return isHierarchyValid;
    }

    private boolean checkValidHierarchy(List<TableOfContentItemVO> matchedHigherDivisions) {
        boolean matches = true;
        for (TableOfContentItemVO higherDivision : matchedHigherDivisions) {
            TocItem tocItem = StructureConfigUtils.getTocItemByName(this.structureContextProvider, higherDivision.getParentItem().getTagName());
            if (!tocItem.isHigherElement()) {
                matches = false;
                break;
            }
        }
        return matches;
    }

    private List<TableOfContentItemVO> getAllHigherDivisionsFromTree(TableOfContentItemVO tableOfContentItemVO) {
        TocItem tocItem = StructureConfigUtils.getTocItemByName(this.structureContextProvider, tableOfContentItemVO.getTagName());
        Stream<TableOfContentItemVO> currentElement = tocItem.isHigherElement() ?
                Stream.of(tableOfContentItemVO) : Stream.empty();

        Stream<TableOfContentItemVO> childElements = tableOfContentItemVO.getChildItems().stream()
                .flatMap(child -> getAllHigherDivisionsFromTree(child).stream());

        return Stream.concat(currentElement, childElements).collect(Collectors.toList());
    }

    private boolean checkHigherDivisionIsEmpty(TableOfContentItemVO tableOfContentItemVO) {
        TocItem tocItem = StructureConfigUtils.getTocItemByName(this.structureContextProvider, tableOfContentItemVO.getTagName());
        if (tocItem.isHigherElement()) {
            if (tableOfContentItemVO.getChildItems() != null && tableOfContentItemVO.getChildItems().isEmpty() &&
                    tableOfContentItemVO.getSoftActionAttr() == null) {
                return true;
            }
        }
        for (TableOfContentItemVO childTableOfContentItemVO : tableOfContentItemVO.getChildItems()) {
            if (checkHigherDivisionIsEmpty(childTableOfContentItemVO)) {
                return true;
            }
        }
        return false;
    }

    private boolean checkElementIsEmpty(TableOfContentItemVO tableOfContentItemVO, DocumentRules.Rule rule) {
        String elementName = rule.getTocItem().value();
        if (tableOfContentItemVO.getTocItem().getAknTag().value().equals(elementName)) {
            if (tableOfContentItemVO.getChildItems() != null
                    && (tableOfContentItemVO.getChildItems().isEmpty()
                        || tableOfContentItemVO.getChildItems().stream().filter(elem ->
                                rule.getLowerElements().getTypes().stream()
                                        .map(elemType -> elemType.value())
                                        .collect(Collectors.toList())
                                        .contains(elem.getTocItem().getAknTag().value())
                           ).filter(elem -> elem.getTrackChangeAction() == null || !elem.getTrackChangeAction().equals("delete")).count() == 0)
                    && tableOfContentItemVO.getSoftActionAttr() == null) {
                return true;
            }
        }
        for (TableOfContentItemVO childTableOfContentItemVO : tableOfContentItemVO.getChildItems()) {
            if (checkElementIsEmpty(childTableOfContentItemVO, rule)) {
                return true;
            }
        }
        return false;
    }

    private void setInvalidStructureWarning(CheckDocumentRulesVO checkDocumentRulesVO, String errorMessage) {
        if (!checkDocumentRulesVO.getMessageKey().contains(errorMessage)) {
            checkDocumentRulesVO.setValidStructure(false);
            checkDocumentRulesVO.setWarning(true);
            checkDocumentRulesVO.getMessageKey().add(errorMessage);
        }
    }

    private void checkLevelStructureInItem(DocumentRules.Rule rule, TableOfContentItemVO tableOfContentItemVOToCheck, CheckDocumentRulesVO checkDocumentRulesVO,
                                           TableOfContentItemVO sourceItem, TableOfContentItemVO targetTocItemVO, TocItemPosition position) {

        if (!checkDocumentRulesVO.isValidStructure()) {
            return;
        }

        String aknElementName = rule.getTocItem().value();
        List<String> exceptionElementsList = rule.getException().getTocItems().stream().map(element -> element.value()).collect(Collectors.toList());
        exceptionElementsList.add(aknElementName);

        if (!checkDocumentRulesVO.isFirstElementFound() && sourceItem.getTagName().value().equals(aknElementName)
                && tableOfContentItemVOToCheck.getId().equals(targetTocItemVO.getId()) && position.equals(TocItemPosition.BEFORE)) {
            checkDocumentRulesVO.setFirstElementFound(true);
        }
        if (checkDocumentRulesVO.isFirstElementFound() && !exceptionElementsList.contains(sourceItem.getTagName().value())
                && tableOfContentItemVOToCheck.getId().equals(targetTocItemVO.getId()) && position.equals(TocItemPosition.BEFORE)) {
            checkDocumentRulesVO.setNotAllowedElementFound(true);
        }
        if (checkDocumentRulesVO.isFirstElementFound() && checkDocumentRulesVO.isNotAllowedElementFound() && sourceItem.getTagName().value().equals(aknElementName)
                && tableOfContentItemVOToCheck.getId().equals(targetTocItemVO.getId()) && position.equals(TocItemPosition.BEFORE)) {
            checkDocumentRulesVO.setValidStructure(false);
            checkDocumentRulesVO.getMessageKey().add(rule.getErrorMessage());
            return;
        }
        if (tableOfContentItemVOToCheck.getId().equals(targetTocItemVO.getId()) && position.equals(TocItemPosition.BEFORE)) {
            for (TableOfContentItemVO tableOfContentItemVO : sourceItem.getChildItems()) {
                this.checkLevelStructureInItem(rule, tableOfContentItemVO, checkDocumentRulesVO, sourceItem, targetTocItemVO, position);
            }
        }

        if (!checkDocumentRulesVO.isFirstElementFound() && tableOfContentItemVOToCheck.getTagName().value().equals(aknElementName)) {
            checkDocumentRulesVO.setFirstElementFound(true);
        }
        if (checkDocumentRulesVO.isFirstElementFound() && !exceptionElementsList.contains(tableOfContentItemVOToCheck.getTagName().value())) {
            checkDocumentRulesVO.setNotAllowedElementFound(true);
        }
        if (checkDocumentRulesVO.isFirstElementFound() && checkDocumentRulesVO.isNotAllowedElementFound()
                && tableOfContentItemVOToCheck.getTagName().value().equals(aknElementName)) {
            checkDocumentRulesVO.setValidStructure(false);
            checkDocumentRulesVO.getMessageKey().add(rule.getErrorMessage());
            return;
        }

        for (TableOfContentItemVO tableOfContentItemVO : tableOfContentItemVOToCheck.getChildItems()) {
            this.checkLevelStructureInItem(rule, tableOfContentItemVO, checkDocumentRulesVO, sourceItem, targetTocItemVO, position);
        }

        boolean isAfter = position.equals(TocItemPosition.AFTER) || position.equals(TocItemPosition.AS_CHILDREN);
        if (!checkDocumentRulesVO.isFirstElementFound() && sourceItem.getTagName().value().equals(aknElementName)
                && tableOfContentItemVOToCheck.getId().equals(targetTocItemVO.getId())
                && isAfter) {
            checkDocumentRulesVO.setFirstElementFound(true);
        }
        if (checkDocumentRulesVO.isFirstElementFound() && !exceptionElementsList.contains(sourceItem.getTagName().value())
                && tableOfContentItemVOToCheck.getId().equals(targetTocItemVO.getId())
                && isAfter) {
            checkDocumentRulesVO.setNotAllowedElementFound(true);
        }
        if (checkDocumentRulesVO.isFirstElementFound() && checkDocumentRulesVO.isNotAllowedElementFound() && sourceItem.getTagName().value().equals(aknElementName)
                && tableOfContentItemVOToCheck.getId().equals(targetTocItemVO.getId())
                && isAfter) {
            checkDocumentRulesVO.setValidStructure(false);
            checkDocumentRulesVO.getMessageKey().add(rule.getErrorMessage());
            return;
        }
        if (tableOfContentItemVOToCheck.getId().equals(targetTocItemVO.getId()) && position.equals(TocItemPosition.AFTER)) {
            for (TableOfContentItemVO tableOfContentItemVO : sourceItem.getChildItems()) {
                this.checkLevelStructureInItem(rule, tableOfContentItemVO, checkDocumentRulesVO, sourceItem, targetTocItemVO, position);
            }
        }
    }

    private static TableOfContentItemVO getTableOfContentItemVO(String nodeId, String nodeName, List<TocItem> tocItems,
            List<NumberingConfig> numberingConfigs, Document document, String language, MessageHelper messageHelper) {
        TableOfContentItemVO tableOfContentItemVO = null;
        if (nodeId != null) {
            Node node = getElementById(document, nodeId);
            if (node != null) {
                tableOfContentItemVO = buildTableOfContentsItemVO(numberingConfigs, tocItems, node, language, messageHelper, true);
            } else {
                TocItem draggedTocItem = StructureConfigUtils.getTocItemByName(tocItems, nodeName);
                tableOfContentItemVO = new TableOfContentItemVO(draggedTocItem, nodeId, null, null, null, null, null, null, null, null);
            }
        }
        return tableOfContentItemVO;
    }

    private boolean isItemDroppedOnSameTarget(final TocDropResult result, final TableOfContentItemVO sourceItem,
                                              final TableOfContentItemVO targetItem) {
        if (sourceItem.equals(targetItem)) {
            result.setSuccess(false);
            result.setMessageKey("toc.edit.window.drop.error.same.item.message");
            result.setSourceItem(sourceItem);
            result.setTargetItem(targetItem);
            return true;
        }
        return false;
    }

    protected boolean validateAddingItemAsChildOrSibling(final TocDropResult result, final TableOfContentItemVO sourceItem,
            final TableOfContentItemVO targetItem,
            final Map<TocItem, List<TocItem>> tableOfContentRules, final Map<TocItem, List<List<TocItem>>> tableOfContentRulesOrders,
            final TableOfContentItemVO parentItem, final TocItemPosition position, String language) {

        TocItem targetTocItem = StructureConfigUtils.getTocItemByName(this.structureContextProvider,
                targetItem.getTagName());
        TocItem sourceTocItem = StructureConfigUtils.getTocItemByName(this.structureContextProvider,
                sourceItem.getTagName());
        List<TocItem> targetTocItems = searchInRules(targetTocItem.getAknTag(), tableOfContentRules);
        boolean isTocItemSibling;
        if (isSourceDivision(sourceItem) || isCrossheading(sourceItem) || isDroppedOnPointOrIndent(sourceItem, targetItem) || getTagValueFromTocItemVo(sourceItem).
                equals(getTagValueFromTocItemVo(targetItem))) {
            isTocItemSibling = true;
        } else if (CollectionUtils.isNotEmpty(targetTocItems) && targetTocItems.contains(sourceTocItem)) {
            //If target item type is root, source item will be added as child, else validate dropping item at dragged location
            if (targetTocItem.isRoot()) {
                return true;
            }
            isTocItemSibling = false;
        } else {
            // If child elements not allowed in target validate adding it to its parent
            isTocItemSibling = true;
        }
        TableOfContentItemVO actualTargetItem = getActualTargetItem(sourceItem, targetItem, parentItem, position, isTocItemSibling);
        return validateAddingToActualTargetItem(result, sourceItem, targetItem, parentItem, tableOfContentRules, tableOfContentRulesOrders, actualTargetItem,
                position,
                language);
    }

    protected TableOfContentItemVO getActualTargetItem(final TableOfContentItemVO sourceItem, final TableOfContentItemVO targetItem, final TableOfContentItemVO parentItem,
                                                       final TocItemPosition position, boolean isTocItemSibling) {
        TocItem tocItem = StructureConfigUtils.getTocItemByName(this.structureContextProvider, targetItem.getTagName());
        switch (position) {
            case AS_CHILDREN:
                if ((isTocItemSibling && parentItem != null && !tocItem.isSameParentAsChild() && !isCrossheading(sourceItem)
                        || (tocItem.isSameParentAsChild() && targetItem.containsItem(LIST)))
                        || (targetItem.getId().equals(SOFT_MOVE_PLACEHOLDER_ID_PREFIX + sourceItem.getId()))
                        || (getTagValueFromTocItemVo(targetItem).equalsIgnoreCase(SUBPARAGRAPH) && isCrossheading(sourceItem))) {
                    return parentItem;
                } else if (!sourceItem.equals(targetItem)) {
                    return targetItem;
                }
                break;
            case BEFORE:
                return parentItem != null ? parentItem : targetItem;
            case AFTER:
                return isTocItemSibling ? parentItem : targetItem;
        }
        return null;
    }

    protected boolean isCrossheading(TableOfContentItemVO sourceItem) {
        String sourceTagValue = getTagValueFromTocItemVo(sourceItem);
        return sourceTagValue.equalsIgnoreCase(CROSSHEADING);
    }

    private boolean isDroppedOnPointOrIndent(TableOfContentItemVO sourceItem, TableOfContentItemVO targetItem) {
        String sourceTagValue = getTagValueFromTocItemVo(sourceItem);
        String targetTagValue = getTagValueFromTocItemVo(targetItem);
        return (sourceTagValue.equalsIgnoreCase(CROSSHEADING) || sourceTagValue.equals(POINT) || sourceTagValue.equals(INDENT)) && (targetTagValue.equals(POINT) || targetTagValue.equals(INDENT));
    }

    private boolean isSourceDivision(TableOfContentItemVO sourceItem) {
        String sourceTagValue = getTagValueFromTocItemVo(sourceItem);
        return sourceTagValue.equals(DIVISION);
    }

    protected boolean validateAddingToActualTargetItem(final TocDropResult result,
                                                       final TableOfContentItemVO sourceItem,
                                                       final TableOfContentItemVO targetItem,
                                                       final TableOfContentItemVO parentItem,
                                                       final Map<TocItem, List<TocItem>> tableOfContentRules,
                                                       final Map<TocItem, List<List<TocItem>>> tableOfContentOrderRules,
                                                       final TableOfContentItemVO actualTargetItem,
                                                       final TocItemPosition position, String language) {

        TocItem parentTocItem = actualTargetItem != null ? StructureConfigUtils.getTocItemByName(this.structureContextProvider,
                actualTargetItem.getTagName()) : null;
        List<TocItem> parentTocItems = searchInRules(actualTargetItem.getTagName(), tableOfContentRules);
        boolean validOrder =  validateOnOrderRule(result, sourceItem, targetItem, parentItem, tableOfContentOrderRules, position);
        boolean parentAndSourceTypeCompatible = validateParentAndSourceTypeCompatibility(result, sourceItem, actualTargetItem, parentTocItem, parentTocItems);
        boolean validAddingToItem = validateAddingToItem(result, sourceItem, targetItem, actualTargetItem, position, language);
        boolean maxDepthNotReached = validateMaxDepth(result, sourceItem, targetItem);
        return validOrder && parentAndSourceTypeCompatible && validAddingToItem && maxDepthNotReached;
    }

    protected boolean validateOnOrderRule(final TocDropResult result,
                                          final TableOfContentItemVO sourceItem,
                                          final TableOfContentItemVO targetItem,
                                          final TableOfContentItemVO parentItem,
                                          final Map<TocItem, List<List<TocItem>>> tableOfContentOrderRules,
                                          final TocItemPosition position) {
        TableOfContentItemVO actualTargetItem;
        switch (position) {
            case AS_CHILDREN:
                actualTargetItem = targetItem;
                break;
            case BEFORE:
                actualTargetItem = parentItem;
                break;
            case AFTER:
                actualTargetItem = parentItem;
                break;
            default:
                return true;
        }
        List<List<TocItem>> listsOrders = searchInOrderRules(StructureConfigUtils.getTocItemByName(this.structureContextProvider,
                actualTargetItem.getTagName()), tableOfContentOrderRules);
        if (listsOrders != null) {
            for (List<TocItem> list : listsOrders) {
                switch (position) {
                    case AS_CHILDREN:
                        if (list.get(list.size() - 1).getAknTag().equals(sourceItem.getTagName())) {
                            return true;
                        }
                        break;
                    case BEFORE:
                        for (int i = 0; i < list.size(); i++) {
                            TocItem tocItem = list.get(i);
                            if (targetItem.getTagName().equals(tocItem.getAknTag())
                                    && i > 0
                                    && list.get(i - 1).getAknTag().equals(sourceItem.getTagName())) {
                                return true;
                            }
                        }
                        break;
                    case AFTER:
                        for (int i = 0; i < list.size(); i++) {
                            TocItem tocItem = list.get(i);
                            if (targetItem.getTagName().equals(tocItem.getAknTag())
                                    && i < list.size() - 1
                                    && list.get(i + 1).getAknTag().equals(sourceItem.getTagName())) {
                                return true;
                            }
                        }
                        break;
                    default:
                        return true;
                }

            }
        }
        if (listsOrders != null && !listsOrders.isEmpty()) {
            result.setSuccess(false);
            result.setMessageKey("toc.edit.window.drop.error.wrong.order.message");
            result.setSourceItem(sourceItem);
            result.setTargetItem(targetItem);
        }
        return listsOrders == null || listsOrders.isEmpty();
    }

    protected abstract boolean validateAddingToItem(final TocDropResult result, final TableOfContentItemVO sourceItem, final TableOfContentItemVO targetItem,
                                                    final TableOfContentItemVO actualTargetItem, final TocItemPosition position, String language);


    private boolean validateParentAndSourceTypeCompatibility(final TocDropResult result, final TableOfContentItemVO sourceItem, final TableOfContentItemVO parentItem,
                                                             final TocItem parentTocItem, final List<TocItem> parentTocItems) {

<<<<<<< HEAD
        TocItem sourceTocItem = StructureConfigUtils.getTocItemByName(this.structureContextProvider,
                sourceItem.getTagName());
        if (CollectionUtils.isEmpty(parentTocItems) || !parentTocItems.stream().anyMatch(tocItem -> tocItem.getAknTag().equals(sourceItem.getTagName()))
                || (!sourceTocItem.isSameParentAsChild() && parentTocItem.getAknTag().equals(sourceItem.getTagName()))) {
=======
        if (CollectionUtils.isEmpty(parentTocItems) || !parentTocItems.stream().anyMatch(tocItem -> tocItem.getAknTag().equals(sourceItem.getTocItem().getAknTag()))
                || (!sourceItem.getTocItem().isSameParentAsChild() && parentTocItem.getAknTag().value().equals(sourceItem.getTocItem().getAknTag().value())
                    && !sourceItem.getTocItem().getAknTag().value().equals(RECITALS)
                    )) {
>>>>>>> 1e03555fb (Merge branch '2473-autonomous-acts-akn4eu-4-2-aa-nested-recitals' into 'EPIC_autonomous_acts')
            result.setSuccess(false);
            result.setMessageKey("toc.edit.window.drop.error.message");
            result.setSourceItem(sourceItem);
            result.setTargetItem(parentItem);
            return false;
        }
        return true;
    }

    protected boolean validateMaxDepth(final TocDropResult result, final TableOfContentItemVO sourceItem, final TableOfContentItemVO targetItem) {
        TocItem tocItem = StructureConfigUtils.getTocItemByName(this.structureContextProvider,
                targetItem.getTagName());
        if (tocItem.getMaxDepth() != null) {
            int maxDepthRule = Integer.valueOf(tocItem.getMaxDepth());
            if (maxDepthRule > 0 && targetItem.getItemDepth() >= maxDepthRule) {
                result.setSuccess(false);
                result.setMessageKey("toc.edit.window.drop.error.same.item.message");
                result.setSourceItem(sourceItem);
                result.setTargetItem(targetItem);
                return false;
            }
        }
        return true;
    }

    private void setStructureContext(String docTemplate) {
        structureContextProvider.get().useDocumentTemplate(docTemplate);
    }

    private static class Result {
        public final byte[] xmlContent;
        public final String language;

        public Result(byte[] xmlContent, String language) {
            this.xmlContent = xmlContent;
            this.language = language;
        }
    }

}
