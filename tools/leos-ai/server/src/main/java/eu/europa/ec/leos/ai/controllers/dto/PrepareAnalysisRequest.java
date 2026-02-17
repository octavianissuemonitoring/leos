package eu.europa.ec.leos.ai.controllers.dto;

import lombok.Data;
import org.w3c.dom.Document;

import java.util.List;

@Data
public class PrepareAnalysisRequest {
    private String classificationId;
    private Document billDocument;
    private byte[] billContent;
    private String content;
    private boolean validated;
}
