package eu.europa.ec.leos.services.dto.request;

import eu.europa.ec.leos.domain.cmis.LeosCategory;
import eu.europa.ec.leos.vo.toc.TableOfContentItemVO;
import eu.europa.ec.leos.vo.toc.TocItemPosition;

import java.io.Serializable;

public class NodeDropValidationRequest implements Serializable {

    private TableOfContentItemVO nodeDragged;
    private TableOfContentItemVO targetNode;
    private TocItemPosition position;
    private LeosCategory documentType;
    private String documentRef;

    public TableOfContentItemVO getNodeDragged() {
        return nodeDragged;
    }

    public TableOfContentItemVO getTargetNode() {
        return targetNode;
    }

    public TocItemPosition getPosition() {
        return position;
    }

    public LeosCategory getDocumentType() {
        return documentType;
    }

    public String getDocumentRef() {
        return documentRef;
    }

    public void setDocumentRef(String documentRef) {
        this.documentRef = documentRef;
    }

    public void setNodeDragged(TableOfContentItemVO nodeDragged) {
        this.nodeDragged = nodeDragged;
    }

    public void setTargetNode(TableOfContentItemVO targetNode) {
        this.targetNode = targetNode;
    }

    public void setPosition(TocItemPosition position) {
        this.position = position;
    }

    public void setDocumentType(LeosCategory documentType) {
        this.documentType = documentType;
    }

    @Override
    public String toString() {
        return "NodeDropValidationRequest{" +
                "nodeDragged=" + nodeDragged +
                ", targetNode=" + targetNode +
                ", position=" + position +
                ", documentType=" + documentType +
                ", documentRef='" + documentRef + '\'' +
                '}';
    }
}
