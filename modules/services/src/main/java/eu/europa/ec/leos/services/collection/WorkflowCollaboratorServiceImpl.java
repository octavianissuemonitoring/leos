package eu.europa.ec.leos.services.collection;

import eu.europa.ec.leos.domain.repository.LeosPackage;
import eu.europa.ec.leos.domain.repository.document.Proposal;
import eu.europa.ec.leos.domain.vo.WorkflowCollaboratorConfigVO;
import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.repository.LeosRepository;
import eu.europa.ec.leos.services.dto.collaborator.CollaboratorDTO;
import eu.europa.ec.leos.services.dto.collaborator.WorkflowCollaboratorDTO;
import eu.europa.ec.leos.services.request.WorkflowCollaboratorAclRequest;
import eu.europa.ec.leos.services.store.PackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class WorkflowCollaboratorServiceImpl implements WorkflowCollaboratorService{

    private final LeosRepository leosRepository;
    private final PackageService packageService;

    @Autowired
    public WorkflowCollaboratorServiceImpl(LeosRepository leosRepository, PackageService packageService) {
        this.leosRepository = leosRepository;
        this.packageService = packageService;
    }

    @Override
    public Integer setWorkflowCollaboratorAcl(Proposal proposal, String clientSystemId, WorkflowCollaboratorAclRequest wcar) {
        LeosPackage leosPackage = packageService.findPackageByDocumentRef(proposal.getMetadata().get().getRef(), Proposal.class);
        return this.leosRepository.createOrUpdateWorkflowCollaboratorConfig(clientSystemId,leosPackage.getName(), wcar.getAclCallbackUrl(), wcar.getUserCheckCallbackUrl());
    }

    @Override
    public String removeWorkflowCollaboratorAcl(String clientSystemId, Proposal proposal) {
        return null;
    }

    @Override
    public List<WorkflowCollaboratorDTO> getCollaborators(Proposal proposal) {
        WorkflowCollaboratorDTO wc = WorkflowCollaboratorDTO.builder()
                .aclCallbackUrl("http://callbackURL")
                .collaborators(fillCollaboratorList())
                .build();
        return Arrays.asList(wc);
    }

    private List<CollaboratorDTO> fillCollaboratorList() {
        CollaboratorDTO collaborator = new CollaboratorDTO("test", "test", "OWNER", new Entity("1","test","test"));
        return Arrays.asList(collaborator);
    }

    @Override
    public WorkflowCollaboratorDTO getCollaborators(String packageName, String clientSystemId) {
        final WorkflowCollaboratorConfigVO workflowCollaboratorConfig = this.leosRepository.getWorkflowCollaboratorConfig(packageName, clientSystemId);
        WorkflowCollaboratorDTO wc = WorkflowCollaboratorDTO.builder()
                .aclCallbackUrl(workflowCollaboratorConfig.getAclCallBackUrl())
                .userCheckCallbackUrl(workflowCollaboratorConfig.getUserCheckCallbackUrl())
                .clientSystemId(clientSystemId)
                .collaborators(fillCollaboratorList())
                .build();
        return wc;
    }

}
