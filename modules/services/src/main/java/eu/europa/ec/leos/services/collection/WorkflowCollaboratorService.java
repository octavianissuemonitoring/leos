package eu.europa.ec.leos.services.collection;

import eu.europa.ec.leos.domain.repository.document.Proposal;
import eu.europa.ec.leos.services.dto.collaborator.WorkflowCollaboratorDTO;
import eu.europa.ec.leos.services.request.WorkflowCollaboratorAclRequest;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

public interface WorkflowCollaboratorService {

    //Not pre-authorize check since it is done on behave of an client system and not a user
    Integer setWorkflowCollaboratorAcl(Proposal proposal, String clientSystemId, WorkflowCollaboratorAclRequest wcar);

    //TODO custom pre-authorize only delete what the systemClientId has created
    String removeWorkflowCollaboratorAcl(String clientSystemId, Proposal proposal);

    List<WorkflowCollaboratorDTO> getCollaborators(Proposal proposal);

    WorkflowCollaboratorDTO getCollaborators(String proposalName, String clientSystemId);
}
