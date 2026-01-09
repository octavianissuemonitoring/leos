package eu.europa.ec.leos.domain.ai;

import lombok.Data;
import java.util.List;

@Data
public class ClassificationResponse {
    private int total;
    private int limit;
    private int offset;
    private List<AnalysisProvision> results;
}

