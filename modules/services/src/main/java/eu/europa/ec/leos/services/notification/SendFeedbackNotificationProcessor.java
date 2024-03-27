package eu.europa.ec.leos.services.notification;

import eu.europa.ec.leos.domain.repository.document.Proposal;
import eu.europa.ec.leos.domain.repository.metadata.ProposalMetadata;
import eu.europa.ec.leos.i18n.MessageHelper;
import eu.europa.ec.leos.model.notification.EmailNotification;
import eu.europa.ec.leos.model.notification.collaborators.CollaboratorEmailNotification;
import eu.europa.ec.leos.model.notification.trackChanges.SendFeedbackNotification;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.security.LeosPermissionAuthorityMapHelper;
import eu.europa.ec.leos.services.document.ProposalService;
import eu.europa.ec.leos.services.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;


@Component
public class SendFeedbackNotificationProcessor implements EmailNotificationProcessor<SendFeedbackNotification> {

    private MessageHelper messageHelper;
    private LeosPermissionAuthorityMapHelper authorityMapHelper;

    private final ProposalService proposalService;
    private final UserService userService;
    private final FreemarkerNotificationProcessor processor;

    @Autowired
    public SendFeedbackNotificationProcessor(ProposalService proposalService, UserService userService, FreemarkerNotificationProcessor processor,
                                             MessageHelper messageHelper, LeosPermissionAuthorityMapHelper authorityMapHelper) {
        this.proposalService = proposalService;
        this.userService = userService;
        this.processor = processor;
        this.messageHelper = messageHelper;
        this.authorityMapHelper = authorityMapHelper;
    }

    @Override
    public boolean canProcess(EmailNotification emailNotification) {
        if (CollaboratorEmailNotification.class.isAssignableFrom(emailNotification.getClass())) {
            return true;
        } else {
            return false;
        }
    }
    
    @Override
    public void process(SendFeedbackNotification sendFeedbackNotification) {
        buildEmailBody(sendFeedbackNotification);
        buildEmailSubject(sendFeedbackNotification);
    }

    private void buildEmailBody(SendFeedbackNotification sendFeedbackNotification) {
        Proposal proposal = proposalService.findProposalByRef(sendFeedbackNotification.getDocumentId());
        sendFeedbackNotification.setRecipients(buildCollaboratorList(proposal));
        sendFeedbackNotification.setTitle(getProposalTitle(proposal));
        sendFeedbackNotification.setNamePart(proposal.getName());
        sendFeedbackNotification.setLink(sendFeedbackNotification.getLink());
        sendFeedbackNotification.setEmailBody(processor.processTemplate(sendFeedbackNotification));
    }

    private void buildEmailSubject(CollaboratorEmailNotification sendFeedbackNotification) {
        sendFeedbackNotification
                .setEmailSubject(messageHelper.getMessage(sendFeedbackNotification.getEmailSubjectKey()));
    }

    private List<String> buildCollaboratorList(Proposal proposal) {
        List<String> collaborators = null;
        proposal.getCollaborators().forEach((collaborator) -> {
            User user = userService.getUser(collaborator.getLogin());
            if (user == null) {
                throw new IllegalStateException("User '" + collaborator.getLogin() + "' not found in the database!");
            }
            collaborators.add(user.getName());
        });
        return collaborators;
    }

    private String getProposalTitle(Proposal proposal) {
        ProposalMetadata proposalMetadata = proposal.getMetadata().get();
        StringBuilder proposalTitle = new StringBuilder(proposalMetadata.getStage()).append(" ");
        proposalTitle.append(proposalMetadata.getType()).append(" ");
        proposalTitle.append(proposalMetadata.getPurpose()).append(" ");
        return proposalTitle.toString();
    }
}
