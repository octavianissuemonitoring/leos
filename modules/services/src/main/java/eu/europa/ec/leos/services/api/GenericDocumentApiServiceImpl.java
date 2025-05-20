package eu.europa.ec.leos.services.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.common.base.Stopwatch;
import com.sun.istack.NotNull;
import eu.europa.ec.leos.domain.common.TocMode;
import eu.europa.ec.leos.domain.repository.Content;
import eu.europa.ec.leos.domain.repository.LeosCategoryClass;
import eu.europa.ec.leos.domain.repository.common.VersionType;
import eu.europa.ec.leos.domain.repository.document.Bill;
import eu.europa.ec.leos.domain.repository.document.FinancialStatement;
import eu.europa.ec.leos.domain.repository.document.LeosDocument;
import eu.europa.ec.leos.domain.repository.document.Proposal;
import eu.europa.ec.leos.domain.repository.document.XmlDocument;
import eu.europa.ec.leos.domain.repository.metadata.LeosMetadata;
import eu.europa.ec.leos.domain.repository.metadata.ProposalMetadata;
import eu.europa.ec.leos.domain.vo.CloneProposalMetadataVO;
import eu.europa.ec.leos.domain.vo.SearchMatchVO;
import eu.europa.ec.leos.i18n.MessageHelper;
import eu.europa.ec.leos.integration.rest.UserJSON;
import eu.europa.ec.leos.model.action.VersionVO;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.model.xml.Element;
import eu.europa.ec.leos.repository.LeosRepository;
import eu.europa.ec.leos.repository.store.PackageRepository;
import eu.europa.ec.leos.security.LeosPermission;
import eu.europa.ec.leos.security.LeosPermissionAuthorityMapHelper;
import eu.europa.ec.leos.security.SecurityContext;
import eu.europa.ec.leos.security.TokenService;
import eu.europa.ec.leos.services.clone.CloneContext;
import eu.europa.ec.leos.services.delegates.ComparisonDelegateAPI;
import eu.europa.ec.leos.services.document.DocumentContentService;
import eu.europa.ec.leos.services.document.ProposalService;
import eu.europa.ec.leos.services.document.util.DocumentVOProvider;
import eu.europa.ec.leos.services.document.util.DocumentViewService;
import eu.europa.ec.leos.services.dto.request.Position;
import eu.europa.ec.leos.services.dto.response.DocumentViewResponse;
import eu.europa.ec.leos.services.dto.response.SaveElementResponse;
import eu.europa.ec.leos.services.dto.response.TocAndAncestorsResponse;
import eu.europa.ec.leos.services.dto.response.VersionInfoVO;
import eu.europa.ec.leos.services.exception.NotFoundException;
import eu.europa.ec.leos.services.export.ExportDW;
import eu.europa.ec.leos.services.export.ExportLW;
import eu.europa.ec.leos.services.export.ExportOptions;
import eu.europa.ec.leos.services.export.ExportService;
import eu.europa.ec.leos.services.export.ExportVersions;
import eu.europa.ec.leos.services.export.FileHelper;
import eu.europa.ec.leos.services.numbering.NumberService;
import eu.europa.ec.leos.services.processor.ElementProcessor;
import eu.europa.ec.leos.services.processor.content.XmlContentProcessor;
import eu.europa.ec.leos.services.processor.node.XmlNodeConfigProcessor;
import eu.europa.ec.leos.services.processor.node.XmlNodeProcessor;
import eu.europa.ec.leos.services.request.ReplaceAllMatchRequest;
import eu.europa.ec.leos.services.request.ReplaceMatchRequest;
import eu.europa.ec.leos.services.request.SaveAfterReplaceRequest;
import eu.europa.ec.leos.services.response.DocumentConfigResponse;
import eu.europa.ec.leos.services.response.EditElementResponse;
import eu.europa.ec.leos.services.search.SearchService;
import eu.europa.ec.leos.services.store.PackageService;
import eu.europa.ec.leos.services.structure.StructureContext;
import eu.europa.ec.leos.services.structure.lang.DocumentLanguageContext;
import eu.europa.ec.leos.services.structure.lang.LanguageGroupService;
import eu.europa.ec.leos.services.structure.lang.LanguageMapHolder;
import eu.europa.ec.leos.services.structure.profile.ProfileService;
import eu.europa.ec.leos.services.support.VersionsUtil;
import eu.europa.ec.leos.services.support.XmlHelper;
import eu.europa.ec.leos.services.template.TemplateConfigurationService;
import eu.europa.ec.leos.services.tracking.TrackChangesContext;
import eu.europa.ec.leos.services.user.UserHelper;
import eu.europa.ec.leos.services.user.UserService;
import eu.europa.ec.leos.services.utils.LanguageMapUtils;
import eu.europa.ec.leos.services.utils.StructureConfigUtils;
import eu.europa.ec.leos.services.validation.ValidationService;
import eu.europa.ec.leos.vo.light.Profile;
import eu.europa.ec.leos.vo.response.FavouritePackageResponse;
import eu.europa.ec.leos.vo.response.RecentPackageResponse;
import eu.europa.ec.leos.vo.structure.AlternateConfig;
import eu.europa.ec.leos.vo.structure.Attribute;
import eu.europa.ec.leos.vo.structure.Level;
import eu.europa.ec.leos.vo.structure.NumberingConfig;
import eu.europa.ec.leos.vo.structure.RefConfig;
import eu.europa.ec.leos.vo.structure.TocItem;
import eu.europa.ec.leos.vo.structure.TocItemType;
import eu.europa.ec.leos.vo.structure.TocItemTypeName;
import eu.europa.ec.leos.vo.toc.TableOfContentItemVO;
import io.atlassian.fugue.Maybe;
import io.atlassian.fugue.Option;
import io.atlassian.fugue.Pair;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.inject.Provider;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static eu.europa.ec.leos.services.processor.content.TableOfContentProcessor.getTagValueFromTocItemVo;
import static eu.europa.ec.leos.services.processor.node.XmlNodeConfigProcessor.createValueMap;
import static eu.europa.ec.leos.services.support.XmlHelper.ARTICLE;
import static eu.europa.ec.leos.services.support.XmlHelper.BLOCK;
import static eu.europa.ec.leos.services.support.XmlHelper.CONTENT;
import static eu.europa.ec.leos.services.support.XmlHelper.CROSSHEADING;
import static eu.europa.ec.leos.services.support.XmlHelper.INDENT;
import static eu.europa.ec.leos.services.support.XmlHelper.LEVEL;
import static eu.europa.ec.leos.services.support.XmlHelper.LIST;
import static eu.europa.ec.leos.services.support.XmlHelper.MAIN_BODY;
import static eu.europa.ec.leos.services.support.XmlHelper.PARAGRAPH;
import static eu.europa.ec.leos.services.support.XmlHelper.POINT;
import static eu.europa.ec.leos.services.support.XmlHelper.SUBPARAGRAPH;
import static eu.europa.ec.leos.services.support.XmlHelper.SUBPOINT;
import static eu.europa.ec.leos.services.support.XmlHelper.XML_DOC_EXT;

@Service
public class GenericDocumentApiServiceImpl implements GenericDocumentApiService {
    private static final Logger LOG = LoggerFactory.getLogger(GenericDocumentApiServiceImpl.class);

    private static final String PROPOSAL = "Proposal_";
    private static final String METADATA_IS_REQUIRED = "Metadata is required!";

    private final PackageRepository packageRepository;
    private final LeosRepository leosRepository;
    private final ElementProcessor elementProcessor;
    private final XmlContentProcessor xmlContentProcessor;
    private final XmlNodeProcessor xmlNodeProcessor;
    private final XmlNodeConfigProcessor xmlNodeConfigProcessor;
    private final PackageService packageService;
    private final ProposalService proposalService;
    private final DocumentContentService documentContentService;
    private final ValidationService validationService;
    private final TemplateConfigurationService templateConfigurationService;
    private final SearchService searchService;
    private final DocumentViewService documentViewService;
    protected final NumberService numberService;
    private final Provider<StructureContext> structureContextProvider;
    private final Provider<CloneContext> cloneContextProvider;
    private final SecurityContext securityContext;
    private final MessageHelper messageHelper;
    private final UserHelper userHelper;
    private final LeosPermissionAuthorityMapHelper leosPermissionAuthorityMapHelper;
    private final DocumentVOProvider documentVOProvider;
    private final ComparisonDelegateAPI<XmlDocument> comparisonDelegate;
    private final ExportService exportService;
    private final UserService userService;
    private final LanguageGroupService languageGroupService;
    private final DocumentLanguageContext documentLanguageContext;
    private final TokenService tokenService;
    private final ProfileService profileService;
    private Provider<StructureContext> structureContext;
    protected final TrackChangesContext trackChangesContext;
    private final Properties applicationProperties;

    @Autowired
    public GenericDocumentApiServiceImpl(@NotNull LeosRepository leosRepository,
                                         @NotNull PackageRepository packageRepository,
                                         @NotNull ElementProcessor elementProcessor,
                                         @NotNull XmlContentProcessor xmlContentProcessor,
                                         @NotNull XmlNodeProcessor xmlNodeProcessor,
                                         @NotNull XmlNodeConfigProcessor xmlNodeConfigProcessor,
                                         @NotNull PackageService packageService,
                                         @NotNull ProposalService proposalService,
                                         @NotNull DocumentContentService documentContentService,
                                         @NotNull ValidationService validationService,
                                         @NotNull TemplateConfigurationService templateConfigurationService,
                                         @NotNull SearchService searchService,
                                         @NotNull DocumentViewService documentViewService,
                                         @NotNull Provider<StructureContext> structureContextProvider,
                                         @NotNull Provider<CloneContext> cloneContextProvider,
                                         @NotNull SecurityContext securityContext,
                                         @NotNull MessageHelper messageHelper,
                                         @NotNull UserHelper userHelper,
                                         @NotNull LeosPermissionAuthorityMapHelper leosPermissionAuthorityMapHelper,
                                         @NotNull DocumentVOProvider documentVOProvider,
                                         @NotNull ComparisonDelegateAPI<XmlDocument> comparisonDelegate,
                                         @NotNull ExportService exportService,
                                         @NotNull UserService userService,
                                         @NotNull Properties applicationProperties,
                                         @NotNull LanguageGroupService languageGroupService,
                                         @NotNull DocumentLanguageContext documentLanguageContext,
                                         @NotNull TokenService tokenService,
                                         @NotNull ProfileService profileService,
                                         @NotNull Provider<StructureContext> structureContext,
                                         @NotNull TrackChangesContext trackChangesContext,
                                         @NotNull NumberService numberService) {
        this.packageRepository = Objects.requireNonNull(packageRepository);
        this.leosRepository = Objects.requireNonNull(leosRepository);
        this.elementProcessor = Objects.requireNonNull(elementProcessor);
        this.xmlContentProcessor = Objects.requireNonNull(xmlContentProcessor);
        this.xmlNodeProcessor = Objects.requireNonNull(xmlNodeProcessor);
        this.xmlNodeConfigProcessor = Objects.requireNonNull(xmlNodeConfigProcessor);
        this.packageService = Objects.requireNonNull(packageService);
        this.proposalService = Objects.requireNonNull(proposalService);
        this.documentContentService = Objects.requireNonNull(documentContentService);
        this.validationService = Objects.requireNonNull(validationService);
        this.templateConfigurationService = Objects.requireNonNull(templateConfigurationService);
        this.searchService = Objects.requireNonNull(searchService);
        this.documentViewService = Objects.requireNonNull(documentViewService);
        this.structureContextProvider = Objects.requireNonNull(structureContextProvider);
        this.cloneContextProvider = Objects.requireNonNull(cloneContextProvider);
        this.securityContext = Objects.requireNonNull(securityContext);
        this.messageHelper = Objects.requireNonNull(messageHelper);
        this.userHelper = Objects.requireNonNull(userHelper);
        this.leosPermissionAuthorityMapHelper = Objects.requireNonNull(leosPermissionAuthorityMapHelper);
        this.documentVOProvider = Objects.requireNonNull(documentVOProvider);
        this.comparisonDelegate = Objects.requireNonNull(comparisonDelegate);
        this.exportService = exportService;
        this.userService = userService;
        this.applicationProperties = applicationProperties;
        this.documentLanguageContext = documentLanguageContext;
        this.languageGroupService = languageGroupService;
        this.tokenService = tokenService;
        this.profileService = profileService;
        this.structureContext = structureContext;
        this.trackChangesContext = trackChangesContext;
        this.numberService = numberService;
    }

    @Override
    public DocumentViewResponse getDocumentByRef(@NotNull String docRef) throws NotFoundException {
        return Optional.ofNullable(this.findDocumentByRef(XmlDocument.class, docRef))
                .map(doc -> this.documentViewService.getDocumentView(doc))
                .orElseThrow(
                        () -> new NotFoundException(String.format("Not document found with %s reference", docRef)));
    }

    @Override
    public List<VersionVO> saveDocument(String documentRef, VersionType versionType, String versionComment) {
        XmlDocument document = this.findDocumentByRef(documentRef);
        document = this.leosRepository.findDocumentById(document.getId(), XmlDocument.class, true);
        LeosMetadata metadata = this.getDocMetadata(document);
        byte[] content = this.getDocumentContent(document);
        document = this.leosRepository.updateDocument(document.getId(), metadata, content, versionType, versionComment,
                XmlDocument.class);
        documentViewService.updateProposalAsync(document);
        return this.getMajorVersionsData(documentRef, 0, 1);
    }

    @Override
    public boolean uploadDocument(String documentRef, VersionType versionType, String versionComment, byte[] updatedDocContent) {
        XmlDocument document = this.findDocumentByRef(documentRef);
        document = this.leosRepository.findDocumentById(document.getId(), XmlDocument.class, true);
        LeosMetadata metadata = this.getDocMetadata(document);
        document = this.leosRepository.updateDocument(document.getId(), metadata, updatedDocContent, versionType, versionComment,
                XmlDocument.class);
        documentViewService.updateProposalAsync(document);
        return true;
    }

    @Override
    public List<TocItem> getTocItems(@NotNull String docRef) {
        XmlDocument document = this.findDocumentByRef(docRef);
        String docTemplate = this.getDocTemplate(document);
        this.getStructureContext().useDocumentTemplate(docTemplate);
        return this.getStructureContext().getTocItems();
    }

    @Override
    public Profile getProfile(@NotNull XmlDocument document, String clientContextToken) {
        if (org.apache.commons.lang3.StringUtils.isNotBlank(clientContextToken) && tokenService.validateClientContextToken(clientContextToken)) {
            LeosMetadata documentMetadata = document.getMetadata().get();
            return profileService.getProfile(tokenService.extractUserSystemNameFromToken(clientContextToken),
                    documentMetadata.getLanguage());
        } else {
            return null;
        }
    }

    @Override
    public DocumentConfigResponse getDocumentConfig(@NotNull XmlDocument document, @NotNull StructureContext structure,
                                                    String clientContextToken) {
        structure.useDocumentTemplate(this.getDocTemplate(document));
        this.populateCloneProposalMetadata(document);
        LeosMetadata documentMetadata = document.getMetadata().get();
        List<LeosMetadata> documentsMetadataList = packageService.getDocumentsMetadata(documentMetadata.getRef());
        List<NumberingConfig> numberConfigs = structure.getNumberingConfigs();
        List<TocItem> tocItems = structure.getTocItems();
        List<AlternateConfig> alternateConfigs = structure.getAlternateConfigs();
        List<RefConfig> refConfigs = structure.getRefConfigs();
        Map<TocItemTypeName, List<Level>> listNumberConfigJsonArray = StructureConfigUtils.getNumberingConfigsFromTocItem(numberConfigs, tocItems, XmlHelper.POINT, documentMetadata.getLanguage());
        Map<String, Attribute> articleTypesConfig = getArticleTypesAttributes(tocItems);
        Proposal proposal = this.getDocProposal(document);
        // Note: proposal can be null in cases of leos light scenarios
        ProposalMetadata proposalMetadata = proposal != null ? proposal.getMetadata().getOrNull() : null;
        boolean isClonedProposal = proposal != null && proposal.isClonedProposal();
        languageGroupService.getLanguageMap();
        String langGroup = LanguageMapUtils.getLanguageGroup(LanguageMapHolder.getLanguageMap(), documentMetadata.getLanguage());
        String contextRole = null;
        Profile profile = null;
        if (org.apache.commons.lang3.StringUtils.isNotBlank(clientContextToken) && tokenService.validateClientContextToken(clientContextToken)) {
            contextRole = tokenService.extractUserRoleFromToken(clientContextToken);
            profile = profileService.getProfile(tokenService.extractUserSystemNameFromToken(clientContextToken),
                    documentMetadata.getLanguage());
        }

        return new DocumentConfigResponse(
                documentsMetadataList,
                numberConfigs,
                tocItems,
                alternateConfigs,
                refConfigs,
                listNumberConfigJsonArray,
                articleTypesConfig,
                documentMetadata.getRef(),
                proposalMetadata,
                structure.getTocRules(),
                document.isTrackChangesEnabled(),
                true,
                isClonedProposal,
                langGroup,
                documentMetadata.getLanguage(),
                profile,
                contextRole
        );
    }

    @Override
    public DocumentConfigResponse getDocumentConfig(@NotNull String docRef) {
        XmlDocument document = this.findDocumentByRef(docRef);
        StructureContext structure = this.getStructureContext();
        return getDocumentConfig(document, structure, null);
    }

    // ------------- VERSION METHODS
    // TODO Refactor to a documentVersioningService

    @Override
    public DocumentViewResponse getVersion(@NotNull String versionId) {
        XmlDocument document = this.findDocumentById(versionId);
        List<LeosPermission> userPermissions = this.securityContext.getPermissions(document);
        String versionContent = this.documentContentService.getDocumentAsHtml(document, "", userPermissions);
        VersionInfoVO versionInfoVO = this.documentViewService.getVersionInfo(document);
        String reference = this.getDocReference(document);
        return new DocumentViewResponse(reference, versionContent, versionInfoVO, null, null);
    }

    @Override
    public byte[] getXmlContent(@NotNull String versionId) {
        XmlDocument document = this.findDocumentById(versionId);
        return document.getContent().get().getSource().getBytes();
    }

    @Override
    public <D extends XmlDocument> D findDocumentByPackagePath(String packagePath, Class<D> type) {
        LOG.trace("Finding document by package path... [path={}]", packagePath);
        List<D> docs = packageRepository.findDocumentsByPackagePath(packagePath, type,false);
        if (!docs.isEmpty()) {
            return (D) findDocumentById(docs.get(0).getId());
        }
        return null;
    }

    @Override
    public void updateDocument(XmlDocument xmlDocument, LeosMetadata metadata, VersionType versionType, String comment,
                               Class type) {
        LOG.trace("Updating document... [id={}, updatedMetadata={}]", xmlDocument.getId(), metadata);
        Stopwatch stopwatch = Stopwatch.createStarted();
        byte[] updatedBytes = updateDataInXml(getContent(xmlDocument), metadata);

        xmlDocument = (XmlDocument) leosRepository.updateDocument(xmlDocument.getId(), metadata, updatedBytes, versionType, comment, type);
        //call validation on document with updated content
        validationService.validateDocumentAsync(documentVOProvider.createDocumentVO(xmlDocument,
                xmlDocument.getContent().get().getSource().getBytes()));

        LOG.trace("Updated document ...({} milliseconds)", stopwatch.elapsed(TimeUnit.MILLISECONDS));
    }

    @Override
    public DocumentViewResponse showCleanVersion(String documentRef) {
        final XmlDocument document = this.findDocumentByRef(documentRef);
        final String versionContent = documentContentService.getCleanDocumentAsHtml(document, "",
                securityContext.getPermissions(document));
        VersionInfoVO versionInfoVO = this.documentViewService.getVersionInfo(document);
        return new DocumentViewResponse(versionContent, versionInfoVO);
    }

    @Override
    public void finaliseDocument(String documentRef) throws Exception {
        final XmlDocument xmlDocument = this.findDocumentByRef(documentRef);
        byte[] xmlContent = xmlContentProcessor.cleanSoftActions(xmlDocument.getContent().get().getSource().getBytes());
        xmlContent = xmlContentProcessor.cleanTrackChanges(xmlContent);
        this.leosRepository.updateDocument(
                xmlDocument.getId(),
                xmlContent,
                VersionType.MINOR,
                messageHelper.getMessage("operation.document.finalised"),
                XmlDocument.class
        );
    }

    @Override
    public byte[] downloadCleanVersion(String documentRef) {
        byte[] cleanVersion = new byte[0];
        FinancialStatement document = this.findDocumentByRef(FinancialStatement.class, documentRef);
        Stopwatch stopwatch = Stopwatch.createStarted();
        Proposal proposal = this.documentViewService.getProposalFromPackage(document);
        String proposalId = proposal.getId();
        if (proposal.isClonedProposal()) {
            try {
                final String jobFileName =
                        PROPOSAL + proposalId + "_AKN2LW_CLEAN_" + System.currentTimeMillis() + ".docx";
                ExportOptions exportOptions = new ExportLW(ExportOptions.Output.PDF, FinancialStatement.class, false,
                        true);
                exportOptions.setExportVersions(new ExportVersions(null, document));
                exportOptions.setWithCoverPage(false);
                exportService.createDocumentPackage(jobFileName, proposalId, exportOptions, securityContext.getUser());
            } catch (Exception e) {
                LOG.error("Unexpected error occurred while using ExportService", e);
            }
        } else {
            try {
                final String jobFileName =
                        PROPOSAL + proposalId + "_AKN2DW_CLEAN_" + System.currentTimeMillis() + ".docx";
                ExportOptions exportOptions = new ExportDW(ExportOptions.Output.WORD, FinancialStatement.class, false,
                        true);
                exportOptions.setExportVersions(new ExportVersions<FinancialStatement>(null, document));
                cleanVersion = exportService.createDocuWritePackage(
                        FileHelper.getReplacedExtensionFilename(jobFileName, "zip"), proposalId, exportOptions);
            } catch (Exception e) {
                LOG.error("Unexpected error occurred while using ExportService", e);
            }
        }
        LOG.info(
                "The actual version of CLEANED FinancialStatement for proposal {}, downloaded in {} milliseconds ({} sec)",
                proposalId, stopwatch.elapsed(TimeUnit.MILLISECONDS), stopwatch.elapsed(TimeUnit.SECONDS));
        return cleanVersion;
    }

    @Override
    public List<VersionVO> getMajorVersionsData(@NotNull String docRef, int pageIndex, int pageSize) {
        List<XmlDocument> majorVersions = this.leosRepository.findAllMajors(XmlDocument.class, docRef, pageIndex,
                pageSize);
        List<VersionVO> versions = VersionsUtil.buildVersionVO(majorVersions, messageHelper);

        for (VersionVO version : versions) {
            version.setCreatedBy(userHelper.convertToPresentation(version.getUsername()));
        }
        return versions;
    }

    @Override
    public List<VersionVO> searchVersions(@NotNull String docRef, String authorKey, String versionType) {
        List<String> authorLogins = new ArrayList<>();
        if (StringUtils.hasText(authorKey)) {
            List<UserJSON> users = userService.searchUsersByKey(authorKey);
            authorLogins = users.stream().map(user -> user.getLogin()).collect(Collectors.toList());
        }
        List<XmlDocument> foundVersions = this.leosRepository.searchVersions(XmlDocument.class, docRef, authorLogins,
                versionType);
        List<VersionVO> versions = VersionsUtil.buildVersionVO(foundVersions, messageHelper);

        for (VersionVO version : versions) {
            version.setCreatedBy(userHelper.convertToPresentation(version.getUsername()));
        }
        return versions;
    }

    @Override
    public int countMajorVersionsData(@NotNull String docRef) {
        return this.leosRepository.findAllMajorsCount(XmlDocument.class, docRef);
    }

    @Override
    public List<VersionVO> getIntermediateVersionsData(String documentRef, String currIntVersion, int pageIndex,
                                                       int pageSize) {
        return VersionsUtil.buildVersionResponse(
                this.leosRepository.findAllMinorsForIntermediate(XmlDocument.class, documentRef,
                        currIntVersion, pageIndex, pageSize), messageHelper, userHelper);
    }

    @Override
    public int countIntermediateVersionsData(String documentRef, String currIntVersion) {
        return this.leosRepository.findAllMinorsCountForIntermediate(XmlDocument.class, documentRef, currIntVersion);
    }

    @Override
    public List<VersionVO> getRecentMinorVersions(@NotNull String docRef, int pageIndex, int pageSize) {
        XmlDocument document = this.findDocumentByRef(docRef);
        LeosDocument latestVersion = this.leosRepository.findLatestMajorVersionById(XmlDocument.class, document.getId(),
                docRef);
        List<XmlDocument> versionDocs = this.leosRepository.findRecentMinorVersions(XmlDocument.class, docRef,
                latestVersion.getCmisVersionLabel(), pageIndex,
                pageSize);
        return VersionsUtil.buildVersionResponse(versionDocs, messageHelper, userHelper);
    }

    @Override
    public int countRecentMinorVersions(@NotNull String docRef) {
        XmlDocument document = this.findDocumentByRef(docRef);
        LeosDocument latestVersion = this.leosRepository.findLatestMajorVersionById(XmlDocument.class, document.getId(),
                docRef);
        return this.leosRepository.findRecentMinorVersionsCount(XmlDocument.class, docRef,
                latestVersion.getCmisVersionLabel());
    }

    @Override
    public DocumentViewResponse restoreToVersion(@NotNull String docRef,
                                                 @NotNull String versionId) {
        XmlDocument document = this.findDocumentByRef(docRef);
        XmlDocument restoreVersion = this.findDocumentById(versionId);
        byte[] restoreContent = this.getDocumentContent(restoreVersion);
        document = this.leosRepository.updateDocument(
                document.getId(),
                this.getDocMetadata(document),
                restoreContent,
                VersionType.MINOR,
                messageHelper.getMessage("operation.restore.version", restoreVersion.getVersionLabel()),
                XmlDocument.class
        );
        //call validation on document with updated content
        this.validationService.validateDocumentAsync(
                this.documentVOProvider.createDocumentVO(document, restoreContent));

        return this.documentViewService.updateDocumentView(document);
    }

    @Override
    public String compare(String newVersionId, String oldVersionId) {
        XmlDocument oldVersion = this.findDocumentById(oldVersionId);
        XmlDocument newVersion = this.findDocumentById(newVersionId);

        return this.comparisonDelegate.getMarkedContent(oldVersion, newVersion);
    }

    @Override
    public EditElementResponse getElement(String documentRef, String elementId, String elementTagName, String docType) {
        XmlDocument document = this.findDocumentByRef(LeosCategoryClass.caseInsensitiveValueOf(docType).getClazz(), documentRef);
        Proposal proposal = this.getDocProposal(document);
        boolean isClonedProposal = proposal != null ? proposal.isClonedProposal() : false;

        StructureContext structure = this.getStructureContext();
        structure.useDocumentTemplate(this.getDocTemplate(document));

        User user = securityContext.getUser();
        String element = this.elementProcessor.getElement(document, elementTagName, elementId);
        return new EditElementResponse(
                user,
                leosPermissionAuthorityMapHelper.getPermissionsForRoles(securityContext.getAuthorities()),
                elementId,
                elementTagName,
                element,
                "",
                isClonedProposal
        );
    }

    @Override
    public String getUserGuidance(String docRef) {
        return Optional.of(docRef)
                .map(this::findDocumentByRef)
                .map(this::getDocTemplate)
                .map(template -> this.templateConfigurationService.getTemplateConfiguration(template))
                .orElse(null);
    }

    @Override
    public List<SearchMatchVO> searchTextInDocument(@NotNull String documentRef,
                                                    @NotNull String searchText,
                                                    boolean matchCase,
                                                    boolean completeWords,
                                                    String tempUpdatedContentXML) throws Exception {
        byte[] targetAnnexBytes;

        if (null == tempUpdatedContentXML || tempUpdatedContentXML.isEmpty()) {
            targetAnnexBytes = getContent(this.findDocumentByRef(documentRef));
        } else {
            targetAnnexBytes = tempUpdatedContentXML.getBytes();
        }
        return this.searchService.searchTextForHighlight(targetAnnexBytes, searchText, matchCase, completeWords);
    }

    @Override
    public byte[] replaceOneTextInDocument(ReplaceMatchRequest event) throws Exception {
        XmlDocument document = findDocumentByRef(event.getDocumentRef());

        byte[] contentForReplace = getContentForReplaceProcess(event.getTempUpdatedContentXML(), document);
        List<SearchMatchVO> searchMatchVOS = this.searchService.searchText(contentForReplace, event.getSearchText(),
                event.isCaseSensitive(), event.isCompleteWords());
        return searchService.replaceText(
                contentForReplace,
                event.getSearchText(),
                event.getReplaceText(),
                Arrays.asList(searchMatchVOS.get(event.getMatchIndex())),
                document.isTrackChangesEnabled());
    }

    @Override
    public Pair<byte[], Integer> replaceAllTextInDocument(ReplaceAllMatchRequest event) throws Exception {
        XmlDocument document = findDocumentByRef(event.getDocumentRef());
        byte[] contentForReplace = getContentForReplaceProcess(event.getTempUpdatedContentXML(), document);

        populateCloneProposalMetadata(document);

        List<SearchMatchVO> searchMatchVOS = this.searchService.searchText(contentForReplace, event.getSearchText(),
                event.isCaseSensitive(), event.isCompleteWords());
        return new Pair<>(searchService.replaceText(
                contentForReplace,
                event.getSearchText(),
                event.getReplaceText(),
                searchMatchVOS,
                document.isTrackChangesEnabled()), searchMatchVOS.size());

    }

    @Override
    public DocumentViewResponse saveAfterReplace(SaveAfterReplaceRequest event) {
        XmlDocument document = this.findDocumentByRef(event.getDocumentRef());
        populateCloneProposalMetadata(document);
        document = this.leosRepository.updateDocument(
                document.getId(),
                event.getUpdatedContent().getBytes(StandardCharsets.UTF_8),
                VersionType.MINOR,
                messageHelper.getMessage("operation.search.replace.updated"),
                XmlDocument.class
        );

        return this.documentViewService.updateDocumentView(document);
    }

    private byte[] getContentForReplaceProcess(String updatedContentXML, XmlDocument document) {
        if (updatedContentXML == null || updatedContentXML.isEmpty()) {
            return getContent(document);
        }
        return updatedContentXML.getBytes();
    }

    private byte[] getContent(XmlDocument document) {
        final Content content = document.getContent().getOrError(() -> "Document content is required!");
        return content.getSource().getBytes();
    }

    private StructureContext getStructureContext() {
        return this.structureContextProvider.get();
    }

    private CloneContext getCloneContext() {
        return this.cloneContextProvider.get();
    }

    private Proposal getDocProposal(XmlDocument document) {
        return Optional.of(document)
                .map(XmlDocument::getMetadata)
                .map(metadata -> this.packageService.findPackageByDocumentRef(metadata.get().getRef(),
                        XmlDocument.class))
                .map(pack -> this.proposalService.findProposalByPackagePath(pack.getPath()))
                .orElse(null);
    }

    private void populateCloneProposalMetadata(@NotNull XmlDocument document) {
        Proposal proposal = this.getDocProposal(document);
        if (proposal != null && proposal.isClonedProposal()) {
            byte[] xmlContent = this.getDocumentContent(proposal);
            CloneProposalMetadataVO cloneProposalMetadataVO = this.proposalService.getClonedProposalMetadata(
                    xmlContent);
            this.getCloneContext().setCloneProposalMetadataVO(cloneProposalMetadataVO);
        }
    }

    // TODO refactor to a Util class
    private byte[] getDocumentContent(XmlDocument document) throws RuntimeException {
        return Optional.ofNullable(document.getContent())
                .map(Maybe::get)
                .map(Content::getSource)
                .map(Content.Source::getBytes)
                .orElseThrow(
                        () -> new RuntimeException(String.format("Document %s is missing content", document.getId())));
    }

    private String getDocTemplate(XmlDocument document) {
        return Optional.of(document)
                .map(XmlDocument::getMetadata)
                .map(Maybe::get)
                .map(meta -> meta.getDocTemplate())
                .orElseThrow(() -> new RuntimeException(
                        String.format("Document %s is missing docTemplate", document.getId())));
    }

    private String getDocReference(XmlDocument document) {
        return Optional.of(this.getDocMetadata(document))
                .map(LeosMetadata::getRef)
                .orElse(null);
    }

    private LeosMetadata getDocMetadata(XmlDocument document) {
        return Optional.of(document)
                .map(XmlDocument::getMetadata)
                .map(Option::getOrNull)
                .orElse(null);
    }

    private Map<String, Attribute> getArticleTypesAttributes(List<TocItem> tocItems) {
        Map<String, Attribute> articleTypesAttributes = new HashMap<>();
        List<TocItemType> tocItemTypes = StructureConfigUtils.getTocItemTypesByTagName(tocItems, XmlHelper.ARTICLE);
        tocItemTypes.forEach(tocItemType -> {
            Attribute attribute = tocItemType.getAttribute();
            if (attribute == null) {
                attribute = new Attribute();
                attribute.setAttributeName("");
                attribute.setAttributeValue("");
            }
            articleTypesAttributes.put(tocItemType.getName().name(), attribute);
        });
        return articleTypesAttributes;
    }

    public <T extends XmlDocument> T findDocumentByRef(@NotNull Class<T> docClass,
                                                       @NotNull String docRef) throws NotFoundException {
        return Optional.ofNullable(this.leosRepository.findDocumentByRef(docRef, docClass))
                .orElseThrow(
                        () -> new NotFoundException(String.format("Not found document with %s reference", docRef)));
    }

    @Override
    public XmlDocument findDocumentByRef(@NotNull String docRef) throws NotFoundException {
        return this.findDocumentByRef(XmlDocument.class, docRef);
    }

    @Override
    public XmlDocument findDocumentById(@NotNull String docId) throws NotFoundException {
        return Optional.ofNullable(this.leosRepository.findDocumentById(docId, XmlDocument.class, false))
                .map(leosDoc -> (XmlDocument) leosDoc)
                .orElseThrow(() -> new NotFoundException(String.format("Not found document with %s id", docId)));
    }

    @Override
    public List<RecentPackageResponse> findRecentPackagesForUser() {
        String userId = securityContext.getUser().getLogin();
        String numberOfResult = applicationProperties.getProperty("leos.home.page.result");
        return this.leosRepository.findRecentPackagesForUser(userId, numberOfResult);
    }

    @Override
    public List<FavouritePackageResponse> findFavouritePackagesForUser() {
        String userId = securityContext.getUser().getLogin();
        return this.leosRepository.findFavouritePackagesForUser(userId);
    }

    @Override
    public FavouritePackageResponse toggleFavouritePackage(String ref) {
        String userId = securityContext.getUser().getLogin();
        return this.leosRepository.toggleFavouritePackage(ref, userId);
    }

    @Override
    public Object configNotificationsUpload(String content) throws JsonProcessingException {
        return this.leosRepository.configNotificationsUpload(content);
    }

    @Override
    public String configNotificationsFetch() {
        return this.leosRepository.configNotificationsFetch();
    }

    @Override
    public TocAndAncestorsResponse fetchTocAncestor(String documentRef, List<String> elementIds) {
        XmlDocument xmlDocument = this.findDocumentByRef(documentRef);
        trackChangesContext.setTrackChangesEnabled(xmlDocument.isTrackChangesEnabled());
        documentLanguageContext.setDocumentLanguage(xmlDocument.getMetadata().get().getLanguage());
        List<String> elementAncestorsIds = null;
        StructureContext context = structureContext.get();
        context.useDocumentTemplate(xmlDocument.getMetadata().getOrError(() -> METADATA_IS_REQUIRED).getDocTemplate());
        if (CollectionUtils.isNotEmpty(elementIds)) {
            try {
                elementAncestorsIds = this.getAncestorsIdsForElementId(xmlDocument, elementIds);
            } catch (Exception e) {
                LOG.warn("Could not get ancestors Ids", e);
            }
        }
        // we are combining two operations (get toc + get selected element ancestors)
        final Map<String, List<TableOfContentItemVO>> tocItemList = packageService.getTableOfContent(
                xmlDocument.getMetadata().get().getRef(), TocMode.SIMPLIFIED_CLEAN);
        return new TocAndAncestorsResponse(tocItemList, elementAncestorsIds, messageHelper,
                context.getNumberingConfigs(), xmlDocument.getMetadata().get().getLanguage());
    }

    @Override
    public void archiveVersion(String documentRef, String version) {
        LOG.info("Version will be archive with doc ref {} and ver {)", documentRef, version);
        this.leosRepository.archiveDocumentVersion(documentRef, version);
    }

    @Override
    public VersionVO getDocumentByVersion(LeosCategoryClass documentType, String docRef, String version) {
        XmlDocument leosDocument = (XmlDocument) leosRepository.findDocumentByVersion(LeosCategoryClass.valueOf(documentType.name()).getClazz(), docRef, version);
        return VersionsUtil.getVersionVO(messageHelper, userHelper, leosDocument);
    }

    private List<String> getAncestorsIdsForElementId(XmlDocument xmlDocument, List<String> elementIds) {
        Validate.notNull(xmlDocument, "XmlDocument is required");
        Validate.notNull(elementIds, "Element id is required");
        List<String> ancestorIds = new ArrayList<>();
        for (String elementId : elementIds) {
            ancestorIds.addAll(xmlContentProcessor.getAncestorsIdsForElementId(
                    getContent(xmlDocument),
                    elementId));
        }
        return ancestorIds;
    }

    @Override
    public <D extends LeosDocument> D createDocument(String templateId, String path, LeosMetadata metadata, String actionMsg,
                                                     byte[] content, String ref, Class<? extends D> type) {
        LOG.trace("Creating document... [templateId={}, path={}, metadata={}]", templateId, path, metadata);

        XmlDocument document = (XmlDocument) leosRepository.createDocument(templateId, path, ref + XML_DOC_EXT, metadata, type);
        LOG.info("Created document with ref '{}' in path {}", ref, path);
        byte[] updatedBytes = updateDataInXml((content == null) ? getContent(document) : content, metadata);
        document = (XmlDocument) leosRepository.updateDocument(document.getId(), metadata, updatedBytes, VersionType.MINOR,
                actionMsg, type);
        trackChangesContext.setTrackChangesEnabled(document.isTrackChangesEnabled());
        documentLanguageContext.setDocumentLanguage(document.getMetadata().get().getLanguage());
        return createVersion(document.getId(), VersionType.INTERMEDIATE, messageHelper.getMessage("operation.document.created"),
                type);
    }

    @Override
    public String fetchUserGuidance(String documentRef) {
        XmlDocument xmlDocument = this.findDocumentByRef(documentRef);
        return templateConfigurationService.getTemplateConfiguration(xmlDocument.getMetadata().get().getDocTemplate());
    }

    @Override
    public SaveElementResponse saveElement(String documentRef,
                                           String elementId,
                                           String elementName,
                                           String elementContent) throws Exception {
        XmlDocument document = this.findDocumentByRef(documentRef);
        this.populateCloneProposalMetadata(document);

        LeosMetadata metadata = this.getDocMetadata(document);
        documentLanguageContext.setDocumentLanguage(metadata.getLanguage());

        StructureContext structure = this.getStructureContext();
        structure.useDocumentTemplate(this.getDocTemplate(document));

        byte[] newXmlContent = this.elementProcessor.updateElement(document, elementContent, elementName, elementId,
                true);
        newXmlContent = this.xmlContentProcessor.doXMLPostProcessing(newXmlContent);

        document = this.leosRepository.updateDocument(
                document.getId(),
                newXmlContent,
                VersionType.MINOR,
                messageHelper.getMessage("operation.financial.statement.block.updated"),
                XmlDocument.class
        );
        documentViewService.updateProposalAsync(document);
        String newContent = this.elementProcessor.getElement(document, elementName, elementId);
        return new SaveElementResponse(elementId, elementName, newContent);
    }

    @Override
    public XmlDocument saveToC(String documentRef, List<TableOfContentItemVO> toc, TocMode tocMode) {
        XmlDocument document = this.findDocumentByRef(documentRef);
        User user = securityContext.getUser();
        StructureContext structure = this.getStructureContext();
        structure.useDocumentTemplate(this.getDocTemplate(document));
        this.populateCloneProposalMetadata(document);
        setBlockOrCrossHeading(toc);
        XmlDocument updatedDocument = this.saveTableOfContent(document, toc,
                messageHelper.getMessage("operation.toc.updated"), user);
        documentViewService.updateProposalAsync(updatedDocument);
        return updatedDocument;
    }

    @Override
    public DocumentViewResponse deleteBlock(String documentRef, String elementName, String elementId) throws Exception {
        XmlDocument document = this.findDocumentByRef(documentRef);
        StructureContext structure = this.getStructureContext();
        structure.useDocumentTemplate(this.getDocTemplate(document));
        populateCloneProposalMetadata(document);
        String language = document.getMetadata().get().getLanguage();
        documentLanguageContext.setDocumentLanguage(language);
        byte[] updatedXmlContent = elementProcessor.deleteElement(document, elementId, elementName, false);
        updatedXmlContent = numberService.renumberLevel(updatedXmlContent);
        document = leosRepository.updateDocument(document.getId(), document.getMetadata().get(),
                updatedXmlContent, VersionType.MINOR, messageHelper.getMessage("operation.document.block.deleted"), XmlDocument.class);
        return documentViewService.updateDocumentView(document);
    }

    @Override
    public DocumentViewResponse insertElement(String documentRef, String elementName, String elementId, Position position) {
        XmlDocument document = this.findDocumentByRef(documentRef);
        StructureContext structure = this.getStructureContext();
        structure.useDocumentTemplate(this.getDocTemplate(document));
        populateCloneProposalMetadata(document);
        final String title = messageHelper.getMessage("operation.element.inserted",
                org.apache.commons.lang3.StringUtils.capitalize(elementName));
        byte[] updatedXmlContent = this.insertTemplateElement(document, elementId, elementName,
                position.equals(Position.BEFORE));
        document = leosRepository.updateDocument(document.getId(), document.getMetadata().get(),
                updatedXmlContent, VersionType.MINOR, title, XmlDocument.class);

        return documentViewService.updateDocumentView(document);
    }

    private XmlDocument saveTableOfContent(XmlDocument document, List<TableOfContentItemVO> tocList, String actionMsg, User user) {
        Validate.notNull(document, "document is required");
        Validate.notNull(tocList, "Table of content list is required");
        byte[] newXmlContent;
        String language = document.getMetadata().get().getLanguage();
        documentLanguageContext.setDocumentLanguage(language);

        newXmlContent = xmlContentProcessor.createDocumentContentWithNewTocList(tocList, getContent(document), user,
                document.isTrackChangesEnabled());
        newXmlContent = numberService.renumberLevel(newXmlContent);
        newXmlContent = numberService.renumberParagraph(newXmlContent);
        newXmlContent = numberService.renumberHigherSubDivisions(newXmlContent, tocList);
        newXmlContent = xmlContentProcessor.doXMLPostProcessing(newXmlContent);

        return this.leosRepository.updateDocument(document.getId(), document.getMetadata().get(), newXmlContent,
                VersionType.MINOR, actionMsg, XmlDocument.class);
    }

    private <D extends LeosDocument> D createVersion(String id, VersionType versionType, String comment, Class<? extends D> type) {
        LOG.trace("Creating document version... [id={}, versionType={}, comment={}]", id, versionType, comment);
        XmlDocument xmlDocument = findDocumentById(id);
        final LeosMetadata metadata = xmlDocument.getMetadata().getOrError(() -> "Document metadata is required!");
        final Content content = xmlDocument.getContent().getOrError(() -> "Document content is required!");
        final byte[] contentBytes = content.getSource().getBytes();
        return leosRepository.updateDocument(xmlDocument.getId(), metadata, contentBytes, versionType,
                comment, type);
    }

    private byte[] updateDataInXml(final byte[] content, LeosMetadata metadata) {
        documentLanguageContext.setDocumentLanguage(metadata.getLanguage());
        byte[] updatedBytes = xmlNodeProcessor.setValuesInXml(content, createValueMap(metadata),
                xmlNodeConfigProcessor.getConfig(metadata.getCategory()));
        return xmlContentProcessor.doXMLPostProcessing(updatedBytes);
    }

    private byte[] insertTemplateElement(XmlDocument document, String elementId, String tagName, boolean before) {
        Validate.notNull(document, "Document is required.");
        Validate.notNull(elementId, "Element id is required.");

        Element parentElement;
        String template;
        byte[] updatedContent;
        List<TocItem> items = structureContextProvider.get().getTocItems();
        String language = document.getMetadata().get().getLanguage();
        documentLanguageContext.setDocumentLanguage(language);
        switch (tagName) {
            case LEVEL:
                template = XmlHelper.getTemplate(StructureConfigUtils.getTocItemByNameOrThrow(items, LEVEL), StructureConfigUtils.HASH_NUM_VALUE, messageHelper);
                updatedContent = xmlContentProcessor.insertElementByTagNameAndId(getContent(document), template, tagName, elementId, before, document.isTrackChangesEnabled());
                updatedContent = xmlContentProcessor.insertDepthAttribute(updatedContent, tagName, elementId);
                updatedContent = numberService.renumberLevel(updatedContent);
                break;
            case ARTICLE:
                template = XmlHelper.getTemplate(StructureConfigUtils.getTocItemByNameOrThrow(items, ARTICLE), StructureConfigUtils.HASH_NUM_VALUE, "Article heading...", messageHelper);
                updatedContent = xmlContentProcessor.insertElementByTagNameAndId(getContent(document), template, tagName, elementId, before, document.isTrackChangesEnabled());
                updatedContent = numberService.renumberArticles(updatedContent);
                break;
            case PARAGRAPH:
                template = XmlHelper.getTemplate(StructureConfigUtils.getTocItemByNameOrThrow(items, tagName), messageHelper);
                updatedContent = xmlContentProcessor.insertElementByTagNameAndId(getContent(document), template, tagName, elementId, before, document.isTrackChangesEnabled());
                break;
            case SUBPARAGRAPH:
                parentElement = getParentElementForSubParagraph(document, elementId);
                if (isFirstSubParagraph(document, parentElement.getElementId(), parentElement.getElementTagName(), elementId)) {
                    updatedContent = insertTemplateElement(document, parentElement.getElementId(), parentElement.getElementTagName(), before);
                } else if (Arrays.asList(POINT, INDENT).contains(parentElement.getElementTagName())) {
                    updatedContent = insertTemplateElement(document, parentElement.getElementId(), parentElement.getElementTagName(), before);
                } else if (!Arrays.asList(PARAGRAPH).contains(parentElement.getElementTagName())) {
                    template = XmlHelper.getTemplate(StructureConfigUtils.getTocItemByNameOrThrow(items, SUBPARAGRAPH), messageHelper);
                    updatedContent = xmlContentProcessor.insertElementByTagNameAndId(getContent(document), template, tagName, elementId, before, document.isTrackChangesEnabled());
                } else {
                    throw new UnsupportedOperationException("Unsupported operation for tag: " + tagName);
                }
                break;
            case POINT:
            case INDENT:
                template = XmlHelper.getTemplate(StructureConfigUtils.getTocItemByNameOrThrow(items, tagName), StructureConfigUtils.HASH_NUM_VALUE, messageHelper);
                updatedContent = xmlContentProcessor.insertElementByTagNameAndId(getContent(document), template, tagName, elementId, before, document.isTrackChangesEnabled());
                updatedContent = xmlContentProcessor.insertAffectedAttributeIntoParentElements(updatedContent, elementId);
                updatedContent = numberService.renumberLevel(updatedContent);
                updatedContent = numberService.renumberParagraph(updatedContent);
                break;
            case CONTENT:
            case SUBPOINT:
                parentElement = xmlContentProcessor.getParentElement(getContent(document), elementId);
                updatedContent = insertTemplateElement(document, parentElement.getElementId(),
                        parentElement.getElementTagName(), before);
                break;
            case BLOCK:
            case CROSSHEADING:
                template = XmlHelper.getTemplate(StructureConfigUtils.getTocItemByNameOrThrow(items, tagName), messageHelper);
                updatedContent = xmlContentProcessor.insertElementByTagNameAndId(getContent(document), template, tagName, elementId, before, document.isTrackChangesEnabled());
                updatedContent = xmlContentProcessor.insertCrossheadingAttributes(updatedContent, tagName, elementId, before);
                break;
            default:
                throw new UnsupportedOperationException("Unsupported operation for tag: " + tagName);
        }

        updatedContent = xmlContentProcessor.doXMLPostProcessing(updatedContent);
        return updatedContent;
    }

    private boolean isFirstSubParagraph(XmlDocument annex, String elementId, String tagName, String subParElementId) {
        Element firstSubParElement = xmlContentProcessor.getChildElement(getContent(annex), tagName, elementId, Arrays.asList(SUBPARAGRAPH, LIST), 1);
        if (firstSubParElement.getElementTagName().equalsIgnoreCase(LIST)) {
            firstSubParElement = xmlContentProcessor.getChildElement(getContent(annex), firstSubParElement.getElementTagName(), firstSubParElement.getElementId(),
                    Arrays.asList(SUBPARAGRAPH), 1);
        }
        return firstSubParElement != null && subParElementId.equals(firstSubParElement.getElementId());
    }

    private Element getParentElementForSubParagraph(XmlDocument annex, String elementId) {
        Element parentElement = xmlContentProcessor.getParentElement(getContent(annex), elementId);
        if (parentElement.getElementTagName().equalsIgnoreCase(LIST)) {
            parentElement = xmlContentProcessor.getParentElement(getContent(annex), parentElement.getElementId());
        }
        return parentElement;
    }

    private void setBlockOrCrossHeading(List<TableOfContentItemVO> toc) {
        for (TableOfContentItemVO tocVO : toc) {
            setBlockOrCrossHeading(tocVO);
            if (tocVO.getChildItems() != null) {
                setBlockOrCrossHeading(tocVO.getChildItems());
            }
        }
    }

    private void setBlockOrCrossHeading(TableOfContentItemVO sourceItem) {
        boolean iscrossHeading =
                getTagValueFromTocItemVo(sourceItem).equalsIgnoreCase(CROSSHEADING) || getTagValueFromTocItemVo(
                        sourceItem).equalsIgnoreCase(BLOCK);
        if (iscrossHeading && MAIN_BODY.equals(sourceItem.getParentItem().getTocItem().getAknTag().value())) {
            sourceItem.setBlock(true);
        } else if (iscrossHeading) {
            sourceItem.setCrossHeading(true);
        }
        if (iscrossHeading && isInList(sourceItem)) {
            sourceItem.setCrossHeadingInList(true);
        }
    }

    private boolean isInList(TableOfContentItemVO sourceItem) {
        TableOfContentItemVO parent = sourceItem.getParentItem();
        if (parent != null) {
            if (getTagValueFromTocItemVo(parent).equalsIgnoreCase(LIST)) {
                return true;
            }
            for (TableOfContentItemVO item : parent.getChildItemsView()) {
                if (getTagValueFromTocItemVo(item).equalsIgnoreCase(POINT)
                        || getTagValueFromTocItemVo(item).equalsIgnoreCase(INDENT)) {
                    return true;
                }
            }
        }
        return false;
    }
}
