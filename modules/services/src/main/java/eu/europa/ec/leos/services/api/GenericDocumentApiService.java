package eu.europa.ec.leos.services.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sun.istack.NotNull;
import eu.europa.ec.leos.domain.repository.LeosCategoryClass;
import eu.europa.ec.leos.domain.repository.common.VersionType;
import eu.europa.ec.leos.domain.repository.document.LeosDocument;
import eu.europa.ec.leos.domain.repository.document.Resolution;
import eu.europa.ec.leos.domain.repository.document.XmlDocument;
import eu.europa.ec.leos.domain.repository.metadata.LeosMetadata;
import eu.europa.ec.leos.domain.repository.metadata.ResolutionMetadata;
import eu.europa.ec.leos.domain.vo.SearchMatchVO;
import eu.europa.ec.leos.model.action.VersionVO;
import eu.europa.ec.leos.services.dto.response.DocumentViewResponse;
import eu.europa.ec.leos.services.dto.response.SaveElementResponse;
import eu.europa.ec.leos.services.dto.response.TocAndAncestorsResponse;
import eu.europa.ec.leos.services.exception.NotFoundException;
import eu.europa.ec.leos.services.request.ReplaceAllMatchRequest;
import eu.europa.ec.leos.services.request.ReplaceMatchRequest;
import eu.europa.ec.leos.services.request.SaveAfterReplaceRequest;
import eu.europa.ec.leos.services.response.DocumentConfigResponse;
import eu.europa.ec.leos.services.response.EditElementResponse;
import eu.europa.ec.leos.services.structure.StructureContext;
import eu.europa.ec.leos.vo.response.FavouritePackageResponse;
import eu.europa.ec.leos.vo.response.RecentPackageResponse;
import eu.europa.ec.leos.vo.structure.TocItem;
import eu.europa.ec.leos.vo.structure.TocItemType;
import eu.europa.ec.leos.vo.structure.TocItemTypeName;
import eu.europa.ec.leos.vo.toc.TableOfContentItemVO;
import io.atlassian.fugue.Maybe;
import io.atlassian.fugue.Option;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.Validate;

import java.util.List;

public interface GenericDocumentApiService {
    <T extends XmlDocument> T findDocumentByRef(@NotNull Class<T> docClass,
                                                        @NotNull String docRef) throws NotFoundException;

    XmlDocument findDocumentByRef(@NotNull String docRef) throws NotFoundException;

    DocumentViewResponse getDocumentByRef(@NotNull String docRef) throws NotFoundException;

    List<VersionVO> saveDocument(String documentRef, VersionType versionType, String versionComment);

    boolean uploadDocument(String documentRef, VersionType versionType, String versionComment, byte[] updatedDocContent);

    List<TocItem> getTocItems(@NotNull String docRef);

    DocumentConfigResponse getDocumentConfig(@NotNull XmlDocument document, @NotNull StructureContext structure,
                                             String clientContextToken);

    DocumentConfigResponse getDocumentConfig(@NotNull String docRef);

    DocumentViewResponse getVersion(@NotNull String versionId);

    public List<VersionVO> saveDocument(String documentRef, VersionType versionType, String versionComment) {
        XmlDocument document = this.findDocumentByRef(documentRef);
        document = this.leosRepository.findDocumentById(document.getId(), XmlDocument.class, true);
        LeosMetadata metadata = this.getDocMetadata(document);
        byte[] content = this.getDocumentContent(document);
        document = this.leosRepository.updateDocument(document.getId(), metadata, content, versionType, versionComment,
                XmlDocument.class);
        return this.getMajorVersionsData(documentRef, 0, 1);
    }
    byte[] getXmlContent(@NotNull String versionId);

    public boolean uploadDocument(String documentRef, VersionType versionType, String versionComment, byte[] updatedDocContent) {
        XmlDocument document = this.findDocumentByRef(documentRef);
        document = this.leosRepository.findDocumentById(document.getId(), XmlDocument.class, true);
        LeosMetadata metadata = this.getDocMetadata(document);
        document = this.leosRepository.updateDocument(document.getId(), metadata, updatedDocContent, versionType, versionComment,
                XmlDocument.class);
        return true;
    }
    DocumentViewResponse showCleanVersion(String documentRef);

    void finaliseDocument(String documentRef) throws Exception;

    byte[] downloadCleanVersion(String documentRef);

    public Profile getProfile(@NotNull XmlDocument document, String clientContextToken) {
        if (org.apache.commons.lang3.StringUtils.isNotBlank(clientContextToken) && tokenService.validateClientContextToken(clientContextToken)) {
            LeosMetadata documentMetadata = document.getMetadata().get();
            return profileService.getProfile(tokenService.extractUserSystemNameFromToken(clientContextToken),
                    documentMetadata.getLanguage());
        } else {
            return null;
        }
    }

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
        if(org.apache.commons.lang3.StringUtils.isNotBlank(clientContextToken) && tokenService.validateClientContextToken(clientContextToken)) {
            contextRole = tokenService.extractUserRoleFromToken(clientContextToken);
            profile = profileService.getProfile(tokenService.extractUserSystemNameFromToken(clientContextToken),
                    documentMetadata.getLanguage());
        }
    List<VersionVO> getMajorVersionsData(@NotNull String docRef, int pageIndex, int pageSize);

    List<VersionVO> searchVersions(@NotNull String docRef, String authorKey, String versionType);

    int countMajorVersionsData(@NotNull String docRef);

    List<VersionVO> getIntermediateVersionsData(String documentRef, String currIntVersion, int pageIndex,
                                                int pageSize);

    int countIntermediateVersionsData(String documentRef, String currIntVersion);

    List<VersionVO> getRecentMinorVersions(@NotNull String docRef, int pageIndex, int pageSize);

    int countRecentMinorVersions(@NotNull String docRef);

    DocumentViewResponse restoreToVersion(@NotNull String docRef,
                                          @NotNull String versionId);

    String compare(String newVersionId, String oldVersionId);

    EditElementResponse getElement(String documentRef, String elementId, String elementTagName, String docType);

    String getUserGuidance(String docRef);

    List<SearchMatchVO> searchTextInDocument(@NotNull String documentRef,
                                             @NotNull String searchText,
                                             boolean matchCase,
                                             boolean completeWords,
                                             String tempUpdatedContentXML) throws Exception;

    byte[] replaceOneTextInDocument(ReplaceMatchRequest event) throws Exception;

    byte[] replaceAllTextInDocument(ReplaceAllMatchRequest event) throws Exception;

    DocumentViewResponse saveAfterReplace(SaveAfterReplaceRequest event);

    List<RecentPackageResponse> findRecentPackagesForUser();

    List<FavouritePackageResponse> findFavouritePackagesForUser();

    FavouritePackageResponse toggleFavouritePackage(String ref);

    Object configNotificationsUpload(String content) throws JsonProcessingException;

    String configNotificationsFetch();

    TocAndAncestorsResponse fetchTocAncestor(String documentRef, List<String> elementIds);

    void archiveVersion(String documentRef, String version);

    VersionVO getDocumentByVersion(LeosCategoryClass documentType, String docRef, String version);

    <D extends LeosDocument> D createDocument(String templateId, String path, LeosMetadata metadata, String actionMsg,
                                              byte[] content, String ref, Class<? extends D> type);

    String fetchUserGuidance(String documentRef);

    // -------------- ELEMENT METHODS
    // This will work only for Financial Statement
    SaveElementResponse saveElement(String documentRef,
                                    String elementId,
                                    String elementName,
                                    String elementContent) throws Exception;
}
