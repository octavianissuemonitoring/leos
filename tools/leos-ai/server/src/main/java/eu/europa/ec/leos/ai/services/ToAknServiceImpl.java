package eu.europa.ec.leos.ai.services;

import eu.europa.ec.leos.ai.utils.XercesUtils;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import static java.nio.charset.StandardCharsets.UTF_8;

@Service
public class ToAknServiceImpl implements ToAknService {
    public String toAkn(String editableXml) {
        String xml = editableXml;
        xml = xml.replaceAll("aknP", "p");
        xml = xml.replaceAll("aknp", "p");
        xml = xml.replaceAll("aknBody", "body");
        xml = xml.replaceAll("aknbody", "body");
        xml = xml.replaceAll("aknTitle", "title");
        xml = xml.replaceAll("akntitle", "title");
        xml = xml.replaceAll(" id=", " xml:id=");
        return xml;
    }

    private String processAuthNotes(String xml) {
        final Document document = XercesUtils.createXercesDocument(xml.getBytes(UTF_8));
        NodeList spans = document.getElementsByTagName("spans");
        for (int i = 0; i < spans.getLength(); i++) {
            Node span = spans.item(i);
            Node parent = span.getParentNode();
            if (parent != null) {
                parent.removeChild(span);
            }
        }
        return XercesUtils.nodeToString(document);
    }
}
