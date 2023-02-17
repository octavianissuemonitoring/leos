package eu.europa.ec.leos.services.dto.request;

import eu.europa.ec.leos.domain.cmis.LeosCategory;
import eu.europa.ec.leos.vo.toc.TableOfContentItemVO;
import eu.europa.ec.leos.vo.toc.TocItemPosition;

import java.util.List;

public class NodeDropValidationRequest {
    private List<TableOfContentItemVO> nodeDragged;
    private TableOfContentItemVO targetNode;

    private TocItemPosition position;

    private LeosCategory documentType;
    private String documentRef;

    public NodeDropValidationRequest() {
        super();
    }
    public NodeDropValidationRequest(List<TableOfContentItemVO> nodeDragged, TableOfContentItemVO targetNode, TocItemPosition position,
            LeosCategory documentType, String documentRef) {
        super();
        this.nodeDragged = nodeDragged;
        this.targetNode = targetNode;
        this.position = position;
        this.documentType = documentType;
        this.documentRef = documentRef;
    }

    public List<TableOfContentItemVO> getDraggedNodes() {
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


}
