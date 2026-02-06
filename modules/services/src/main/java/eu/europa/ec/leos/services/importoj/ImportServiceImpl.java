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
package eu.europa.ec.leos.services.importoj;

import eu.europa.ec.leos.domain.repository.Content;
import eu.europa.ec.leos.domain.repository.document.Bill;
import eu.europa.ec.leos.i18n.MessageHelper;
import eu.europa.ec.leos.integration.ExternalDocumentProvider;
import eu.europa.ec.leos.model.xml.Element;
import eu.europa.ec.leos.services.exception.ImportElementException;
import eu.europa.ec.leos.services.numbering.NumberService;
import eu.europa.ec.leos.services.processor.content.XmlContentProcessor;
import eu.europa.ec.leos.services.structure.lang.DocumentLanguageContext;
import eu.europa.ec.leos.services.support.XPathCatalog;
import eu.europa.ec.leos.services.support.XercesUtils;
import eu.europa.ec.leos.vo.toc.TableOfContentItemVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static eu.europa.ec.leos.services.support.XercesUtils.createNodeFromXmlFragment;
import static eu.europa.ec.leos.services.support.XercesUtils.getAttributeValue;
import static eu.europa.ec.leos.services.support.XercesUtils.nodeToString;
import static eu.europa.ec.leos.services.support.XmlHelper.*;

@Service
public class ImportServiceImpl implements ImportService {

    private static final Logger LOG = LoggerFactory.getLogger(ImportServiceImpl.class);

    private ExternalDocumentProvider externalDocumentProvider;
    private ConversionHelper conversionHelper;
    private XmlContentProcessor xmlContentProcessor;
    private NumberService numberService;
    private XPathCatalog xPathCatalog;
    private DocumentLanguageContext documentLanguageContext;
    private RestTemplate restTemplate;

    @Value("${conval.apikey}")
    private String conValApiKey;

    @Value("${conval.import.url}")
    private String conValImportUrl;

    @Autowired
    public ImportServiceImpl(ExternalDocumentProvider externalDocumentProvider, ConversionHelper conversionHelper,
            XmlContentProcessor xmlContentProcessor, NumberService numberService, XPathCatalog xPathCatalog, DocumentLanguageContext documentLanguageContext,
                             RestTemplate restTemplate) {
        this.externalDocumentProvider = externalDocumentProvider;
        this.conversionHelper = conversionHelper;
        this.xmlContentProcessor = xmlContentProcessor;
        this.numberService = numberService;
        this.xPathCatalog = xPathCatalog;
        this.documentLanguageContext = documentLanguageContext;
        this.restTemplate = restTemplate;
    }

    @Autowired
    private MessageHelper messageHelper;

    @Override
    public String getFormexDocument(String type, int year, int number) {
        return externalDocumentProvider.getFormexDocument(type, year, number);
    }

    @Override
    @Cacheable(value = "aknCache")
    public String getAknDocument(String type, int year, int number) {
//        return conversionHelper.convertFormexToAKN(getFormexDocument(type, year, number));
        return getConvalAknDocument(type, year, number);
    }

    private String getConvalAknDocument(String type, int year, int number) {
        try {
            String url = conValImportUrl + type + "-" + year + "-" + number;
            HttpHeaders headers = new HttpHeaders();
            headers.add("apikey", conValApiKey);

            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
            ResponseEntity<byte[]> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, byte[].class);

            byte[] xmlContent = extractAknFromZip(response.getBody(), type);
            String xmlString = new String(xmlContent, StandardCharsets.UTF_8);
            return replaceEIdWithXmlId(xmlString);
        } catch (Exception e) {
            LOG.error("Failed to get ConVal AKN document for type: {}, year: {}, number: {}", type, year, number, e);
            throw new ImportElementException("Search returned with no result! Please modify the search parameters");
        }
    }

    private String replaceEIdWithXmlId(String xmlContent) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8)));

        replaceEIdAttributes(doc.getDocumentElement());

        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(doc), new StreamResult(writer));
        return writer.toString();
    }

    private void replaceEIdAttributes(org.w3c.dom.Node node) {
        NamedNodeMap attributes = node.getAttributes();
        if (attributes != null) {
            org.w3c.dom.Node eIdAttr = attributes.getNamedItem("eId");
            if (eIdAttr != null) {
                ((org.w3c.dom.Element) node).removeAttribute("eId");
                ((org.w3c.dom.Element) node).setAttribute("xml:id", eIdAttr.getNodeValue());
            }
        }
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            replaceEIdAttributes(children.item(i));
        }
    }


    private byte[] extractAknFromZip(byte[] zipContent, String mappedType) throws Exception {
        byte[] legContent = null;

        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipContent))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.getName().endsWith(".leg")) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        baos.write(buffer, 0, len);
                    }
                    legContent = baos.toByteArray();
                    break;
                }
            }
        }

        if (legContent == null) {
            throw new IllegalStateException("No .leg file found in zip");
        }

        try (ZipInputStream legZis = new ZipInputStream(new ByteArrayInputStream(legContent))) {
            ZipEntry entry;
            while ((entry = legZis.getNextEntry()) != null) {
                if (entry.getName().toLowerCase().startsWith(mappedType.toLowerCase())) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = legZis.read(buffer)) > 0) {
                        baos.write(buffer, 0, len);
                    }
                    return baos.toByteArray();
                }
            }
        }

        throw new IllegalStateException("No file starting with " + mappedType + " found in .leg file");
    }


    @Override
    public byte[] insertSelectedElements(Bill bill, byte[] importedContent, List<String> elementIds, List<TableOfContentItemVO> tocList) {
        LOG.info("Importing {} elements...", elementIds.size());
        String language = bill.getMetadata().get().getLanguage();
        documentLanguageContext.setDocumentLanguage(language);
        byte[] documentContent = getContent(bill);
        long startTime = System.currentTimeMillis();
        List<String> importedElementIds = new ArrayList<>();
        for (String id : elementIds) {
            if(importedElementIds.contains(id)) {
                continue;
            }
            Element element = xmlContentProcessor.getElementById(importedContent, id);
            if (element == null) {
                throw new IllegalStateException("One of the IDs passed from FE is not present in the document. ID: " + id);
            }
            // Get id of the last element in the document
            String xPath = xPathCatalog.getXPathLastElement(element.getElementTagName());
            String elementId = null;
            try {
                elementId = xmlContentProcessor.getElementIdByPath(documentContent, xPath);
            } catch (IllegalArgumentException exception) {
                LOG.info("Element with xpath {} not found in document with id {}",xPath, bill.getId());
            }
            String elementType = element.getElementTagName();

            Node elementNode = createNodeFromXmlFragment(element.getElementFragment().getBytes());
            removeUnselectedChildNodes(elementNode, elementIds);
            importedElementIds.addAll(getElementIds(elementNode));
            String elementFragment = nodeToString(elementNode);

            // Do pre-processing on the selected elements
            String updatedElement = xmlContentProcessor.doImportedElementPreProcessing(replaceNotAllowedElements(elementFragment), elementType);
            if (HIGHER_ELEMENTS.contains(elementType.toLowerCase())) {
                updatedElement = this.numberService.renumberImportedHigherSubDivision(updatedElement, language, elementType);
            } else if (elementType.equalsIgnoreCase(ARTICLE)) {
                updatedElement = this.numberService.renumberImportedArticle(updatedElement);
            } else if (elementType.equalsIgnoreCase(RECITAL)) {
                updatedElement = this.numberService.renumberImportedRecital(updatedElement);
            }
            updatedElement = addLeosAttributes(updatedElement);

            // Insert selected element to the document
            if (elementId != null) {
                documentContent = xmlContentProcessor.insertElementByTagNameAndId(documentContent, updatedElement,
                        element.getElementTagName(), elementId, checkIfLastArticleIsEntryIntoForce(documentContent, element, elementId,
                                documentLanguageContext.getDocumentLanguage()), bill.isTrackChangesEnabled());
            } else if (HIGHER_ELEMENTS.contains(elementType.toLowerCase())) {
                documentContent = xmlContentProcessor.appendElementToTag(documentContent, BODY, updatedElement, true);
            } else if (elementType.equalsIgnoreCase(ARTICLE)) {
                documentContent = xmlContentProcessor.appendElementToTag(documentContent, BODY, updatedElement, true);
            } else if (elementType.equalsIgnoreCase(RECITAL)) {
                documentContent = xmlContentProcessor.appendElementToTag(documentContent, RECITALS, updatedElement, true);
            } else if (elementType.equalsIgnoreCase(CITATION)) {
                documentContent = xmlContentProcessor.appendElementToTag(documentContent, CITATIONS, updatedElement, true);
            }
        }
        long endTime = System.currentTimeMillis();
        long insertTime = endTime - startTime;
        startTime = System.currentTimeMillis();

        // Renumber
        documentContent = this.numberService.renumberRecitals(documentContent);
        documentContent = this.numberService.renumberArticles(documentContent);
        documentContent = this.numberService.renumberHigherSubDivisions(documentContent, tocList);
        endTime = System.currentTimeMillis();
        long numberingTime = endTime - startTime;
        startTime = System.currentTimeMillis();

        documentContent = xmlContentProcessor.doXMLPostProcessingWithInternalRefs(documentContent);
        endTime = System.currentTimeMillis();
        long postProcessingTime = endTime - startTime;

        LOG.info("{} elements imported. insertTime {} ms ({} secs), numberingTime {} ms, postProcessingTime {} ms", elementIds.size(), insertTime, insertTime/1000, numberingTime, postProcessingTime);
        return documentContent;
    }

    private String addLeosAttributes(String xmlElement) {
        String updatedElement = XercesUtils.removeXmlDefinition(xmlElement);

        // Check if leos:editable exists and its value
        boolean needsEditable = !hasAttribute(updatedElement, "leos:editable");
        boolean needsDeletable = !hasAttribute(updatedElement, "leos:deletable");

        StringBuilder attributesToAdd = new StringBuilder();
        if (needsEditable) {
            attributesToAdd.append(" leos:editable=\"true\"");
        }
        if (needsDeletable) {
            attributesToAdd.append(" leos:deletable=\"true\"");
        }

        if (attributesToAdd.length() > 0) {
            updatedElement = updatedElement.replaceFirst(">", attributesToAdd.toString() + ">");
        }

        return updatedElement;
    }

    private boolean hasAttribute(String xmlElement, String attributeName) {
        Pattern pattern = Pattern.compile(
                "\\s+" + Pattern.quote(attributeName) + "\\s*=\\s*[\"']([^\"']*)[\"']",
                Pattern.CASE_INSENSITIVE
        );

        Matcher matcher = pattern.matcher(xmlElement);
        return matcher.find();
    }

    private void removeUnselectedChildNodes(Node elementNode, List<String> selectedElementIds) {
        for(int i = 0; i < elementNode.getChildNodes().getLength(); i++) {
            Node childNode = elementNode.getChildNodes().item(i);
            if(OJ_IMPORT_ELEMENTS.contains(childNode.getNodeName().toLowerCase())) {
                if (!selectedElementIds.contains(getAttributeValue(childNode, XMLID))) {
                    elementNode.removeChild(childNode);
                    i--;
                } else {
                    removeUnselectedChildNodes(childNode, selectedElementIds);
                }
            }
        }
    }

    private List<String> getElementIds(Node element) {
        List<String> elementIds = new ArrayList<>();
        elementIds.add(getAttributeValue(element, XMLID));
        for(int i = 0; i < element.getChildNodes().getLength(); i++) {
            Node child = element.getChildNodes().item(i);
            if(OJ_IMPORT_ELEMENTS.contains(child.getNodeName().toLowerCase())) {
                elementIds.addAll(getElementIds(child));
            }
        }
        return elementIds;
    }

    private static String replaceNotAllowedElements(String elementFragment) {
        return elementFragment.replace("<eol/>", " - ");
    }

    // check if the last article in the document has heading Entry into force, if yes articles imported before EIF article
    private boolean checkIfLastArticleIsEntryIntoForce(byte[] documentContent, Element element, String elementId, String language) {
        boolean isLastElementEIF = false;
        String lastElement = xmlContentProcessor.getElementByNameAndId(documentContent, element.getElementTagName(), elementId);
        // Xml fragment passed may not contain namespace information
        String headingElementValue = xmlContentProcessor.getElementValue(lastElement.getBytes(StandardCharsets.UTF_8), xPathCatalog.getXPathHeading(), false);
        if (checkIfHeadingIsEntryIntoForce(headingElementValue, language)) {
            isLastElementEIF = true;
        }
        return isLastElementEIF;
    }

    // Gets the heading message from locale
    private boolean checkIfHeadingIsEntryIntoForce(String headingElementValue, String language) {
        boolean isHeadingMatched = false;
        if (headingElementValue != null && !headingElementValue.isEmpty()) {
            isHeadingMatched = messageHelper.getMessage("legaltext.article.entryintoforce.heading").replaceAll("\\h+", "")
                    .equalsIgnoreCase(StringUtils.trimAllWhitespace(headingElementValue.replaceAll("\\h+", "")));
        }
        return isHeadingMatched;
    }

    private byte[] getContent(Bill bill) {
        final Content content = bill.getContent().getOrError(() -> "Document content is required!");
        return content.getSource().getBytes();
    }

}
