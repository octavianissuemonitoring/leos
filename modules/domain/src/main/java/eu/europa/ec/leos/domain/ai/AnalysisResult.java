package eu.europa.ec.leos.domain.ai;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnalysisResult {
    private int id;
    private String legal_resource_celex;
    private Boolean validated;
    private String updated_at;
    private String created_at;
    private String analysis_type;
}
