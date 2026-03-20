package eu.europa.ec.leos.model.document;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocInfo {
    private String xml;
    private String documentRef;

    public DocInfo(String xml, String documentRef) {
        this.xml = xml;
        this.documentRef = documentRef;
    }
}
