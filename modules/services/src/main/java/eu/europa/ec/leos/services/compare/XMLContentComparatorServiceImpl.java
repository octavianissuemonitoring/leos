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
package eu.europa.ec.leos.services.compare;

import com.google.common.base.Stopwatch;
import eu.europa.ec.leos.i18n.MessageHelper;
import eu.europa.ec.leos.model.action.SoftActionType;
import eu.europa.ec.leos.security.SecurityContext;
import eu.europa.ec.leos.services.compare.vo.Element;
import eu.europa.ec.leos.services.processor.content.XmlContentProcessor;
import eu.europa.ec.leos.services.support.XercesUtils;
import eu.europa.ec.leos.services.support.XmlHelper;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static eu.europa.ec.leos.services.compare.ComparisonHelper.buildElement;
import static eu.europa.ec.leos.services.compare.ComparisonHelper.isAdded;
import static eu.europa.ec.leos.services.compare.ComparisonHelper.isElementContentEqual;
import static eu.europa.ec.leos.services.compare.ComparisonHelper.isElementTransformedFrom;
import static eu.europa.ec.leos.services.compare.ComparisonHelper.isListIntro;
import static eu.europa.ec.leos.services.compare.ComparisonHelper.isListIntroAndFirstSubpoint;
import static eu.europa.ec.leos.services.compare.ComparisonHelper.isSoftAction;
import static eu.europa.ec.leos.services.compare.IndentContentComparatorHelper.containsNotDeletedElementsInOtherContext;
import static eu.europa.ec.leos.services.compare.IndentContentComparatorHelper.hasIndentedChild;
import static eu.europa.ec.leos.services.compare.IndentContentComparatorHelper.isElementIndented;
import static eu.europa.ec.leos.services.compare.IndentContentComparatorHelper.isElementIndentedInOtherContext;
import static eu.europa.ec.leos.services.compare.IndentContentComparatorHelper.isElementRemovedInOtherContext;
import static eu.europa.ec.leos.services.compare.IndentContentComparatorHelper.isElementUnumberedIndentedInOtherContext;
import static eu.europa.ec.leos.services.compare.IndentContentComparatorHelper.isFirstSubElement;
import static eu.europa.ec.leos.services.compare.IndentContentComparatorHelper.isIndentedRenumbering;
import static eu.europa.ec.leos.services.compare.IndentContentComparatorHelper.isRemovedSubparagraphPartOfIndentedFirstElement;
import static eu.europa.ec.leos.services.compare.IndentContentComparatorHelper.shouldBeMarkedAsSoftAdded;
import static eu.europa.ec.leos.services.support.XercesUtils.createXercesDocument;
import static eu.europa.ec.leos.services.support.XercesUtils.getId;
import static eu.europa.ec.leos.services.support.XercesUtils.insertAttributeIfNotPresent;
import static eu.europa.ec.leos.services.support.XercesUtils.updateXMLIDAttribute;
import static eu.europa.ec.leos.services.support.XmlHelper.EMPTY_STRING;
import static eu.europa.ec.leos.services.support.XmlHelper.ID;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_DELETABLE_ATTR;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_EDITABLE_ATTR;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_SOFT_ACTION_ATTR;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_SOFT_ACTION_ROOT_ATTR;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_SOFT_DATE_ATTR;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_SOFT_MOVE_FROM;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_SOFT_MOVE_TO;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_SOFT_TRANS_FROM;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_SOFT_USER_ATTR;
import static eu.europa.ec.leos.services.support.XmlHelper.LIST;
import static eu.europa.ec.leos.services.support.XmlHelper.NUM;
import static eu.europa.ec.leos.services.support.XmlHelper.SOFT_DELETE_PLACEHOLDER_ID_PREFIX;
import static eu.europa.ec.leos.services.support.XmlHelper.SOFT_MOVE_PLACEHOLDER_ID_PREFIX;
import static eu.europa.ec.leos.services.support.XmlHelper.SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX;
import static eu.europa.ec.leos.services.support.XmlHelper.SUBPARAGRAPH;
import static eu.europa.ec.leos.services.support.XmlHelper.SUBPOINT;
import static eu.europa.ec.leos.services.support.XmlHelper.UTF_8;
import static eu.europa.ec.leos.services.support.XmlHelper.XMLID;
import static eu.europa.ec.leos.services.support.XmlHelper.getDateAsXml;
import static eu.europa.ec.leos.services.support.XmlHelper.getSoftUserAttribute;

@Service
public class XMLContentComparatorServiceImpl implements ContentComparatorService {

    private static final Logger LOG = LoggerFactory.getLogger(XMLContentComparatorServiceImpl.class);
    private static final String FAKE = "</fake>";
    private static final String NAME_MATH_TEX = "name=\"mathTex\"";

    protected MessageHelper messageHelper;
    protected TextComparator textComparator;
    protected SecurityContext securityContext;
    protected XmlContentProcessor xmlContentProcessor;

    @Autowired
    public XMLContentComparatorServiceImpl(MessageHelper messageHelper, TextComparator textComparator,
                                           SecurityContext securityContext, XmlContentProcessor xmlContentProcessor) {
        this.messageHelper = messageHelper;
        this.textComparator = textComparator;
        this.securityContext = securityContext;
        this.xmlContentProcessor = xmlContentProcessor;
    }

    @Override
    public String compareContents(ContentComparatorContext context) {

        Stopwatch stopwatch = Stopwatch.createStarted();

        setupCompareElements(context, false);

        computeDifferencesAtNodeLevel(context);

        // LEOS-5819: re-generate soft action label attributes
        byte[] xmlContent = XercesUtils.nodeToByteArray(context.getResultNode());
        Document document = createXercesDocument(xmlContent);
        Node result = document.getFirstChild();
        xmlContentProcessor.updateSoftMoveLabelAttribute(result, LEOS_SOFT_MOVE_TO);
        xmlContentProcessor.updateSoftMoveLabelAttribute(result, LEOS_SOFT_MOVE_FROM);

        LOG.debug("Comparison finished!  ({} milliseconds)", stopwatch.elapsed(TimeUnit.MILLISECONDS));
        return XercesUtils.nodeToString(result);
    }

    private void resetResultNode(ContentComparatorContext context, Node node) {
        node = XercesUtils.importNodeInDocument(node.getOwnerDocument(), node);
        node.setTextContent(EMPTY_STRING);
        context.setResultNode(node);
    }

    protected void addToResultNode(ContentComparatorContext context, Node node) {
        if (node.getOwnerDocument() != context.getResultNode().getOwnerDocument()) {
            node = XercesUtils.importNodeInDocument(context.getResultNode().getOwnerDocument(), node);
        }
        context.getResultNode().appendChild(node);
    }

    protected void appendDeletedNumberElement(ContentComparatorContext context) {
        Element softDeletedNewElement = context.getNewElement();
        Node node = softDeletedNewElement.getNode();
        if(context.getOldContentElements().containsKey(softDeletedNewElement.getTagId().replace(
                SOFT_DELETE_PLACEHOLDER_ID_PREFIX, EMPTY_STRING))) {
            Element originalOldElement = context.getOldContentElements().get(softDeletedNewElement.getTagId().replace(
                    SOFT_DELETE_PLACEHOLDER_ID_PREFIX, EMPTY_STRING));
            node.setTextContent(originalOldElement.getTagContent());
        }
        String attrName = context.getAttrName();
        String attrValue = getStartTagValueForRemovedElement(softDeletedNewElement, context);
        if (attrName != null && attrValue != null) {
            XercesUtils.addAttribute(node, attrName, attrValue);
        }
        addToResultNode(context, node);
    }

    protected String getStartTagValueForRemovedElement(Element newElement, ContentComparatorContext context) {
        String attrValue;
        if (Boolean.TRUE.equals(context.getThreeWayDiff())) {
            if (context.getIntermediateContentElements() != null && newElement!= null && context.getIntermediateContentElements().get(newElement.getTagId()) == null) {
                attrValue = context.getRemovedIntermediateValue();
            } else {
                attrValue = context.getRemovedOriginalValue();
            }
        } else {
            attrValue = context.getRemovedValue();
        }
        return attrValue;
    }

    private void computeDifferencesAtNodeLevel(ContentComparatorContext context) {

        if (shouldIgnoreElement(context.getOldContentRoot())) {
            return;
        }

        int oldContentChildIndex = 0; // current index in oldContentRoot children list
        int newContentChildIndex = 0; // current index in newContentRoot children list
        int intermediateContentChildIndex = 0; // current index in intermediateContentRoot children list

        while (context.getOldContentRoot() != null && oldContentChildIndex < context.getOldContentRoot().getChildren().size()
                && newContentChildIndex < context.getNewContentRoot().getChildren().size()) {

            context.setOldElement(context.getOldContentRoot().getChildren().get(oldContentChildIndex))
                    .setNewElement(context.getNewContentRoot().getChildren().get(newContentChildIndex))
                    .setIndexOfOldElementInNewContent(getBestMatchInList(context.getNewContentRoot().getChildren(), context.getOldElement()))
                    .setIndexOfNewElementInOldContent(getBestMatchInList(context.getOldContentRoot().getChildren(), context.getNewElement()));

            if(isElementIndexLessThanRootChildren(context.getIntermediateContentRoot(), intermediateContentChildIndex)) {
                context.setIntermediateElement(context.getIntermediateContentRoot().getChildren().get(intermediateContentChildIndex));
            }

            // at each step, check for a particular structural change in this order
            if (shouldIgnoreElement(context.getNewElement())) {
                newContentChildIndex++;
                if(context.getThreeWayDiff() && shouldIgnoreElement(context.getIntermediateElement())) {
                    intermediateContentChildIndex++;
                }
            } else if (shouldIgnoreElement(context.getOldElement())) {
                oldContentChildIndex++;
                if(context.getThreeWayDiff() && shouldIgnoreElement(context.getIntermediateElement())) {
                    intermediateContentChildIndex++;
                }
            } else if (newContentChildIndex == context.getIndexOfOldElementInNewContent()) {
                if (context.getThreeWayDiff() && isIntermediateElementRemovedInNewContent(context)) {
                    if (isElementIndexLessThanRootChildren(context.getIntermediateContentRoot(), intermediateContentChildIndex)) {
                        // LEOS-4392 If old and new contents are same check if structure elements are added/moved/transformed in
                        // intermediate version but reverted in new version for three way diff.
                        compareRevertedChanges(context);
                        intermediateContentChildIndex++;
                    } else { //No more children in intermediate check for remaining child elements in new/old versions
                        oldContentChildIndex++;
                        newContentChildIndex++;
                    }
                } else {
                    // element did not changed relative position so check if it's content is changed and should be compared
                    compareElementContents(context);
                    oldContentChildIndex++;
                    newContentChildIndex++;
                    intermediateContentChildIndex++;
                }
            } else if (context.getIndexOfNewElementInOldContent() < 0 && context.getIndexOfOldElementInNewContent() < 0) {
                // oldElement was completely replaced with newElement
                boolean newContentIncremented = false;
                int ignoredElementIndex = getIndexOfIgnoredElementInNewContent(context);
                if(shouldAppendAddedElement(oldContentChildIndex, newContentChildIndex, ignoredElementIndex)) {
                    appendAddedElementContent(context);
                    newContentChildIndex++;
                    newContentIncremented = true;
                } else {
                    appendRemovedElementContentIfRequired(context);
                    oldContentChildIndex++;
                }
                if((shouldIncrementIntermediateIndex(context) && newContentIncremented)) {
                    intermediateContentChildIndex++;
                }
            } else if (context.getIndexOfNewElementInOldContent() >= oldContentChildIndex && context.getIndexOfOldElementInNewContent() > newContentChildIndex) {
                // newElement appears to be moved backward to newContentChildIndex and oldElement appears to be moved forward from oldContentChildIndex
                // at the same time
                // so display the element that was moved more positions because it's more likely to be the action the user actually made
                if ((context.getIndexOfNewElementInOldContent() - oldContentChildIndex > context.getIndexOfOldElementInNewContent() - newContentChildIndex)){
                    // newElement was moved backward to newContentChildIndex more positions than oldElement was moved forward from oldContentChildIndex
                    // or the newElement should not be compared with the oldElement
                    // so display the added newElement in the new location for now
                    boolean shouldIncrementIntermediateIndex = shouldIncrementIntermediateIndex(context);
                    appendAddedElementContent(context);
                    newContentChildIndex++;
                    if(shouldIncrementIntermediateIndex) {
                        intermediateContentChildIndex = incrementIntermediateIndexIfRequired(context, context.getNewElement(), intermediateContentChildIndex);
                    }
                } else {
                    // oldElement was moved forward from oldContentChildIndex more or just as many positions as newElement was moved backward to newContentChildIndex
                    // so display the removed oldElement in the original location for now
                    appendRemovedElementContentIfRequired(context);
                    oldContentChildIndex++;
                    intermediateContentChildIndex = incrementIntermediateIndexIfRequired(context, context.getOldElement(), intermediateContentChildIndex);
                }
            } else if (context.getIndexOfNewElementInOldContent() >= 0 && context.getIndexOfNewElementInOldContent() < oldContentChildIndex) {
                // newElement was moved forward to newContentChildIndex and the removed oldElement is already displayed in the original location
                // so display the added newElement in the new location also
                boolean shouldIncrementIntermediateIndex = shouldIncrementIntermediateIndex(context);
                appendAddedElementContent(context);
                newContentChildIndex++;
                if(shouldIncrementIntermediateIndex) {
                    intermediateContentChildIndex = incrementIntermediateIndexIfRequired(context, context.getNewElement(), intermediateContentChildIndex);
                }
            } else if (context.getIndexOfOldElementInNewContent() >= 0 && context.getIndexOfOldElementInNewContent() < newContentChildIndex) {
                // oldElement was moved backward from oldContentChildIndex and the added newElement is already displayed in the new location
                // so display the removed oldElement in the original location also
                appendRemovedElementContentIfRequired(context);
                oldContentChildIndex++;
                intermediateContentChildIndex = incrementIntermediateIndexIfRequired(context, context.getOldElement(), intermediateContentChildIndex);
            } else if (context.getIndexOfNewElementInOldContent() < 0) {
                // newElement was added or moved so display the added element
                boolean shouldIncrementIntermediateIndex = shouldIncrementIntermediateIndex(context);
                appendAddedElementContent(context);
                newContentChildIndex++;
                if(shouldIncrementIntermediateIndex) {
                    intermediateContentChildIndex = incrementIntermediateIndexIfRequired(context, context.getNewElement(), intermediateContentChildIndex);
                }
            } else {
                // oldElement was deleted or moved so only display the removed element
                appendRemovedElementContentIfRequired(context);
                oldContentChildIndex++;
                intermediateContentChildIndex = incrementIntermediateIndexIfRequired(context, context.getOldElement(), intermediateContentChildIndex);
            }
        }

        if (context.getOldContentRoot() != null && oldContentChildIndex < context.getOldContentRoot().getChildren().size()) {
            // there are still children in the old root that have not been processed
            // it means they were all moved backward or under a different parent or deleted
            // so display the removed children
            for (int i = oldContentChildIndex; i < context.getOldContentRoot().getChildren().size(); i++) {
                Element oldElementChild = context.getOldContentRoot().getChildren().get(i);
                context.setOldElement(oldElementChild);
                ContentComparatorContext newContext = context;

                if (context.getThreeWayDiff()) {
                    Element intermediateElementChild = context.getIntermediateElement();
                    if (isElementIndexLessThanRootChildren(context.getIntermediateContentRoot(), i)) {
                        intermediateElementChild = context.getIntermediateContentRoot().getChildren().get(i);
                        newContext = new ContentComparatorContext.Builder(context)
                                .withIntermediateElement(intermediateElementChild)
                                .build();
                    }
                }

                if(!shouldIgnoreElement(oldElementChild)) {
                    appendRemovedElementContentIfRequired(newContext);
                }
            }
        } else if (newContentChildIndex < context.getNewContentRoot().getChildren().size()) {
            // there are still children in the new root that have not been processed
            // it means they were all moved forward or from a different parent or added
            // so display the added children
            int newContentIndexForChildren = newContentChildIndex;
            int intermediateContentIndexForChildren = intermediateContentChildIndex;
            while ((isElementIndexLessThanRootChildren(context.getNewContentRoot(), newContentIndexForChildren))) {
                Element newElementChild = context.getNewContentRoot().getChildren().get(newContentIndexForChildren);
                if(context.getThreeWayDiff() && isElementIndexLessThanRootChildren(context.getIntermediateContentRoot(), intermediateContentIndexForChildren)) {
                    Element intermediateElementChild = context.getIntermediateContentRoot().getChildren().get(intermediateContentIndexForChildren);
                    context.setIntermediateElement(intermediateElementChild);
                    //there are children added in intermediate and kept in new content as well.If any children
                    //deleted in the new content then display the removed content in three way diff as deleted.
                    if(intermediateElementChild != null && !newElementChild.getTagId().equalsIgnoreCase(intermediateElementChild.getTagId())
                            && !context.getNewContentElements().containsKey(intermediateElementChild.getTagId())) {
                        appendRemovedContent(new ContentComparatorContext.Builder(context)
                                .withOldElement(intermediateElementChild)
                                .withOldContentNode(context.getIntermediateContentNode())
                                .build());
                        intermediateContentIndexForChildren++;
                        continue; //skip to next iteration till deleted content is fully displayed
                    }
                }
                if(!shouldIgnoreElement(newElementChild)) {
                    appendAddedElementContent(context.setIndexOfOldElementInNewContent(newContentIndexForChildren).setNewElement(newElementChild));
                }
                newContentIndexForChildren++;
                intermediateContentIndexForChildren = incrementIntermediateIndexIfRequired(context, newElementChild, intermediateContentIndexForChildren);

            }
            if(context.getThreeWayDiff() && isElementIndexLessThanRootChildren(context.getIntermediateContentRoot(), intermediateContentIndexForChildren)) {
                appendIntermediateRemovedElement(context, intermediateContentIndexForChildren);
            }
        } else if (context.getThreeWayDiff() && isElementIndexLessThanRootChildren(context.getIntermediateContentRoot(), intermediateContentChildIndex)) {
            appendIntermediateRemovedElement(context, intermediateContentChildIndex);
        }
    }

    // There are still children remaining in the intermediate but not present in old and new content
    // it means that new element is added in intermediate and removed in current so it should be shown as deleted in comparison
    private void appendIntermediateRemovedElement(ContentComparatorContext context, int intermediateContentIndexForChildren) {
        for (int i = intermediateContentIndexForChildren; i < context.getIntermediateContentRoot().getChildren().size(); i++) {
            Element intermediateElementChild = context.getIntermediateContentRoot().getChildren().get(i);
            if (!containsNotDeletedElementsInOtherContext(context.getNewContentElements(), intermediateElementChild)
                    && isElementRemovedInOtherContext(context.getNewContentElements(), intermediateElementChild)) {
                appendRemovedContent(new ContentComparatorContext.Builder(context)
                        .withOldElement(intermediateElementChild)
                        .withOldContentNode(context.getIntermediateContentNode())
                        .build());
            }
        }
    }

    private boolean isNewAddedElement(ContentComparatorContext context, int oldContentChildIndex, int newContentChildIndex, int ignoredElementIndex) {
        return (isAddedElement(context.getNewElement().getNode())
                && ignoredElementIndex > oldContentChildIndex && ignoredElementIndex > newContentChildIndex);
    }

    private boolean shouldAppendAddedElement(int oldContentChildIndex, int newContentChildIndex, int ignoredElementIndex) {
        return (ignoredElementIndex > oldContentChildIndex && ignoredElementIndex > newContentChildIndex);
    }

    protected final void compareElementContents(ContentComparatorContext context) {
        Node node = getNodeFromElement(context.getNewElement());
        if ((isElementContentEqual(context)) || (context.getIgnoreRenumbering() && !isIndentedRenumbering(context.getOldElement(), context.getNewElement()) && shouldIgnoreRenumbering(context.getNewElement()))) {
            if (Boolean.TRUE.equals(context.getThreeWayDiff())) {
                node = buildNodeForAddedElement(context.getNewElement(), context.getIntermediateElement(), context);
            } else if (!isElementContentEqual(context) || context.getStartTagAttrName() != null) {
                XercesUtils.insertOrUpdateAttributeValue(node, context.getStartTagAttrName(), context.getStartTagAttrValue());
            }
            addToResultNode(context, node);
        } else if (!shouldIgnoreElement(context.getOldElement()) && (!context.getIgnoreElements() || !shouldIgnoreElement(context.getNewElement()))) {
            //add the start tag
            if (isThreeWayDiffEnabled(context)) {
                if (isElementContentEqual(context)) {
                    node = buildNode(context.getNewElement());
                } else if (!shouldIgnoreElement(context.getNewElement()) && (!shouldIgnoreElement(context.getIntermediateElement()) ||
                        shouldIgnoreElement(context.getIntermediateElement()))) { // build start tag for moved/added element with added styles
                    node = buildNodeForAddedElement(context);
                } else if (shouldIgnoreElement(context.getNewElement())) {
                    node = buildNodeForRemovedElement(context.getNewElement(), context, context.getIntermediateContentElements());
                } else if (isActionRoot(node) || (isListIntroAndFirstSubpoint(context.getNewElement()) && isActionRoot(node.getParentNode().getParentNode()))) {
                    node = buildNodeForAddedElement(context);
                } else if (context.getOldElement() == null && !shouldIgnoreElement(context.getNewElement()) && !shouldIgnoreElement(context.getIntermediateElement())) { //build start tag for added element in intermediate
                    node = buildNodeForAddedElement(context);
                } else if (context.getNewElement() != null && context.getIntermediateElement() == null && context.getOldElement() == null) {
                    node = buildNode(context.getNewElement(), context.getAttrName(), context.getAddedIntermediateValue());
                } else {
                    node = buildNode(context.getNewElement()); //build tag for children without styles
                }
            } else {
                // Indented elements should not be marked as added
                if (!isElementIndentedInOtherContext(context.getOldContentElements(), context.getNewElement())) {
                    node = buildNode(context.getNewElement(), context.getStartTagAttrName(), context.getStartTagAttrValue());
                } else {
                    node = buildNode(context.getNewElement()); //build tag for children without styles
                }
            }

            context.resetStartTagAttribute();

            if (context.getNewElement().getTagName().equalsIgnoreCase(NUM) && shouldIgnoreElement(context.getNewElement())) {
                node.setTextContent(getRemovedNumContent(context));
                addToResultNode(context, node);
            } else if ((context.getNewElement() != null && context.getNewElement().hasTextChild()) || (context.getOldElement() != null && context.getOldElement().hasTextChild())) {
                String oldContent = XercesUtils.getContentNodeAsXmlFragment(getNodeFromElement(context.getOldElement()));
                String newContent = XercesUtils.getContentNodeAsXmlFragment(getNodeFromElement(context.getNewElement()));
                String intermediateContent = null;
                if (isThreeWayDiffEnabled(context) && context.getIntermediateElement().hasTextChild()) {
                    intermediateContent = XercesUtils.getContentNodeAsXmlFragment(context.getIntermediateElement().getNode());
                }
                String result;
                try {
                    result = textComparator.compareTextNodeContents(oldContent, newContent, intermediateContent, context);
                    result = correctFormulasEscaping(result, context);
                } catch (Exception e) {
                    LOG.error("Failure during text comparison. Exception thrown from text diffing library ", e);
                    result = messageHelper.getMessage("leos.version.compare.error.message");
                }
                result = "<fake xmlns:leos=\"urn:eu:europa:ec:leos\">" + result + FAKE;
                Node comparedContentNode = XercesUtils.createNodeFromXmlFragment(node.getOwnerDocument(), result.getBytes(UTF_8));
                node.setTextContent(EMPTY_STRING);
                node = XercesUtils.copyContent(comparedContentNode, node);
                addToResultNode(context, node);
            } else {
                node = XercesUtils.importNodeInDocument(context.getResultNode().getOwnerDocument(), node);
                node.setTextContent(EMPTY_STRING);
                ContentComparatorContext newContext = new ContentComparatorContext.Builder(context)
                        .withOldContentRoot(context.getOldElement())
                        .withNewContentRoot(context.getNewElement())
                        .withIntermediateContentRoot(context.getIntermediateElement())
                        .withResultNode(node)
                        .build();
                addToResultNode(context, node);
                computeDifferencesAtNodeLevel(newContext);
            }
        } else if (shouldDisplayRemovedContent(context.getIndexOfOldElementInNewContent())) {
            //element removed in the new version
            appendRemovedElementContent(context);
        }
    }

    private String correctFormulasEscaping(String result, ContentComparatorContext context) {
        // Detect when the diff result contains a formula to avoid escaping of special characters - LEOS-6058
        int inlineFormulaIndex = result.indexOf(NAME_MATH_TEX);
        boolean resultIsFormula = (context.getNewElement() != null && context.getNewElement().getTagName().equalsIgnoreCase("inline") &&
                context.getNewElement().getNode().getAttributes() != null &&
                context.getNewElement().getNode().getAttributes().getNamedItem("name") != null &&
                context.getNewElement().getNode().getAttributes().getNamedItem("name").getNodeValue().equalsIgnoreCase("mathTex"));
        if (resultIsFormula) {
            result = result.replace("\\\\\\\\", "\\\\");
        } else if (inlineFormulaIndex > 0) {
            while (inlineFormulaIndex > 0) {
                int inlineFormulaStart = result.indexOf(">", inlineFormulaIndex) + 1;
                int inlineFormulaEnd = result.indexOf("</inline", result.indexOf(NAME_MATH_TEX));
                String formula = result.substring(inlineFormulaStart, inlineFormulaEnd);
                formula = formula.replace("\\\\\\\\", "\\\\");
                result = result.substring(0, inlineFormulaStart) + formula + result.substring(inlineFormulaEnd);
                inlineFormulaIndex = result.indexOf(NAME_MATH_TEX, inlineFormulaEnd);
            }
        }
        return result;
    }

    private Node getNodeFromElement(Element element) {
        Node node = null;
        if (element != null) {
            node = element.getNode();
        }
        return node;
    }

    private boolean isThreeWayDiffEnabled(ContentComparatorContext context) {
        return context.getThreeWayDiff() && context.getIntermediateElement() != null;
    }

    private boolean shouldIncrementIntermediateIndex(ContentComparatorContext context) {
        boolean shouldIncrementIndex;
        if (isThreeWayDiffEnabled(context)) {
            if (context.getOldElement().getTagId().equalsIgnoreCase(context.getIntermediateElement().getTagId()) ||
                    !context.getNewElement().getTagId().equalsIgnoreCase(context.getIntermediateElement().getTagId())) {
                shouldIncrementIndex = false;
            } else {
                shouldIncrementIndex = true;
            }
        } else {
            shouldIncrementIndex = false;
        }
        return shouldIncrementIndex;
    }

    private int incrementIntermediateIndexIfRequired(ContentComparatorContext context, Element element, int intermediateContentChildIndex) {
        if (isThreeWayDiffEnabled(context) &&
                element.getTagId().equalsIgnoreCase(context.getIntermediateElement().getTagId()) || shouldIgnoreElement(context.getIntermediateElement())) {
            intermediateContentChildIndex++;
        }
        return intermediateContentChildIndex;
    }

    private void compareRevertedChanges(ContentComparatorContext context) {
        //LEOS-4392 If structure is different in intermediate, update context by setting old = intermediate
        //and compare with new version like two version diff
        ContentComparatorContext newContext = new ContentComparatorContext.Builder(context)
                .withOldElement(context.getIntermediateElement())
                .withOldContentRoot(context.getIntermediateContentRoot())
                .withOldContentElements(context.getIntermediateContentElements())
                .withOldContentNode(context.getIntermediateContentNode())
                .build();
        appendRemovedElementContentIfRequired(newContext);
        if (shouldAddElement(newContext.getOldElement(), newContext.getNewContentElements())) {
            appendAddedElementContentIfRequired(newContext);
        }
    }

    protected Node buildNode(Element element, String attrName, String attrValue) {
        Node node = buildNode(element);
        // Indented should be considered as added
        if ((attrName != null) && shouldBeMarkedAsSoftAdded(element, attrValue)) {
            XercesUtils.insertOrUpdateAttributeValue(node, attrName, attrValue);
        }
        return node;
    }

    protected Node buildNode(Element element) {
        Node node = element.getNode();
        if (shouldIgnoreElement(element)) {
            // add read-only attributes
            addReadOnlyAttributes(node);
        }
        return node;
    }

    protected void addReadOnlyAttributes(Node node) {
        XercesUtils.insertOrUpdateAttributeValue(node, LEOS_DELETABLE_ATTR, Boolean.FALSE.toString());
        XercesUtils.insertOrUpdateAttributeValue(node, LEOS_EDITABLE_ATTR, Boolean.FALSE.toString());
    }

    protected final void appendRemovedElementContentIfRequired(ContentComparatorContext context) {
        if (shouldIgnoreElement(context.getNewContentRoot()) || isElementInItsOriginalPosition(context.getNewContentRoot())) {
            appendRemovedElementContent(context);
        } else {
            appendRemovedContent(context);
        }
    }

    protected final void appendAddedElementContentIfRequired(ContentComparatorContext context) {
        appendAddedElementContent(context);
    }

    protected final boolean isElementRemovedFromContent(int indexOfOldElementInNewContent) {
        return indexOfOldElementInNewContent == -1;
    }

    protected boolean isActionRoot(Node node) {
        return XercesUtils.containsAttributeWithValue(node, LEOS_SOFT_ACTION_ROOT_ATTR, Boolean.TRUE.toString());
    }

    protected boolean shouldIgnoreRenumbering(Element element) {
        return NUM.equals(element.getTagName())
                && (isSoftAction(element.getParent().getNode(), SoftActionType.MOVE_FROM)
                || isSoftAction(element.getParent().getNode(), SoftActionType.ADD));
    }

    protected boolean isElementInItsOriginalPosition(Element element) {
        if (element != null &&
                (isSoftAction(element.getNode(), SoftActionType.ADD)
                        || isSoftAction(element.getNode(), SoftActionType.TRANSFORM)
                        || isSoftAction(element.getNode(), SoftActionType.MOVE_FROM))) {
            return false;
        } else if (element != null && isListIntroAndFirstSubpoint(element)) {
            return (!isSoftAction(element.getParent().getParent().getNode(), SoftActionType.ADD)
                    && !isSoftAction(element.getParent().getParent().getNode(), SoftActionType.TRANSFORM)
                    && !isSoftAction(element.getParent().getParent().getNode(), SoftActionType.MOVE_FROM));
        }
        return true;
    }

    protected boolean isElementMovedOrTransformed(Element element) {
        return isSoftAction(element.getNode(), SoftActionType.MOVE_FROM) || isSoftAction(element.getNode(), SoftActionType.TRANSFORM);
    }

    protected boolean shouldIgnoreElement(Element element) {
        return element != null && element.getTagId().contains("eeaRelevance");
    }

    protected Node getChangedElementContent(Node contentNode, Element element, String attrName, String attrValue) {
        Node node = null;
        if (!shouldIgnoreElement(element)) {
            node = XercesUtils.getElementById(contentNode, element.getTagId());
            if (node == null) {
                //LEOS-5691:If getElementById returns null, look for element by Name (Only case with metadata elements)
                node = XercesUtils.getFirstElementByName(contentNode, element.getTagName());
            }
            // Lists should not be marked as added
            if (attrName != null && attrValue != null && !isList(element)) {
                XercesUtils.insertOrUpdateAttributeValue(node, attrName, attrValue);
            }
        }
        return node;
    }

    protected boolean containsSoftDeleteElement(Element element, Map<String, Element> contentElements) {
        return element != null && contentElements.containsKey(SOFT_DELETE_PLACEHOLDER_ID_PREFIX + element.getTagId());
    }

    protected boolean containsSoftMoveToTransformedElement(Map<String, Element> contentElements, Element element) {
        return element != null && (contentElements.containsKey(SOFT_MOVE_PLACEHOLDER_ID_PREFIX + SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX + element.getParent().getTagId())
                && contentElements.containsKey(SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX + element.getParent().getTagId())
                && !shouldIgnoreElement(contentElements.get(SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX + element.getParent().getTagId())));
    }

    protected boolean containsSoftTransformedElement(Map<String, Element> contentElements, Element element) {
        return element != null && element.getTagId().contains(SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX) &&
                contentElements.containsKey(element.getTagId().replace(SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX, EMPTY_STRING));

    }

    protected boolean containsSoftMoveToElement(Map<String, Element> contentElements, Element element) {
        return element != null && (contentElements.containsKey(SOFT_MOVE_PLACEHOLDER_ID_PREFIX + element.getTagId())
                && contentElements.containsKey(element.getTagId()) && !shouldIgnoreElement(contentElements.get(element.getTagId())));
    }

    protected boolean isAddedElement(Node node) {
        if (node != null) {
            String attrValue = XercesUtils.getAttributeValue(node, XMLID);
            return attrValue == null;
        }
        return false;
    }

    protected int getIndexOfIgnoredElementInNewContent(ContentComparatorContext context) {
        Element element = context.getNewContentElements().get(context.getOldElement().getTagId());
        return element != null ? context.getNewContentRoot().getChildren().indexOf(element) : -1;
    }

    protected final int getBestMatchInList(List<Element> childElements, Element element) {
        if (shouldIgnoreElement(element)) {
            return -2;
        } else if (element == null) {
            return -1;
        }
        int foundPosition = -1;
        int[] rank = new int[childElements.size()];
        for (int iCount = 0; iCount < childElements.size(); iCount++) {
            Element listElement = childElements.get(iCount);

            if (listElement.getTagId() != null && element.getTagId() != null
                    && listElement.getTagId().equals(element.getTagId())) {
                rank[iCount] = 1000;
                break;
            } else if ((listElement.getTagId() == null && element.getTagId() == null)
                    && listElement.getTagName().equals(element.getTagName())) {//only try to find match if tagID is not present

                // compute node distance
                int maxDistance = 100;
                int distanceWeight = maxDistance / 5; //after distance of 5 nodes it is discarded
                int nodeDistance = Math.abs(listElement.getNodeIndex() - element.getNodeIndex());
                nodeDistance = Math.min(nodeDistance * distanceWeight, maxDistance); // 0...maxDistance

                // compute node similarity
                int similarityWeight = 2;
                int similarity = (int) (100 * listElement.contentSimilarity(element)); //0...100
                similarity = similarity * similarityWeight;

                // compute node rank
                rank[iCount] = (maxDistance - nodeDistance)  //distance 0=100, 1=80,2=60,..5=0
                        + similarity;
            } else {
                rank[iCount] = 0;
            }
        }

        int bestRank = 0;
        for (int iCount = 0; iCount < rank.length; iCount++) {
            if (bestRank < rank[iCount]) {
                foundPosition = iCount;
                bestRank = rank[iCount];
            }
        }
        return bestRank > 0 ? foundPosition : -1;
    }

    protected String getRemovedNumContent(ContentComparatorContext context) {
        return (context.getOldElement().getNode()).getTextContent();
    }

    protected Node getNonIgnoredChangedElementContent(Node contentNode, Element element, String attrName, String attrValue) {
        return getChangedElementContent(contentNode, element, attrName, attrValue);
    }

    protected boolean isElementWrapped(ContentComparatorContext context) {
        //e.g. to check if the <content> is wrapped by <subparagraph> or <alinea> in case of outdent/indent
        if (CollectionUtils.isNotEmpty(context.getNewElement().getChildren())) {
            return context.getOldElement() != null && context.getOldElement().equals(context.getNewElement().getChildren().get(0));
        }
        return false;
    }

    protected boolean isElementUnWrapped(ContentComparatorContext context) {
        //e.g. to check if the <alinea> or <subparagraph> is removed in case of outdent/indent
        if (context.getOldElement().getChildren() != null && !context.getOldElement().getChildren().isEmpty()) {
            return context.getNewElement().equals(context.getOldElement().getChildren().get(0));
        }
        return false;
    }

    private boolean isIntermediateElementUnWrapped(ContentComparatorContext context) {
        //e.g. to check if the <alinea> or <subparagraph> is removed in case of outdent/indent
        if (CollectionUtils.isNotEmpty(context.getIntermediateElement().getChildren())) {
            return context.getNewElement().equals(context.getIntermediateElement().getChildren().get(0));
        }
        return false;
    }

    private boolean setupCompareElements(ContentComparatorContext context, boolean enableFakeEncapsulation) {
        // Cleaning versions with track changes
        byte[] oldVersion = xmlContentProcessor.cleanSoftActionsAndRemoveMiscAttributes(context.getComparedVersions()[0].getBytes(UTF_8));
        oldVersion = xmlContentProcessor.cleanTrackChanges(oldVersion);
        byte[] newVersion = xmlContentProcessor.cleanSoftActionsAndRemoveMiscAttributes(context.getComparedVersions()[1].getBytes(UTF_8));
        newVersion = xmlContentProcessor.cleanTrackChanges(newVersion);
        if (Boolean.TRUE.equals(context.getThreeWayDiff())) {
            byte[] intermediateVersion = xmlContentProcessor.cleanSoftActionsAndRemoveMiscAttributes(context.getComparedVersions()[2].getBytes(UTF_8));
            intermediateVersion = xmlContentProcessor.cleanTrackChanges(intermediateVersion);
            context.resetVersionsToCompare(new String[] {new String(oldVersion, UTF_8), new String(newVersion, UTF_8), new String(intermediateVersion, UTF_8)});
        } else {
            context.resetVersionsToCompare(new String[] {new String(oldVersion, UTF_8), new String(newVersion, UTF_8)});
        }
        // If enabled, encapsulate the xml content in a fake parent tag so Xerces can process the content
        final String oldXml = enableFakeEncapsulation ? "<fake>" + context.getComparedVersions()[0] + FAKE : context.getComparedVersions()[0];
        final String newXml = enableFakeEncapsulation ? "<fake>" + context.getComparedVersions()[1] + FAKE : context.getComparedVersions()[1];
        boolean usesFakeEncapsulation = false;
        Node oldNode = XercesUtils.createXercesDocument(oldXml.getBytes(UTF_8), false).getDocumentElement();
        Node newNode = XercesUtils.createXercesDocument(newXml.getBytes(UTF_8), false).getDocumentElement();

        XercesUtils.addLeosNamespace(oldNode);
        XercesUtils.addLeosNamespace(newNode);

        if (enableFakeEncapsulation && XercesUtils.countChildren(oldNode, Collections.emptyList()) == 1 && XercesUtils.countChildren(newNode, Collections.emptyList()) == 1) {
            oldNode = XercesUtils.createXercesDocument(context.getComparedVersions()[0].getBytes(UTF_8), false).getDocumentElement();
            newNode = XercesUtils.createXercesDocument(context.getComparedVersions()[1].getBytes(UTF_8), false).getDocumentElement();
            XercesUtils.addLeosNamespace(oldNode);
            XercesUtils.addLeosNamespace(newNode);
        } else {
            usesFakeEncapsulation = enableFakeEncapsulation;
        }

        resetResultNode(context, newNode);
        context.setOldContentElements(new HashMap<>());
        context.setNewContentElements(new HashMap<>());

        final Element oldElement = buildElement(oldNode, new HashMap<>(), context.getOldContentElements());
        final Element newElement = buildElement(newNode, new HashMap<>(), context.getNewContentElements());

        context.setOldContentNode(oldNode)
                .setNewContentNode(newNode)
                .setOldContentRoot(oldElement)
                .setNewContentRoot(newElement);

        if (Boolean.TRUE.equals(context.getThreeWayDiff())) {
            final String intermediateXml = context.getComparedVersions()[2];
            final Node intermediateNode = XercesUtils.createXercesDocument(intermediateXml.getBytes(UTF_8), false).getDocumentElement();

            context.setIntermediateContentElements(new HashMap<>());
            final Element intermediateElement = buildElement(intermediateNode, new HashMap<>(), context.getIntermediateContentElements());

            context.setIntermediateContentNode(intermediateNode)
                    .setIntermediateContentRoot(intermediateElement);
        }
        return usesFakeEncapsulation;
    }

    private boolean isList(Element element) {
        return element != null && element.getTagName().equals(LIST);
    }

    protected boolean shouldAddElement(Element element, Map<String, Element> contentElements) {
        return !contentElements.containsKey(element.getTagId());
    }

    protected void appendAddedElementContent(ContentComparatorContext context) {
        appendAddedElement(context);
    }

    private void appendAddedElement(ContentComparatorContext context) {
        String newElementTagId = context.getNewElement().getTagId();
        if (Boolean.TRUE.equals(context.getDisplayRemovedContentAsReadOnly()) && !shouldIgnoreElement(context.getNewElement())) {
            if (newElementTagId != null) {
                if (context.getOldContentElements().containsKey(newElementTagId.replace(
                        SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX, EMPTY_STRING))) {
                    //append the soft movedFrom element content compared to the original content and ignore its renumbering
                    Element transformedElementInOldContent = context.getOldContentElements().get(context.getNewElement().
                            getTagId().replace(SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX, EMPTY_STRING));
                    compareElementContents(new ContentComparatorContext.Builder(context)
                            .withOldElement(transformedElementInOldContent)
                            .withDisplayRemovedContentAsReadOnly(Boolean.TRUE)
                            .withIgnoreElements(Boolean.TRUE)
                            .withIgnoreRenumbering(Boolean.TRUE)
                            .withStartTagAttrName(context.getAttrName())
                            .withStartTagAttrValue(context.getAddedValue())
                            .build());
                } else {
                    compareElementContents(new ContentComparatorContext.Builder(context)
                            .withIndexOfOldElementInNewContent(-1)
                            .withOldElement(null)
                            .withDisplayRemovedContentAsReadOnly(Boolean.TRUE)
                            .withIgnoreElements(Boolean.TRUE)
                            .withIgnoreRenumbering(Boolean.TRUE)
                            .withStartTagAttrName(context.getAttrName())
                            .withStartTagAttrValue(context.getAddedValue())
                            .build());
                }
            } else {
                Node node = getChangedElementContent(context.getNewContentNode(), context.getNewElement(), context.getAttrName(), context.getAddedValue());
                addToResultNode(context, node);
            }
        } else {
            Node node = getNonIgnoredChangedElementContent(context.getNewContentNode(), context.getNewElement(), context.getAttrName(), context.getAddedValue());
            addToResultNode(context, node);
        }
    }

    private String getStartTagValueForAddedElementFromAncestor(Element element, ContentComparatorContext context) {
        String attrValue;
        if (Boolean.TRUE.equals(context.getThreeWayDiff())) {
            Element ancestor = getFirstAncestorWithId(element);
            if (ancestor != null && context.getIntermediateContentElements() != null
                    && !context.getIntermediateContentElements().containsKey(ancestor.getTagId().replace(SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX, EMPTY_STRING))) {
                attrValue = context.getAddedIntermediateValue();
            } else {
                attrValue = context.getAddedOriginalValue();
            }
        } else {
            attrValue = context.getAddedValue();
        }
        return attrValue;
    }

    private Element getFirstAncestorWithId(Element element) {
        Element parent = element;
        while (parent != null && parent.getTagId() == null) {
            parent = parent.getParent();
        }
        return parent;
    }

    private ContentComparatorContext findIntermediateElement(ContentComparatorContext context) {
        Element intermediateElement = context.getIntermediateElement();
        Node intermediateNode = context.getIntermediateContentNode();
        //element is soft deleted or moved in intermediate, and it's ID was prepended with SOFT_DELETE_PLACEHOLDER_ID_PREFIX or SOFT_MOVE_PLACEHOLDER_ID_PREFIX
        if (intermediateElement == null) {
            intermediateElement = context.getOldElement();
            intermediateNode = context.getOldContentNode();
        } else if (!context.getIntermediateElement().getTagId().equals(context.getOldElement().getTagId()) &&
                context.getIntermediateContentElements().containsKey(context.getOldElement().getTagId())) {
            intermediateElement = context.getIntermediateContentElements().get(context.getOldElement().getTagId());
        }
        return new ContentComparatorContext.Builder(context)
                .withIntermediateElement(intermediateElement)
                .withIntermediateContentNode(intermediateNode)
                .build();
    }

    private String getStartTagValueForRemovedElementFromAncestor(Element element, ContentComparatorContext context) {
        String attrValue;
        if (Boolean.TRUE.equals(context.getThreeWayDiff())) {
            Element ancestor = getFirstAncestorWithId(element);
            if (ancestor != null && context.getIntermediateContentElements() != null
                    && context.getIntermediateContentElements().containsKey(ancestor.getTagId())) {
                attrValue = context.getRemovedIntermediateValue();
            } else {
                attrValue = context.getRemovedOriginalValue();
            }
        } else {
            attrValue = context.getRemovedValue();
        }
        return attrValue;
    }

    // Checks that old list content still exists in new content
    private boolean emptyListInOldContext(ContentComparatorContext context) {
        boolean isEmptyList = true;
        if (!context.getOldElement().getTagName().equals(LIST)) {
            isEmptyList = false;
        } else if (context.getNewContentElements().containsKey(context.getOldElement().getTagId())
                || context.getNewContentElements().containsKey(SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX + context.getOldElement().getTagId())) {
            isEmptyList = false;
        } else {
            for (Element child : context.getOldElement().getChildren()) {
                if (!context.getNewContentElements().containsKey(child.getTagId())
                        && !context.getNewContentElements().containsKey(SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX + child.getTagId())) {
                    isEmptyList = false;
                    break;
                }
            }
        }
        return isEmptyList;
    }

    private boolean isRemovedNumInUnumbered(ContentComparatorContext context) {
        return ((isElementIndented(context.getNewContentRoot())
                || context.getNewContentRoot().getTagName().equals(SUBPARAGRAPH))
                && context.getOldElement().getTagName().equals(NUM));
    }


    protected void appendRemovedElementContent(ContentComparatorContext context) {
        if (context.getOldElement() == null || isRemovedSubparagraphPartOfIndentedFirstElement(context.getOldElement(),
                context.getNewContentElements())) {
            return;
        }
        appendRemovedContent(context);
    }

    private void appendChangedElement(ContentComparatorContext context, String oldElementCurrentId) {
        Node node = getChangedElementContent(context.getOldContentNode(), context.getOldElement(), context.getAttrName(),
                getStartTagValueForRemovedElementFromAncestor(context.getOldElement(), context));
        if(oldElementCurrentId != null) {
            XercesUtils.insertOrUpdateAttributeValue(node, ID, SOFT_MOVE_PLACEHOLDER_ID_PREFIX + oldElementCurrentId);
        }
        addReadOnlyAttributes(node);
        addToResultNode(context, node);
    }

    private void appendDeletedElement(ContentComparatorContext context) {
        Element softDeletedNewElement = context.getNewContentElements().get(SOFT_DELETE_PLACEHOLDER_ID_PREFIX + context.getOldElement().getTagId());
        Node node = softDeletedNewElement.getNode();
        String attrName = context.getAttrName();
        String attrValue = getStartTagValueForRemovedElement(softDeletedNewElement, context);
        if (attrName != null && attrValue != null) {
            XercesUtils.addAttribute(node, attrName, attrValue);
        }
        addReadOnlyAttributes(node);
        addToResultNode(context, node);
    }

    protected void appendRemovedContent(ContentComparatorContext context) {
        String oldElementCurrentId = getId(context.getOldElement().getNode());
        appendChangedElement(context, oldElementCurrentId != null ? oldElementCurrentId : null);
    }

    private Element getIntroFromNextListWithRemovedIntroInOtherContext(Map<String, Element> otherContentElements, Element oldElement,
                                                                       Element newElement) {
        if (oldElement!=null && newElement!=null && newElement.getParent().getTagName().equals(LIST)
                && oldElement.getParent().equals(newElement.getParent())
                && isElementIndented(oldElement)) {
            // Get next sibling of current list
            int indexOfList = oldElement.getParent().getParent().getChildren().indexOf(oldElement.getParent());
            if (indexOfList < oldElement.getParent().getParent().getChildren().size() - 1) {
                Element nextSiblingList = oldElement.getParent().getParent().getChildren().get(indexOfList+1);
                // Checks that this is a list and removed in other context
                if (nextSiblingList.getTagName().equals(LIST)
                        && isElementRemovedInOtherContext(otherContentElements, nextSiblingList)
                        && !nextSiblingList.getChildren().isEmpty()) {
                    Element firstElementOfList = nextSiblingList.getChildren().get(0);
                    if (firstElementOfList.getTagName().equals(SUBPARAGRAPH)
                            && isElementRemovedInOtherContext(otherContentElements, firstElementOfList)) {
                        return firstElementOfList;
                    }
                }
            }
        }
        return null;
    }

    protected void manageNextListWithRemovedIntro(ContentComparatorContext context, Element newElementChild) {
        Element introRemoved = getIntroFromNextListWithRemovedIntroInOtherContext(context.getNewContentElements(), context.getOldElement(), newElementChild);
        if (introRemoved != null) {
            Node node = getChangedElementContent(context.getOldContentNode(), introRemoved, context.getAttrName(),
                    getStartTagValueForRemovedElementFromAncestor(introRemoved, context));
            addReadOnlyAttributes(node);
            addToResultNode(context, node);
        }
    }

    protected Node buildNodeForAddedElement(Element newElement, Element oldElement, ContentComparatorContext context) {
        Node node;
        if (isElementContentEqual(context)) {
            node = buildNode(context.getNewElement(), context.getStartTagAttrName(), context.getStartTagAttrValue());
        } else if (isElementInItsOriginalPosition(oldElement) && !isElementInItsOriginalPosition(newElement)) { //element is moved/deleted in live version
            node = buildNode(context.getNewElement(), context.getStartTagAttrName(), context.getAddedIntermediateValue());
        } else if (!isElementInItsOriginalPosition(oldElement) && !isElementInItsOriginalPosition(newElement)) { //element was already moved/deleted in intermediate
            node = buildNode(context.getNewElement(), context.getStartTagAttrName(), context.getAddedOriginalValue());
        } else {
            node = buildNode(context.getNewElement(), context.getStartTagAttrName(), context.getStartTagAttrValue());
        }
        return node;
    }

    protected Node buildNodeForAddedElement(ContentComparatorContext context) {
        Node node;
        if (isElementInItsOriginalPosition(context.getOldElement()) &&
                isElementInItsOriginalPosition(context.getIntermediateElement()) &&
                !isElementInItsOriginalPosition(context.getNewElement())) { //element is moved/added in live version
            node = buildNode(context.getNewElement(), context.getAttrName(), context.getAddedIntermediateValue());
        } else if (isElementInItsOriginalPosition(context.getOldElement()) &&
                !isElementInItsOriginalPosition(context.getIntermediateElement()) && !isElementInItsOriginalPosition(context.getNewElement())) {
            node = buildNode(context.getNewElement(), context.getAttrName(), context.getAddedOriginalValue());
        } else if (!isElementInItsOriginalPosition(context.getNewElement())
                && !isElementInItsOriginalPosition(context.getIntermediateElement())
                && !isElementInItsOriginalPosition(context.getOldElement())
                && !isElementIndentedInOtherContext(context.getNewContentElements(), context.getIntermediateElement())
                && isElementUnumberedIndentedInOtherContext(context.getOldContentElements(), context.getIntermediateElement())
                && isElementIndentedInOtherContext(context.getOldContentElements(), context.getIntermediateElement())) {
            // Particular case: when numbered element has been indented to unumbered element, display strikethrough number
            // Temporary fix, content of element should NOT be flagged as added
            node = buildNode(context.getNewElement(), context.getAttrName(), context.getAddedIntermediateValue());
        } else {
            node = buildNode(context.getNewElement());
        }
        return node;
    }

    protected Node buildNodeForRemovedElement(Element element, ContentComparatorContext context, Map<String, Element> contentElements) {
        String attrValue;
        if (contentElements != null && contentElements.get(element.getTagId()) == null) {
            attrValue = context.getRemovedIntermediateValue();
        } else {
            attrValue = context.getRemovedOriginalValue();
        }
        return buildNode(element, context.getAttrName(), attrValue);
    }

    protected boolean shouldDisplayRemovedContent(int indexOfOldElementInNewContent) {
        return isElementRemovedFromContent(indexOfOldElementInNewContent);
    }

    @Override
    public String[] twoColumnsCompareContents(ContentComparatorContext context) {
        return new String[]{context.getLeftResultBuilder().toString(), context.getRightResultBuilder().toString()};
    }

    public boolean isIntroFromFirstList(Element element) {
        if (element != null && element.getTagName().equals(SUBPARAGRAPH)) {
            boolean isFirstElement = false;
            int index = element.getParent().getParent().getChildren().indexOf(element.getParent());
            isFirstElement = (index == 0) || (index == 1 && element.getParent().getParent().getChildren().get(0).getTagName().equals(NUM));
            return (isFirstElement
                    && !element.getParent().getParent().getTagName().equals(XmlHelper.LEVEL)
                    && isListIntro(element));
        }
        return false;
    }

    public Element wasIntroOfOtherElement(Element element, Element otherElement) {
        if (element.getTagName().equalsIgnoreCase(XmlHelper.SUBPARAGRAPH)
            && otherElement.getTagName().equalsIgnoreCase(XmlHelper.LIST)) {
                List<Element> children = otherElement.getChildren();
                for (Element child : children) {
                    if (!child.getTagName().equals(SUBPARAGRAPH)) {
                        return null;
                    }
                    if (child.getTagId().equals(element.getTagId())) {
                        return child;
                    }
                }
        }
        return null;
    }

    protected boolean isConvertedAlineaToIntro(Element oldElement, Element newElement) {
        if (oldElement.getTagName().equals(SUBPOINT)) {
            Optional<Element> convertedElement = newElement.getChildren().stream()
                    .filter(e -> e.getTagName().equals(SUBPARAGRAPH))
                    .findFirst();
            if (convertedElement.isPresent()) {
                return convertedElement.get().getTagId().equals(oldElement.getTagId());
            }
        }
        return false;
    }

    protected boolean isConvertedSubparagraphToIntro(Element newElement, Map<String, Element> otherContextElements) {
        if (newElement.getTagName().equals(SUBPARAGRAPH) && newElement.getParent().getTagName().equals(LIST)) {
            Element originalElement = otherContextElements.get(newElement.getTagId());
            if (originalElement != null) {
                return !originalElement.getParent().getTagName().equals(LIST);
            }
        }
        return false;
    }
}
