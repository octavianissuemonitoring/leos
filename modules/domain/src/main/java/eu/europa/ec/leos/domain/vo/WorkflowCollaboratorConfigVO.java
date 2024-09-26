package eu.europa.ec.leos.domain.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class WorkflowCollaboratorConfigVO implements Serializable {
    private String aclCallBackUrl, userCheckCallbackUrl;
}
