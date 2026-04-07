package eu.europa.ec.leos.repository.utils;

import eu.europa.ec.leos.repository.entities.DocumentContent;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.transform.Transformer;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.StringWriter;

public class AknSanitizerTest {

    @Test
    void testAllTemplatesAreUntouched() throws Exception {
        Transformer transformer = XercesUtils.createSecureTransformer();
        transformer.setOutputProperty(javax.xml.transform.OutputKeys.OMIT_XML_DECLARATION, "yes");
        File rootDir = new File("src/main/resources/leos/templates/5.4.0/ec");
        String[] dirs = rootDir.list((f, s) -> new File(f, s).isDirectory());
        for (String dirName : dirs) {
            File dir = new File(rootDir, dirName);
            String[] xmlFileNames = dir.list((f, s) -> s.endsWith(".xml"));

            for (String xmlFileName : xmlFileNames) {
                String xmlString = FileUtils.readFileToString(new File(dir, xmlFileName));
                DocumentContent content = new DocumentContent();
                content.setContent(xmlString);

                AknSanitizer.sanitize(content);

                Assertions.assertEquals(xmlString, content.getContent());
            }
        }
    }

    @Test
    void testXmlWithBlockedContent() throws Exception {
        Transformer transformer = XercesUtils.createSecureTransformer();

        String xmlBlockedContent = FileUtils.readFileToString(new File("src/test/resources/xml/BL-023-with-blocked-content.xml"));
        DocumentContent content = new DocumentContent();
        content.setContent(xmlBlockedContent);

        AknSanitizer.sanitize(content);

        String cleanXml = FileUtils.readFileToString(new File("src/test/resources/xml/BL-023-clean.xml"));
        Document expectedDoc = XercesUtils.createXercesDocument(cleanXml.getBytes(), true);
        expectedDoc.getDocumentElement().normalize();
        removeWhitespaceNodes(expectedDoc.getDocumentElement());

        Document actualDoc = XercesUtils.createXercesDocument(content.getContent().getBytes(), true);
        actualDoc.getDocumentElement().normalize();
        removeWhitespaceNodes(actualDoc.getDocumentElement());

        StringWriter expected = new StringWriter();
        transformer.transform(new DOMSource(expectedDoc), new StreamResult(expected));

        StringWriter actual = new StringWriter();
        transformer.transform(new DOMSource(actualDoc), new StreamResult(actual));

        Assertions.assertEquals(expected.toString(), actual.toString());
    }

    private void removeWhitespaceNodes(Node node) {
        NodeList children = node.getChildNodes();
        for (int i = children.getLength() - 1; i >= 0; i--) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.TEXT_NODE) {
                if (child.getNodeValue().trim().isEmpty()) {
                    node.removeChild(child);
                }
            } else if (child.getNodeType() == Node.ELEMENT_NODE) {
                removeWhitespaceNodes(child);
            }
        }
    }

}
