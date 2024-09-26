package eu.europa.ec.leos.repository.services;

import eu.europa.ec.leos.repository.TestConstants;
import eu.europa.ec.leos.repository.controllers.requests.WorkflowCollaboratorConfigRequest;
import eu.europa.ec.leos.repository.entities.WorkflowCollaboratorConfig;
import eu.europa.ec.leos.repository.exceptions.RepositoryException;
import org.hamcrest.core.Is;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import java.math.BigDecimal;
import java.util.Optional;

@RunWith(SpringRunner.class)
@SpringBootTest
@ActiveProfiles("test")
public class WorkflowCollaboratorConfigTests {

    @Autowired
    private WorkflowCollaboratorConfigService workflowCollaboratorConfigService;

    @Test
    @Transactional
    public void test_saveConfig() throws RepositoryException {
        WorkflowCollaboratorConfigRequest request = TestConstants.getMockWorkflowCollaboratorConfig();
        workflowCollaboratorConfigService.save(request);
    }

    @Test
    @Transactional
    public void test_saveConfigTwice() throws RepositoryException {
        WorkflowCollaboratorConfigRequest request = TestConstants.getMockWorkflowCollaboratorConfig();
        final BigDecimal id = workflowCollaboratorConfigService.save(request);
        final Optional<WorkflowCollaboratorConfig> wcc = workflowCollaboratorConfigService.getWorkflowCollaboratorConfigById(id);
        assertThat(wcc.isPresent(), is(true));
        request.setAclCallbackUrl(TestConstants.SAMPLE_ACL_CALLBACK_URL2);
        final BigDecimal id2 = workflowCollaboratorConfigService.save(request);
        assertThat(id2, is(equalTo(id)));
        final Optional<WorkflowCollaboratorConfig> wcc2 = workflowCollaboratorConfigService.getWorkflowCollaboratorConfigById(id2);
        assertThat(wcc2.isPresent(), is(true));
        assertThat(wcc2.get().getAclCallbackUrl(),is(equalTo(TestConstants.SAMPLE_ACL_CALLBACK_URL2)));
    }

}
