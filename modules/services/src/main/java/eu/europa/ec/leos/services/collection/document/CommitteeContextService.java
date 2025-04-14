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

import cool.graph.cuid.Cuid;
import eu.europa.ec.leos.domain.repository.Content;
import eu.europa.ec.leos.domain.repository.LeosPackage;
import eu.europa.ec.leos.domain.repository.common.VersionType;
import eu.europa.ec.leos.domain.repository.document.Annex;
import eu.europa.ec.leos.domain.repository.document.Opinion;
import eu.europa.ec.leos.domain.repository.document.Proposal;
import eu.europa.ec.leos.domain.repository.document.Resolution;
import eu.europa.ec.leos.domain.repository.document.XmlDocument;
import eu.europa.ec.leos.domain.repository.metadata.AnnexMetadata;
import eu.europa.ec.leos.domain.repository.metadata.OpinionMetadata;
import eu.europa.ec.leos.domain.repository.metadata.ResolutionMetadata;
import eu.europa.ec.leos.i18n.MessageHelper;
import eu.europa.ec.leos.repository.mapping.RepositoryPropertiesMapper;
import eu.europa.ec.leos.services.api.GenericDocumentApiService;
import eu.europa.ec.leos.services.document.ProposalService;
import eu.europa.ec.leos.services.processor.content.XmlContentProcessor;
import eu.europa.ec.leos.services.processor.node.XmlNodeConfigProcessor;
import eu.europa.ec.leos.services.processor.node.XmlNodeProcessor;
import eu.europa.ec.leos.services.store.PackageService;
import eu.europa.ec.leos.services.store.TemplateService;
import eu.europa.ec.leos.services.structure.lang.DocumentLanguageContext;
import eu.europa.ec.leos.services.support.XPathCatalog;
import eu.europa.ec.leos.services.support.url.CollectionIdsAndUrlsHolder;
import eu.europa.ec.leos.services.support.url.CollectionUrlBuilder;
import io.atlassian.fugue.Option;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

import static eu.europa.ec.leos.services.support.XmlHelper.DOC_FILE_NAME_SEPARATOR;

@Component
@Scope("prototype")
public class CommitteeContextService {

    private static final Logger LOG = LoggerFactory.getLogger(CommitteeContextService.class);
    private static final String DOCUMENT_PACKAGE_IS_REQUIRED = "Document package is required!";
    private static final String DOCUMENT_TEMPLATE_IS_REQUIRED = "Document template is required!";
    private static final String DOCUMENT_PURPOSE_IS_REQUIRED = "Document purpose is required!";
    private static final String DOCUMENT_METADATA_IS_REQUIRED = "Document metadata is required!";

    private final ProposalService proposalService;
    private final GenericDocumentApiService genericDocumentApiService;
    private final PackageService packageService;
    private final TemplateService templateService;
    private final XmlContentProcessor xmlContentProcessor;
    private final XmlNodeProcessor xmlNodeProcessor;
    private final XmlNodeConfigProcessor xmlNodeConfigProcessor;
    private final MessageHelper messageHelper;
    private final CollectionUrlBuilder urlBuilder;
    private final RepositoryPropertiesMapper repositoryPropertiesMapper;
    private XPathCatalog xPathCatalog;

    private LeosPackage leosPackage = null;
    private Resolution resolution;
    private Opinion opinion;
    private Annex bgd;
    private Class<? extends XmlDocument> documentType;
    private String versionComment;
    private String milestoneComment;
    private String purpose = null;

    private CollectionIdsAndUrlsHolder idsAndUrlsHolder;
    private final Map<ContextActionService, String> actionMsgMap;
    private DocumentLanguageContext documentLanguageContext;
    private String language;
    private boolean translated;
    private String packageRef = null;

    @Autowired
    CommitteeContextService(PackageService packageService,
                            ProposalService proposalService,
                            GenericDocumentApiService genericDocumentApiService,
                            TemplateService templateService,
                            XmlContentProcessor xmlContentProcessor,
                            XmlNodeProcessor xmlNodeProcessor,
                            XmlNodeConfigProcessor xmlNodeConfigProcessor,
                            MessageHelper messageHelper, CollectionUrlBuilder urlBuilder,
                            XPathCatalog xPathCatalog,
                            RepositoryPropertiesMapper repositoryPropertiesMapper,
                            DocumentLanguageContext documentLanguageContext) {
        this.packageService = packageService;
        this.proposalService = proposalService;
        this.genericDocumentApiService = genericDocumentApiService;
        this.templateService = templateService;
        this.xmlContentProcessor = xmlContentProcessor;
        this.xmlNodeProcessor = xmlNodeProcessor;
        this.xmlNodeConfigProcessor = xmlNodeConfigProcessor;
        this.messageHelper = messageHelper;
        this.urlBuilder = urlBuilder;
        this.actionMsgMap = new EnumMap<>(ContextActionService.class);
        this.xPathCatalog = xPathCatalog;
        this.repositoryPropertiesMapper = repositoryPropertiesMapper;
        this.documentLanguageContext = documentLanguageContext;
    }

    public void usePackage(LeosPackage leosPackage) {
        Validate.notNull(leosPackage, DOCUMENT_PACKAGE_IS_REQUIRED);
        LOG.trace("Using Bill package... [id={}, path={}]", leosPackage.getId(), leosPackage.getPath());
        this.leosPackage = leosPackage;
    }

    public void useResolutionTemplate(Resolution resolution) {
        Validate.notNull(resolution, DOCUMENT_TEMPLATE_IS_REQUIRED);
        LOG.trace("Using Resolution template... [id={}, name={}]", resolution.getId(), resolution.getName());
        this.resolution = resolution;
    }

    public void useOpinionTemplate(Opinion opinion) {
        Validate.notNull(opinion, DOCUMENT_TEMPLATE_IS_REQUIRED);
        LOG.trace("Using Opinion template... [id={}, name={}]", opinion.getId(), opinion.getName());
        this.opinion = opinion;
    }

    public void useDocumentType(Class<? extends XmlDocument> documentType) {
     this.documentType = documentType;
    }

    public void useBGDTemplate(Annex bgd) {
        Validate.notNull(bgd, DOCUMENT_TEMPLATE_IS_REQUIRED);
        LOG.trace("Using BGD template... [id={}, name={}]", bgd.getId(), bgd.getName());
        this.bgd = bgd;
    }

    public void useActionMessage(ContextActionService action, String actionMsg) {
        Validate.notNull(actionMsg, "Action message is required!");
        Validate.notNull(action, "Context Action not found! [name=%s]", action);

        LOG.trace("Using action message... [action={}, name={}]", action, actionMsg);
        actionMsgMap.put(action, actionMsg);
    }

    public void useActionMessageMap(Map<ContextActionService, String> messages) {
        Validate.notNull(messages, "Action message map is required!");

        actionMsgMap.putAll(messages);
    }

    public void usePurpose(String purpose) {
        Validate.notNull(purpose, DOCUMENT_PURPOSE_IS_REQUIRED);
        LOG.trace("Using Bill purpose... [purpose={}]", purpose);
        this.purpose = purpose;
    }

    public void useVersionComment(String comment) {
        Validate.notNull(comment, "Version comment is required!");
        this.versionComment = comment;
    }

    public void useMilestoneComment(String milestoneComment) {
        Validate.notNull(milestoneComment, "milestoneComment is required!");
        this.milestoneComment = milestoneComment;
    }
    
    public void useIdsAndUrlsHolder(CollectionIdsAndUrlsHolder idsAndUrlsHolder) {
        Validate.notNull(idsAndUrlsHolder, "idsAndUrlsHolder is required!");
        this.idsAndUrlsHolder = idsAndUrlsHolder;
    }

    public void usePackageRef(String packageRef) {
        this.packageRef = packageRef;
    }

    public Resolution executeCreateResolution() {
        LOG.trace("Executing 'Create Resolution' use case...");
        Validate.notNull(leosPackage, DOCUMENT_PACKAGE_IS_REQUIRED);
        Validate.notNull(resolution, DOCUMENT_TEMPLATE_IS_REQUIRED);

        Option<ResolutionMetadata> metadataOption = resolution.getMetadata();
        Validate.isTrue(metadataOption.isDefined(), DOCUMENT_METADATA_IS_REQUIRED);
        Validate.notNull(purpose, DOCUMENT_PURPOSE_IS_REQUIRED);

        String ref = generateDocumentReference(getResolutionContent(resolution), metadataOption.get().getLanguage());
        ResolutionMetadata metadata = metadataOption.get()
                .builder()
                .withPurpose(purpose)
                .withPackageRef(packageRef)
                .withRef(ref)
                .build();

        Resolution resolutionCreated = genericDocumentApiService.createDocument(resolution.getId(), leosPackage.getPath(), metadata,
                actionMsgMap.get(ContextActionService.METADATA_UPDATED),
                getResolutionContent(resolution), ref, Resolution.class);
        return resolutionCreated;
    }

    public Opinion executeCreateOpinion() {
        LOG.trace("Executing 'Create Opinion' use case...");
        Validate.notNull(leosPackage, DOCUMENT_PACKAGE_IS_REQUIRED);
        Validate.notNull(opinion, DOCUMENT_TEMPLATE_IS_REQUIRED);

        Option<OpinionMetadata> metadataOption = opinion.getMetadata();
        Validate.isTrue(metadataOption.isDefined(), DOCUMENT_METADATA_IS_REQUIRED);
        Validate.notNull(purpose, DOCUMENT_PURPOSE_IS_REQUIRED);

        String ref = generateDocumentReference(getContent(opinion), metadataOption.get().getLanguage());
        OpinionMetadata metadata = metadataOption.get()
                .builder()
                .withPurpose(purpose)
                .withPackageRef(packageRef)
                .withRef(ref)
                .build();

        Opinion opinionCreated = genericDocumentApiService.createDocument(opinion.getId(), leosPackage.getPath(), metadata,
                actionMsgMap.get(ContextActionService.METADATA_UPDATED),
                getContent(opinion), ref, Opinion.class);
        return opinionCreated;
    }

    public Annex executeCreateBackgroundDocument() {
        LOG.trace("Executing 'Create BGD' use case...");
        Validate.notNull(leosPackage, DOCUMENT_PACKAGE_IS_REQUIRED);
        Validate.notNull(bgd, DOCUMENT_TEMPLATE_IS_REQUIRED);

        Option<AnnexMetadata> metadataOption = bgd.getMetadata();
        Validate.isTrue(metadataOption.isDefined(), DOCUMENT_METADATA_IS_REQUIRED);
        Validate.notNull(purpose, DOCUMENT_PURPOSE_IS_REQUIRED);

        String ref = generateDocumentReference(getContent(bgd), metadataOption.get().getLanguage());
        AnnexMetadata metadata = metadataOption.get()
                .builder()
                .withPurpose(purpose)
                .withPackageRef(packageRef)
                .withRef(ref)
                .build();

        Annex annexCreated = genericDocumentApiService.createDocument(bgd.getId(), leosPackage.getPath(), metadata,
                actionMsgMap.get(ContextActionService.METADATA_UPDATED),
                getContent(bgd), ref, Annex.class);
        return annexCreated;
    }

    public void executeUpdateOpinion() {
        LOG.trace("Executing 'Update committeeDocument' use case...");
        Validate.notNull(leosPackage, DOCUMENT_PACKAGE_IS_REQUIRED);

        Opinion opinion = genericDocumentApiService.findDocumentByPackagePath(leosPackage.getPath(), Opinion.class);
        if(opinion != null) {
            Option<OpinionMetadata> metadataOption = opinion.getMetadata();
            Validate.isTrue(metadataOption.isDefined(), DOCUMENT_METADATA_IS_REQUIRED);
            Validate.notNull(purpose, DOCUMENT_PURPOSE_IS_REQUIRED);
            OpinionMetadata metadata = metadataOption.get()
                    .builder()
                    .withPurpose(purpose)
                    .build();
            genericDocumentApiService.updateDocument(opinion, metadata, VersionType.MINOR,
                    actionMsgMap.get(ContextActionService.METADATA_UPDATED), Opinion.class);
        }
    }

    public void executeUpdateResolution() {
        LOG.trace("Executing 'Update committeeDocument' use case...");
        Validate.notNull(leosPackage, DOCUMENT_PACKAGE_IS_REQUIRED);

        Resolution resolution = genericDocumentApiService.findDocumentByPackagePath(leosPackage.getPath(), Resolution.class);
        if(resolution != null) {
            Option<ResolutionMetadata> metadataOption = resolution.getMetadata();
            Validate.isTrue(metadataOption.isDefined(), DOCUMENT_METADATA_IS_REQUIRED);
            Validate.notNull(purpose, DOCUMENT_PURPOSE_IS_REQUIRED);
            ResolutionMetadata metadata = metadataOption.get()
                    .builder()
                    .withPurpose(purpose)
                    .build();
            genericDocumentApiService.updateDocument(resolution, metadata, VersionType.MINOR,
                    actionMsgMap.get(ContextActionService.METADATA_UPDATED), Resolution.class);
        }
    }

/*    public void executeCreateMilestone() {
        Bill billByPackagePath = billService.findBillByPackagePath(leosPackage.getPath());
        if (billByPackagePath != null) {
            List<String> milestoneComments = billByPackagePath.getMilestoneComments();
            milestoneComments.add(milestoneComment);
            if (billByPackagePath.getVersionType().equals(VersionType.MAJOR)) {
                billByPackagePath = billService.updateBillWithMilestoneComments(billByPackagePath.getMetadata().get().getRef(), billByPackagePath.getId(), milestoneComments);
                LOG.info("Major version {} already present. Updated only milestoneComment for [bill={}]", billByPackagePath.getVersionLabel(), billByPackagePath.getId());
            } else {
                billByPackagePath = billService.updateBillWithMilestoneComments(billByPackagePath, milestoneComments, VersionType.MAJOR, versionComment);
                LOG.info("Created major version {} for [bill={}]", billByPackagePath.getVersionLabel(), billByPackagePath.getId());
            }
        }

        final List<Annex> annexes = packageService.findDocumentsByPackagePath(leosPackage.getPath(), Annex.class, false);
        annexes.forEach(annex -> {
            AnnexContextService annexContext = annexContextProvider.get();
            annexContext.useAnnexId(annex.getId());
            annexContext.useVersionComment(versionComment);
            annexContext.useMilestoneComment(milestoneComment);
            annexContext.executeCreateMilestone();
        });
    }*/

    public String getProposalId() {
        Proposal proposal = proposalService.findProposalByPackagePath(leosPackage.getPath());
        return proposal != null ? proposal.getId() : null;
    }

    private byte[] getResolutionContent(Resolution resolution) {
        final Content content = resolution.getContent().getOrError(() -> "Resolution content is required!");
        return content.getSource().getBytes();
    }

    private byte[] getOpinionContent(Opinion opinion) {
        final Content content = opinion.getContent().getOrError(() -> "Opinion content is required!");
        return content.getSource().getBytes();
    }

    private byte[] getContent(XmlDocument document) {
        final Content content = document.getContent().getOrError(() -> "Document content is required!");
        return content.getSource().getBytes();
    }

    public void useLanguage(String language) {
        this.language = language;
    }

    public void useTranslated(boolean translated) {
        this.translated = translated;
    }

    private String generateDocumentReference(byte[] content, String language) {
        String docName = xmlContentProcessor.getDocReference(content);
        return docName.concat(DOC_FILE_NAME_SEPARATOR).concat(Cuid.createCuid())
                .concat(DOC_FILE_NAME_SEPARATOR).concat(language.toLowerCase());
    }
}
