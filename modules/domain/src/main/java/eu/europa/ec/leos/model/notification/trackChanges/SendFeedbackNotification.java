package eu.europa.ec.leos.model.notification.trackChanges;

import eu.europa.ec.leos.model.notification.collaborators.CollaboratorEmailNotification;
import eu.europa.ec.leos.model.user.User;

import java.util.ArrayList;
import java.util.List;

public class SendFeedbackNotification extends CollaboratorEmailNotification {

    public SendFeedbackNotification(User recipient, String selectedEntity, String leosAuthority, String documentId, String link) {
        super(recipient, selectedEntity, leosAuthority, documentId, link);
    }

    private List<String> recipients = new ArrayList<>();
    public List<String> getRecipients() {
        return recipients;
    }
    public List<String> setRecipients(List<String> strings) {
        return recipients;
    }

    @Override
    public String getEmailSubjectKey() {
        return "notification.collaborator.send.feedback";
    }

    @Override
    public boolean withAttachment() {
        return false;
    }

    @Override
    public byte[] getAttachmentContent() {
        return null;
    }

    @Override
    public String getAttachmentName() {
        return "";
    }

    @Override
    public String getMimeType() {
        return "";
    }
}