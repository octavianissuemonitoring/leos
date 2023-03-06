package eu.europa.ec.leos.services.dto.request;

import eu.europa.ec.leos.domain.cmis.LeosCategory;
import eu.europa.ec.leos.vo.toc.TableOfContentItemVO;
import eu.europa.ec.leos.vo.toc.TocItemPosition;

import java.io.Serializable;
import java.util.List;

public class NodeDropValidationRequest implements Serializable {

    private List<TableOfContentItemVO> nodeDragged;
    private TableOfContentItemVO targetNode;

    private TableOfContentItemVO parentNode;
    private TocItemPosition position;
    private LeosCategory documentType;
    private String documentRef;

    public List<TableOfContentItemVO> getNodeDragged() {
        return nodeDragged;
    }

    public TableOfContentItemVO getTargetNode() {
        return targetNode;
    }

    public TableOfContentItemVO getParentNode() {
        return parentNode;
    }

    public void setParentNode(TableOfContentItemVO parentNode) {
        this.parentNode = parentNode;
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

    public void setNodeDragged(List<TableOfContentItemVO> nodeDragged) {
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

}
