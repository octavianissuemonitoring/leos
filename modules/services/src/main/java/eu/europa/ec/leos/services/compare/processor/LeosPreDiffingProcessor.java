package eu.europa.ec.leos.services.compare.processor;

import eu.europa.ec.leos.services.support.MergeUtils;
import eu.europa.ec.leos.services.support.XPathCatalog;
import eu.europa.ec.leos.services.support.XercesUtils;
import eu.europa.ec.leos.vo.structure.TocItem;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_ACTION_ATTR;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_ORIGIN_ATTR;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_SOFT_ACTION_ATTR;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_SOFT_MOVED_LABEL_ATTR;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_SOFT_MOVE_FROM;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_TC_DELETE_ACTION;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_TC_DELETE_ELEMENT_NAME;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_TC_INSERT_ACTION;
import static eu.europa.ec.leos.services.support.XmlHelper.LEOS_TC_INSERT_ELEMENT_NAME;
import static eu.europa.ec.leos.services.support.XmlHelper.MOVE_FROM;
import static eu.europa.ec.leos.services.support.XmlHelper.MOVE_TO;
import static eu.europa.ec.leos.services.support.XmlHelper.NUM;

public class LeosPreDiffingProcessor {

    private XPathCatalog xPathCatalog = new XPathCatalog();

    public String adjustTrackChanges(String content, byte[] otherVersionXml, List<TocItem> tocItemsList) {

        Document document = XercesUtils.createXercesDocument(content.getBytes());
        cleanOriginAttribute(document.getDocumentElement());
        NodeList elements = XercesUtils.getElementsByXPath(document, xPathCatalog.getXPathTrackChanges());
        for (int countElements = 0; countElements < elements.getLength(); countElements++) {
            Node element = elements.item(countElements);
            if(XercesUtils.getAttributeValue(element, LEOS_ACTION_ATTR) != null
                    || element.getNodeName().equals(LEOS_TC_INSERT_ELEMENT_NAME) || element.getNodeName().equals(LEOS_TC_DELETE_ELEMENT_NAME)){
                if ((XercesUtils.getAttributeValue(element, LEOS_ACTION_ATTR) != null && XercesUtils.getAttributeValue(element, LEOS_ACTION_ATTR).equals(LEOS_TC_DELETE_ACTION))
                        || element.getNodeName().equals(LEOS_TC_DELETE_ELEMENT_NAME)) {
                    if (XercesUtils.hasAttribute(element, LEOS_SOFT_ACTION_ATTR) && XercesUtils.getAttributeValue(element, LEOS_SOFT_ACTION_ATTR).equals(MOVE_TO)) {
                        element.getParentNode().removeChild(element);
                    } else {
                        if (element.getNodeName().equals(LEOS_TC_DELETE_ELEMENT_NAME) && !element.getParentNode().getNodeName().equals(NUM)) {
                            // Checks if "del" tag is part of entire inserted point, paragraph, ...
                            element = MergeUtils.getRealUpdatedNode(otherVersionXml, element, false, tocItemsList);
                        } else if (!element.getParentNode().getNodeName().equals(NUM)) {
                            element = MergeUtils.checkIfIsInTable(element);
                        }
                        element.getParentNode().removeChild(element);
                    }
                } else if ((XercesUtils.getAttributeValue(element, LEOS_ACTION_ATTR) != null && XercesUtils.getAttributeValue(element, LEOS_ACTION_ATTR).equals(LEOS_TC_INSERT_ACTION))
                        || element.getNodeName().equals(LEOS_TC_INSERT_ELEMENT_NAME)) {
                    if (XercesUtils.hasAttribute(element, LEOS_SOFT_ACTION_ATTR) && XercesUtils.getAttributeValue(element, LEOS_SOFT_ACTION_ATTR).equals(MOVE_FROM)) {
                        XercesUtils.removeTrackChangesAttributes(element);
                        XercesUtils.removeAttribute(element, LEOS_SOFT_ACTION_ATTR);
                        XercesUtils.removeAttribute(element, LEOS_SOFT_MOVE_FROM);
                        XercesUtils.removeAttribute(element, LEOS_SOFT_MOVED_LABEL_ATTR);
                    } else {
                        if (element.getNodeName().equals(LEOS_TC_INSERT_ELEMENT_NAME) && !element.getParentNode().getNodeName().equals(NUM)) {
                            // Checks if "ins" tag is part of table
                            element = MergeUtils.handleAddedTextInTableColumn(element, otherVersionXml);
                            // Checks if "ins" tag is part of entire inserted point, paragraph, ...
                            element = MergeUtils.getRealUpdatedNode(otherVersionXml, element, true, tocItemsList);
                        } else if (element.getParentNode().getNodeName().equals(NUM)) {
                            element = MergeUtils.checkIfIsInTable(element, otherVersionXml);
                        }
                        if (element.getNodeName().equals(LEOS_TC_INSERT_ELEMENT_NAME)) {
                            for (int countChildren = 0; countChildren < element.getChildNodes().getLength(); countChildren++) {
                                Node child = element.getChildNodes().item(countChildren);
                                element.getParentNode().insertBefore(child, element);
                            }
                            element.getParentNode().removeChild(element);
                        } else {
                            XercesUtils.removeTrackChangesAttributes(element);
                        }
                    }
                }
            }
        }

        return new String(XercesUtils.nodeToByteArray(document));

    }

    private void cleanOriginAttribute(Node node) {
        XercesUtils.removeAttribute(node, LEOS_ORIGIN_ATTR);
        List<Node> children = XercesUtils.getChildren(node);
        for (Node child: children) {
            cleanOriginAttribute(child);
        }
    }

}
