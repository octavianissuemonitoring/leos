package eu.europa.ec.leos.repository.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WorkflowCollaboratorConfiguration {
    private String packageName, clientName, aclCallBackUrl, userCheckCallbackUrl;
}
