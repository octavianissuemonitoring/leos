package eu.europa.ec.leos.ai.model;

import lombok.Data;
import java.util.List;

@Data
public class ClassificationResponse {
    private int total;
    private int limit;
    private int offset;
    private List<AnalysisProvision> results;
}

