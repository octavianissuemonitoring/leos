package eu.europa.ec.leos.ai.controllers.dto;

import lombok.Data;
import org.w3c.dom.Document;

import java.util.List;

@Data
public class PrepareAnalysisRequest {
    private String billDocument;
}
