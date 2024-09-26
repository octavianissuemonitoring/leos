package eu.europa.ec.leos.repository.services;

import eu.europa.ec.leos.repository.controllers.requests.WorkflowCollaboratorConfigRequest;
import eu.europa.ec.leos.repository.entities.WorkflowCollaboratorConfig;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface WorkflowCollaboratorConfigService {
    //get config for a client_id and a package_id
    Optional<WorkflowCollaboratorConfig> getWorkflowCollaboratorConfig(BigDecimal packageId, String clientName);

    List<WorkflowCollaboratorConfig> getWorkflowCollaboratorConfigs(BigDecimal packageId);
            ;
    //get all the workflow configs for a package_id
    Optional<WorkflowCollaboratorConfig> getWorkflowCollaboratorConfigById(BigDecimal configId);

    //create or replace a workflow config
    BigDecimal save(WorkflowCollaboratorConfig workflowCollaboratorConfig);

    BigDecimal save(WorkflowCollaboratorConfigRequest workflowCollaboratorConfigRequest);

    //delete a workflow config
    void delete(WorkflowCollaboratorConfig workflowCollaboratorConfig);

}
