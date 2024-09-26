package eu.europa.ec.leos.repository.services;

import eu.europa.ec.leos.repository.controllers.requests.WorkflowCollaboratorConfigRequest;
import eu.europa.ec.leos.repository.entities.LeosClients;
import eu.europa.ec.leos.repository.entities.Package;
import eu.europa.ec.leos.repository.entities.WorkflowCollaboratorConfig;
import eu.europa.ec.leos.repository.repositories.LeosClientsRepository;
import eu.europa.ec.leos.repository.repositories.PackageRepository;
import eu.europa.ec.leos.repository.repositories.WorkflowCollaboratorConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class WorkflowCollaboratorConfigServiceImpl implements WorkflowCollaboratorConfigService {

    WorkflowCollaboratorConfigRepository workflowCollaboratorConfigRepository;
    PackageRepository packageRepository;
    LeosClientsRepository clientsRepository;

    @Autowired
    public WorkflowCollaboratorConfigServiceImpl(
            WorkflowCollaboratorConfigRepository workflowCollaboratorConfigRepository,
            PackageRepository packageRepository,
            LeosClientsRepository clientsRepository
            ) {
        this.workflowCollaboratorConfigRepository = workflowCollaboratorConfigRepository;
        this.packageRepository = packageRepository;
        this.clientsRepository = clientsRepository;
    }

    @Override
    public Optional<WorkflowCollaboratorConfig> getWorkflowCollaboratorConfigById(BigDecimal id) {
        return workflowCollaboratorConfigRepository.findById(id);
    }

    //get config for a client_id and a package_id
    @Override
    public Optional<WorkflowCollaboratorConfig> getWorkflowCollaboratorConfig(BigDecimal packageId, String clientName) {
        final List<WorkflowCollaboratorConfig> list = workflowCollaboratorConfigRepository.findByPackageIdAndClientName(packageId, clientName);
        return list.stream().findFirst();
    }
    //get all the workflow configs for a package_id

    @Override
    public List<WorkflowCollaboratorConfig> getWorkflowCollaboratorConfigs(BigDecimal packageId) {
        return workflowCollaboratorConfigRepository.findByPackageIdAndClientName(packageId, null);
    }
    //create or replace a workflow config
    @Override
    public BigDecimal save(WorkflowCollaboratorConfig workflowCollaboratorConfig) {
        workflowCollaboratorConfigRepository.save(workflowCollaboratorConfig);
        return workflowCollaboratorConfig.getId();
    }

    @Override
    public BigDecimal save(WorkflowCollaboratorConfigRequest workflowCollaboratorConfigRequest) {
        final WorkflowCollaboratorConfig workflowCollaboratorConfig = convert(workflowCollaboratorConfigRequest);
        return save(workflowCollaboratorConfig);
    }

    private WorkflowCollaboratorConfig convert(WorkflowCollaboratorConfigRequest wccr) {
        //TODO check and throw error if packageName or clientName not present
        Optional<Package> pkg = packageRepository.findPackageByName(wccr.getPackageName());
        final Optional<LeosClients> leosClient = clientsRepository.findByName(wccr.getClientName());
        //TODO if leosClient not found
        final Optional<WorkflowCollaboratorConfig> workflowCollaboratorConfig = getWorkflowCollaboratorConfig(pkg.get().getId(), wccr.getClientName());
        /*if (workflowCollaboratorConfig.isPresent()) {
            return workflowCollaboratorConfigRepository.findById(workflowCollaboratorConfig.get().getId());
        }*/
        if (workflowCollaboratorConfig.isPresent()) {
            final WorkflowCollaboratorConfig wcc = workflowCollaboratorConfig.get();
            wcc.setAclCallbackUrl(wccr.getAclCallbackUrl());
            wcc.setUserCheckCallbackUrl(wccr.getUserCheckCallbackUrl());
            return wcc;
        }
        return WorkflowCollaboratorConfig
                        .builder()
                        .pkg(pkg.get())
                        .leosClients(leosClient.get())
                        .aclCallbackUrl(wccr.getAclCallbackUrl())
                        .userCheckCallbackUrl(wccr.getUserCheckCallbackUrl())
                        .build();
    }

    //delete a workflow config
    @Override
    public void delete(WorkflowCollaboratorConfig workflowCollaboratorConfig) {
        workflowCollaboratorConfigRepository.delete(workflowCollaboratorConfig);
    }

    //Advanced
    //to set in controller

}
