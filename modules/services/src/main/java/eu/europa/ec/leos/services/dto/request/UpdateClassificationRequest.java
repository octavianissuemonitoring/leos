package eu.europa.ec.leos.services.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class UpdateClassificationRequest {
    private String classificationId;
    private List<String> categories;
    private String explanation;
    private String content;
    private boolean validated;
}
