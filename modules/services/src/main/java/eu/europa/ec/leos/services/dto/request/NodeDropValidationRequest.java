package eu.europa.ec.leos.services.dto.request;

import eu.europa.ec.leos.domain.cmis.LeosCategory;
import eu.europa.ec.leos.vo.toc.TocItemPosition;

import java.io.Serializable;
import java.util.List;

public class NodeDropValidationRequest implements Serializable {

    private List<String> draggedNodeId;
    private String targetNodeId;
    private String parentNodeId;
    private TocItemPosition position;
    private LeosCategory documentType;
    private String documentRef;

    public List<String> getDraggedNodeId() {
        return draggedNodeId;
    }

    public String getTargetNodeId() {
        return targetNodeId;
    }

    public String getParentNodeId() {
        return parentNodeId;
    }

    public void setParentNodeId(String parentNodeId) {
        this.parentNodeId = parentNodeId;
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

    public void setDraggedNodeId(List<String> draggedNodeId) {
        this.draggedNodeId = draggedNodeId;
    }

    public void setTargetNodeId(String targetNodeId) {
        this.targetNodeId = targetNodeId;
    }

    public void setPosition(TocItemPosition position) {
        this.position = position;
    }

    public void setDocumentType(LeosCategory documentType) {
        this.documentType = documentType;
    }

}
