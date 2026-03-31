/*
 * Copyright 2024 European Union
 *
 * Licensed under the EUPL, Version 1.2 or – as soon they will be approved by the European Commission - subsequent versions of the EUPL (the "Licence");
 * You may not use this work except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 *
 *     https://joinup.ec.europa.eu/software/page/eupl
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the Licence is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the Licence for the specific language governing permissions and limitations under the Licence.
 */
package eu.europa.ec.leos.services.collection.document;

import eu.europa.ec.leos.domain.repository.Content;
import eu.europa.ec.leos.domain.repository.LeosPackage;
import eu.europa.ec.leos.domain.repository.common.VersionType;
import eu.europa.ec.leos.domain.repository.document.Annex;
import eu.europa.ec.leos.domain.repository.document.Proposal;
import eu.europa.ec.leos.domain.repository.metadata.AnnexMetadata;
import eu.europa.ec.leos.domain.vo.CloneDocumentMetadataVO;
import eu.europa.ec.leos.domain.vo.DocumentVO;
import eu.europa.ec.leos.model.user.Collaborator;
import eu.europa.ec.leos.repository.mapping.RepositoryPropertiesMapper;
import eu.europa.ec.leos.services.api.AnnexApiService;
import eu.europa.ec.leos.services.document.AnnexService;
import eu.europa.ec.leos.services.document.PostProcessingDocumentService;
import eu.europa.ec.leos.services.document.ProposalService;
import eu.europa.ec.leos.services.document.SecurityService;
import eu.europa.ec.leos.services.processor.content.XmlContentProcessor;
import eu.europa.ec.leos.services.document.models.AnnexType;
import eu.europa.ec.leos.services.store.TemplateService;
import io.atlassian.fugue.Option;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static eu.europa.ec.leos.services.utils.FileUtils.getFileExtension;
import static eu.europa.ec.leos.services.utils.FileUtils.getMimeType;
import static eu.europa.ec.leos.services.support.XmlHelper.getShowAsForForeignAnnex;

@Component
@Scope("prototype")
public class AnnexContextService {

    private static final Logger LOG = LoggerFactory.getLogger(AnnexContextService.class);
    private static final String ANNEX_PACKAGE_IS_REQUIRED = "Annex package is required!";
    private static final String ANNEX_PURPOSE_IS_REQUIRED = "Annex purpose is required!";
    private static final String ANNEX_TYPE_IS_REQUIRED = "Annex type is required!";
    private static final String ANNEX_NUMBER_IS_REQUIRED = "Annex number is required";
    private static final String ANNEX_METADATA_IS_REQUIRED = "Annex metadata is required!";

    private final TemplateService templateService;
    private final AnnexService annexService;
    private final ProposalService proposalService;
    private final SecurityService securityService;
    private final RepositoryPropertiesMapper repositoryPropertiesMapper;
    private final PostProcessingDocumentService postProcessingDocumentService;
    private final XmlContentProcessor xmlContentProcessor;
    private final AnnexApiService annexApiService;

    private LeosPackage leosPackage;
    private VersionType versionType = VersionType.MINOR;
    private Annex annex = null;
    private int index;
    private String purpose = null;
    private String type = null;
    private String template = null;
    private String annexId = null;
    private List<Collaborator> collaborators = null;

    private DocumentVO annexDocument;
    private final Map<ContextActionService, String> actionMsgMap;
    private String annexNumber;
    private String versionComment;
    private String milestoneComment;
    private boolean eeaRelevance;
    private boolean customTemplateAct;
    private boolean cloneProposal = false;
    private String originRef;
    private String language;
    private String packageRef = null;
    private Map<String, String> mapOldAndNewRefs;
    private byte[] existingContent = null;
    private String existingTitle = null;
    private Integer existingOrder = null;

    public AnnexContextService(
            TemplateService templateService,
            AnnexService annexService,
            ProposalService proposalService, SecurityService securityService, RepositoryPropertiesMapper repositoryPropertiesMapper,
            PostProcessingDocumentService postProcessingDocumentService, XmlContentProcessor xmlContentProcessor, AnnexApiService annexApiService) {
        this.templateService = templateService;
        this.annexService = annexService;
        this.proposalService = proposalService;
        this.securityService = securityService;
        this.postProcessingDocumentService = postProcessingDocumentService;
        this.actionMsgMap = new EnumMap<>(ContextActionService.class);
        this.repositoryPropertiesMapper = repositoryPropertiesMapper;
        this.xmlContentProcessor = xmlContentProcessor;
        this.annexApiService = annexApiService;
    }

    public void useExistingOrder(Integer order) {
        Validate.notNull(order, "Order must not be null!");
        LOG.trace("Using Existing Order...");
        this.existingOrder = order;
    }

    public void useExistingTitle(String title) {
        Validate.notNull(title, "Title must not be null!");
        LOG.trace("Using Existing Title...");
        this.existingTitle = title;
    }

    public void useExistingContent(byte[] sourceContent, boolean cleanTrackChanges) {
        Validate.notNull(sourceContent, "Existing content must not be null!");
        LOG.trace("Using Annex source content...");

        if (cleanTrackChanges){
//            To be replaced by https://code.europa.eu/leos/core/-/issues/2364
//            this.existingContent = xmlContentProcessor.cleanTrackChanges(sourceContent);
//            this.existingContent = xmlContentProcessor.cleanSoftActions(this.existingContent);
//            this.existingContent = annexApiService.renumberAnnexContent(annex, this.existingContent);
            this.existingContent = sourceContent;
        }
        else{
            this.existingContent = sourceContent;
        }
    }

    public void useTemplate(String template) {
        Validate.notNull(template, "Template name is required!");

        this.annex = (Annex) templateService.getTemplate(template);
        Validate.notNull(annex, "Template not found! [name=%s]", template);
        this.template = template;
        LOG.trace("Using {} template... [id={}, name={}]", annex.getCategory(), annex.getId(), annex.getName());
    }

    public void useAnnex(Annex annex) {
        Validate.notNull(annex, "Annex is required!");
        this.annex = annex;
    }

    public void useActionMessageMap(Map<ContextActionService, String> messages) {
        Validate.notNull(messages, "Action message map is required!");

        actionMsgMap.putAll(messages);
    }

    public void usePackage(LeosPackage leosPackage) {
        Validate.notNull(leosPackage, ANNEX_PACKAGE_IS_REQUIRED);
        LOG.trace("Using Annex package... [id={}, path={}]", leosPackage.getId(), leosPackage.getPath());
        this.leosPackage = leosPackage;
    }

    public void useVersionType(VersionType versionType) {
        Validate.notNull(leosPackage, "Version Type is required!");
        LOG.trace("Using Version Type... {}", versionType.value());
        this.versionType = versionType;
    }

    public void usePurpose(String purpose) {
        Validate.notNull(purpose, ANNEX_PURPOSE_IS_REQUIRED);
        LOG.trace("Using Annex purpose... [purpose={}]", purpose);
        this.purpose = purpose;
    }
    
    public void useType(String type) {
        Validate.notNull(type, ANNEX_TYPE_IS_REQUIRED);
        LOG.trace("Using Annex type... [type={}]", type);
        this.type = type;
    }
    
    public void useIndex(int index) {
        Validate.notNull(index, "Annex index is required!");
        LOG.trace("Using Annex index... [index={}]", index);
        this.index = index;
    }

    public void useAnnexId(String annexId) {
        Validate.notNull(annexId, "Annex 'annexId' is required!");
        LOG.trace("Using AnnexId'... [annexId={}]", annexId);
        this.annexId = annexId;
    }

    public void useDocument(DocumentVO document) {
        Validate.notNull(document, "Annex document is required!");
        annexDocument = document;
    }

    public void useCollaborators(List<Collaborator> collaborators) {
        Validate.notNull(collaborators, "Annex 'collaborators' are required!");
        LOG.trace("Using collaborators'... [collaborators={}]", collaborators);
        this.collaborators = Collections.unmodifiableList(collaborators);
    }

    public void useAnnexNumber(String annexNumber) {
        Validate.notNull(annexNumber, "Annex Number is required!");
        this.annexNumber = annexNumber;
    }

    public void useVersionComment(String comment) {
        Validate.notNull(comment, "Version comment is required!");
        this.versionComment = comment;
    }

    public void useMilestoneComment(String milestoneComment) {
        Validate.notNull(milestoneComment, "milestoneComment is required!");
        this.milestoneComment = milestoneComment;
    }
    
    public void useActionMessage(ContextActionService action, String actionMsg) {
        Validate.notNull(actionMsg, "Action message is required!");
        Validate.notNull(action, "Context Action not found! [name=%s]", action);

        LOG.trace("Using action message... [action={}, name={}]", action, actionMsg);
        actionMsgMap.put(action, actionMsg);
    }

    public void useEeaRelevance(boolean eeaRelevance) {
        LOG.trace("Using Proposal eeaRelevance... [eeaRelevance={}]", eeaRelevance);
        this.eeaRelevance = eeaRelevance;
    }

    public void useCustomTemplateAct(boolean customTemplateAct) {
        LOG.trace("Using Proposal customTemplateAct... [customTemplateAct={}]", customTemplateAct);
        this.customTemplateAct = customTemplateAct;
    }

    public void useCloneProposal(boolean cloneProposal) {
        this.cloneProposal = cloneProposal;
    }

    public void usePackageRef(String packageRef) {
        this.packageRef = packageRef;
    }

    public void useMapOldAndNewRefs(Map<String, String> mapOldAndNewRefs) {
        LOG.trace("Using mapOldAndNewRefs... [mapOldAndNewRefs={}]", mapOldAndNewRefs);
        this.mapOldAndNewRefs = mapOldAndNewRefs;
    }

    public void executeUpdateReferences() {
        LOG.trace("Executing 'Update References On Annex' use case...");
        Validate.notNull(annex, "Annex is required!");
        Validate.notNull(mapOldAndNewRefs, "mapOldAndNewRefs is required!");
        annexService.updateReferencesAsync(annex, mapOldAndNewRefs, annex.getBinaryContent(), annex.getOriginalFilename(), annex.getBinaryContentSize());
    }

    public Annex executeCreateAnnex(AnnexType annexType, byte[] binaryContent, String originalFilename, String binaryContentSize) {
        LOG.trace("Executing 'Create Annex' use case...");

        Validate.notNull(leosPackage, ANNEX_PACKAGE_IS_REQUIRED);
        Validate.notNull(annex, "Annex template is required!");
        Validate.notNull(collaborators, "Annex collaborators are required!");
        Validate.notNull(annexNumber, ANNEX_NUMBER_IS_REQUIRED);

        Option<AnnexMetadata> metadataOption = annex.getMetadata();
        Validate.isTrue(metadataOption.isDefined(), ANNEX_METADATA_IS_REQUIRED);

        Validate.notNull(purpose, ANNEX_PURPOSE_IS_REQUIRED);
        Validate.notNull(type, ANNEX_TYPE_IS_REQUIRED);

        AnnexMetadata metadata = metadataOption.get()
                .builder()
                .withPurpose(purpose)
                .withIndex(index)
                .withNumber(annexNumber)
                .withType(type)
                .withTemplate(template)
                .withPackageRef(packageRef)
                .withRef(originRef)
                .withCustomTemplateAct(customTemplateAct)
                .build();

        if (binaryContent != null) {
            String extension = getFileExtension(originalFilename);
            String mimeType = getMimeType(extension);
            String showAs = getShowAsForForeignAnnex(extension);
            metadata = metadata.builder()
                    .withFileFormatRefersTo("~" + extension)
                    .withFileFormatValue(mimeType)
                    .withTlcReferenceNameFormatId(extension)
                    .withTlcReferenceNameFormatHref("http://publications.europa.eu/resource/authority/file-type/" + extension)
                    .withTlcReferenceNameFormatShowAs(showAs)
                    .withForeignAnnexNumber(annexNumber)
                    .withForeignAnnexSource(originalFilename)
                    .withForeignFileSize(binaryContentSize)
                    .build();
        }

        if (cloneProposal) {
            CloneDocumentMetadataVO cloneDocumentMetadataVO = new CloneDocumentMetadataVO("USER_ADDED_IN_CLONE_PROPOSAL", originRef);
            annex = annexService.createClonedAnnex(annex.getId(), leosPackage.getPath(), metadata, cloneDocumentMetadataVO, actionMsgMap.get(ContextActionService.ANNEX_METADATA_UPDATED),
                    getContent(annex));
        } else {
            annex = annexService.createAnnex(annex.getId(), leosPackage.getPath(), metadata, actionMsgMap.get(ContextActionService.ANNEX_METADATA_UPDATED),
                    getContent(annex), annexType, binaryContent, originalFilename, binaryContentSize);

            if (existingContent != null) {
                metadata = metadata.builder().withTitle(existingTitle).withIndex(existingOrder).build();
                annex = annexService.updateAnnex(annex, existingContent, metadata, VersionType.MINOR, actionMsgMap.get(ContextActionService.COPY_CONTENT), true);
            }
        }

        annex = securityService.updateCollaborators(annex.getMetadata().get().getRef(), annex.getId(), collaborators, Annex.class);
        return annexService.createVersion(annex.getId(), VersionType.INTERMEDIATE, actionMsgMap.get(ContextActionService.DOCUMENT_CREATED), binaryContent, originalFilename, binaryContentSize);
    }

    public Annex executeImportAnnex() {
        LOG.trace("Executing 'Import Annex' use case...");
        Validate.notNull(leosPackage, ANNEX_PACKAGE_IS_REQUIRED);
        Validate.notNull(annex, "Annex template is required!");
        Validate.notNull(collaborators, "Annex collaborators are required!");
        Validate.notNull(annexNumber, ANNEX_NUMBER_IS_REQUIRED);
        Validate.notNull(purpose, ANNEX_PURPOSE_IS_REQUIRED);
        Validate.notNull(type, ANNEX_TYPE_IS_REQUIRED);
        
        final String actionMessage = actionMsgMap.get(ContextActionService.ANNEX_BLOCK_UPDATED);
        AnnexMetadata metadataDocument = (AnnexMetadata) annexDocument.getMetadataDocument();
        metadataDocument = metadataDocument
                .builder()
                .withPurpose(purpose)
                .withEeaRelevance(eeaRelevance)
                .withType(type)
                .withLanguage(language)
                .build();
        if (cloneProposal) {
            CloneDocumentMetadataVO cloneDocumentMetadataVO = new CloneDocumentMetadataVO(annexDocument.getRef(), originRef);
            annex = annexService.createClonedAnnexFromContent(leosPackage.getPath(), metadataDocument, cloneDocumentMetadataVO, actionMessage, annexDocument.getSource(), annexDocument.getName(), annexDocument.getBinaryFile(), annexDocument.getOriginalFilename(), annexDocument.getBinaryFileSize());
        } else {
            annex = annexService.createAnnexFromContent(leosPackage.getPath(), metadataDocument, actionMessage, annexDocument.getSource(), annexDocument.getName(), annexDocument.getBinaryFile(), annexDocument.getOriginalFilename(), annexDocument.getBinaryFileSize());
        }
        annex = securityService.updateCollaborators(annex.getMetadata().get().getRef(), annex.getId(), collaborators, Annex.class);
        return annexService.createVersion(annex.getId(), VersionType.INTERMEDIATE, actionMsgMap.get(ContextActionService.DOCUMENT_CREATED), annexDocument.getBinaryFile(), annexDocument.getOriginalFilename(), annexDocument.getBinaryFileSize());
    }

    public void executeUpdateAnnexMetadata() {
        LOG.trace("Executing 'Update annex metadata' use case...");
        Validate.notNull(purpose, ANNEX_PURPOSE_IS_REQUIRED);
        Validate.notNull(annexId, "Annex id is required!");
        Validate.notNull(versionType, "Version type is required!");

        annex = annexService.findAnnex(annexId, true);
        Option<AnnexMetadata> metadataOption = annex.getMetadata();
        Validate.isTrue(metadataOption.isDefined(), ANNEX_METADATA_IS_REQUIRED);

        // Updating only purpose at this time. other metadata needs to be set, if needed
        AnnexMetadata annexMetadata = metadataOption.get()
                .builder()
                .withPurpose(purpose)
                .withEeaRelevance(eeaRelevance)
                .build();
        annexService.updateAnnex(annex, annexMetadata, this.versionType, actionMsgMap.get(ContextActionService.METADATA_UPDATED), false);
    }

    public void executeUpdateAnnexIndex() {
        LOG.trace("Executing 'Update annex index' use case...");
        Validate.notNull(annexId, "Annex id is required!");
        Validate.notNull(index, "Annex index is required!");
        Validate.notNull(annexNumber, ANNEX_NUMBER_IS_REQUIRED);
        Validate.notNull(actionMsgMap, "Action Map is required");
        annex = annexService.findAnnex(annexId, true);
        Option<AnnexMetadata> metadataOption = annex.getMetadata();
        Validate.isTrue(metadataOption.isDefined(), ANNEX_METADATA_IS_REQUIRED);
        AnnexMetadata metadata = metadataOption.get();
        AnnexMetadata annexMetadata = metadata
                .builder()
                .withIndex(index)
                .withNumber(annexNumber)
                .build();
        byte[] binaryContent = annex.getBinaryContent();
        String originalFilename = annex.getOriginalFilename();
        String binaryContentSize = annex.getBinaryContentSize();
        if (binaryContent != null) {
            annexMetadata = annexMetadata.builder()
                    .withForeignAnnexNumber(annexNumber)
                    .build();
        }
        annex = annexService.updateAnnex(annex, annexMetadata, VersionType.MINOR, actionMsgMap.get(ContextActionService.ANNEX_METADATA_UPDATED), false,
                binaryContent, originalFilename, binaryContentSize);
    }

    public void executeUpdateAnnexStructure() {
        byte[] xmlContent = getContent(annex); //Use the content from template
        annex = annexService.findAnnex(annexId, true); //Get the existing annex document
        
        Option<AnnexMetadata> metadataOption = annex.getMetadata();
        Validate.isTrue(metadataOption.isDefined(), ANNEX_METADATA_IS_REQUIRED);
        AnnexMetadata metadata = metadataOption.get();
        AnnexMetadata annexMetadata = metadata
                .builder()
                .withPurpose(metadata.getPurpose())
                .withType(metadata.getType())
                .withTitle(metadata.getTitle())
                .withTemplate(template)
                .withDocVersion(metadata.getDocVersion())
                .withDocTemplate(template)
                .build();
        
        annex = annexService.updateAnnex(annex, xmlContent, annexMetadata, VersionType.INTERMEDIATE, actionMsgMap.get(ContextActionService.ANNEX_STRUCTURE_UPDATED), true);
    }
    
    private byte[] getContent(Annex annex) {
        final Content content = annex.getContent().getOrError(() -> "Annex content is required!");
        return content.getSource().getBytes();
    }

    public void executeCreateMilestone() {
        annex = annexService.findAnnex(annexId, true);
        byte[] binaryContent = annex.getBinaryContent();
        String originalFilename = annex.getOriginalFilename();
        String binaryContentSize = annex.getBinaryContentSize();
        List<String> milestoneComments = annex.getMilestoneComments();
        milestoneComments.add(milestoneComment);
        if (annex.getVersionType().equals(VersionType.MAJOR)) {
            annex = annexService.updateAnnexWithMilestoneComments(annex.getMetadata().get().getRef(), annex.getId(), milestoneComments, binaryContent, originalFilename, binaryContentSize);
            LOG.info("Major version {} already present. Updated only milestoneComment for [annex={}]", annex.getVersionLabel(), annex.getId());
        } else {
            annex = annexService.updateAnnexWithMilestoneComments(annex, milestoneComments, VersionType.MAJOR, versionComment, binaryContent, originalFilename, binaryContentSize);
            LOG.info("Created major version {} for [annex={}]", annex.getVersionLabel(), annex.getId());
        }
    }

    public String getUpdatedAnnexId() {
        return annex.getId();
    }
    
    public String getProposalId() {
        Proposal proposal = proposalService.findProposalByPackagePath(leosPackage.getPath());
        return proposal != null ? proposal.getId() : null;
    }

    public void useOriginRef(String originRef) {
        this.originRef = originRef;
    }

    public void useLanguage(String language) {
        this.language = language;
    }
}
