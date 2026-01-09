package eu.europa.ec.leos.domain.ai;

import lombok.Data;
import java.util.List;

@Data
public class AnalysisProvision {
    private int id;
    private String legal_provision_eId;
    private String legal_resource_celex;
    private String article_heading;
    private String text;
    private String explanation;
    private List<String> category;
    private Boolean validated;
    private String pipeline;
    private String updated_at;
}

