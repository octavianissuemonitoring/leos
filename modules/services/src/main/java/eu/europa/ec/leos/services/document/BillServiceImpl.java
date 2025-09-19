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
package eu.europa.ec.leos.services.document;

import com.google.common.base.Stopwatch;
import com.sun.istack.NotNull;
import eu.europa.ec.leos.domain.common.TocMode;
import eu.europa.ec.leos.domain.repository.Content;
import eu.europa.ec.leos.domain.repository.LeosPackage;
import eu.europa.ec.leos.domain.repository.common.VersionType;
import eu.europa.ec.leos.domain.repository.document.Annex;
import eu.europa.ec.leos.domain.repository.document.Bill;
import eu.europa.ec.leos.domain.repository.metadata.BillMetadata;
import eu.europa.ec.leos.i18n.MessageHelper;
import eu.europa.ec.leos.model.action.VersionVO;
import eu.europa.ec.leos.model.messaging.UpdateInternalReferencesMessage;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.repository.document.BillRepository;
import eu.europa.ec.leos.repository.store.PackageRepository;
import eu.europa.ec.leos.services.ai.AIService;
import eu.europa.ec.leos.services.document.util.DocumentVOProvider;
import eu.europa.ec.leos.services.numbering.NumberService;
import eu.europa.ec.leos.services.processor.AttachmentProcessor;
import eu.europa.ec.leos.services.processor.content.TableOfContentProcessor;
import eu.europa.ec.leos.services.processor.content.XmlContentProcessor;
import eu.europa.ec.leos.services.processor.node.XmlNodeConfigProcessor;
import eu.europa.ec.leos.services.processor.node.XmlNodeProcessor;
import eu.europa.ec.leos.services.store.XmlDocumentService;
import eu.europa.ec.leos.services.structure.StructureContext;
import eu.europa.ec.leos.services.structure.lang.DocumentLanguageContext;
import eu.europa.ec.leos.services.support.VersionsUtil;
import eu.europa.ec.leos.services.support.XPathCatalog;
import eu.europa.ec.leos.services.tracking.TrackChangesContext;
import eu.europa.ec.leos.services.validation.ValidationService;
import eu.europa.ec.leos.vo.light.Profile;
import eu.europa.ec.leos.vo.structure.TocItem;
import eu.europa.ec.leos.vo.toc.TableOfContentItemVO;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static eu.europa.ec.leos.services.processor.node.XmlNodeConfigProcessor.createValueMap;
import static eu.europa.ec.leos.services.support.XmlHelper.BILL;
import static eu.europa.ec.leos.services.support.XmlHelper.BLOCK;
import static eu.europa.ec.leos.services.support.XmlHelper.PERSON;
import static eu.europa.ec.leos.services.support.XmlHelper.ROLE;
import static eu.europa.ec.leos.services.support.XmlHelper.XML_DOC_EXT;
import static eu.europa.ec.leos.services.utils.LanguageMapUtils.getTranslatedProposalReference;

public abstract class BillServiceImpl implements BillService {

    private static final Logger LOG = LoggerFactory.getLogger(BillServiceImpl.class);

    protected final BillRepository billRepository;
    protected final PackageRepository packageRepository;
    protected final XmlNodeProcessor xmlNodeProcessor;
    protected final XmlContentProcessor xmlContentProcessor;
    private final XmlDocumentService xmlDocumentService;
    protected final XmlNodeConfigProcessor xmlNodeConfigProcessor;
    protected final AttachmentProcessor attachmentProcessor;
    protected final ValidationService validationService;
    protected final DocumentVOProvider documentVOProvider;
    protected final NumberService numberService;
    protected final MessageHelper messageHelper;
    protected final TableOfContentProcessor tableOfContentProcessor;
    protected final XPathCatalog xPathCatalog;
    protected final TrackChangesContext trackChangesContext;
    private final DocumentLanguageContext documentLanguageContext;
    private final ProposalService proposalService;
    protected final AIService aiService;

    @Autowired
    BillServiceImpl(BillRepository billRepository, PackageRepository packageRepository,
                    XmlNodeProcessor xmlNodeProcessor, XmlContentProcessor xmlContentProcessor,
                    XmlDocumentService xmlDocumentService,
                    XmlNodeConfigProcessor xmlNodeConfigProcessor, AttachmentProcessor attachmentProcessor,
                    ValidationService validationService, DocumentVOProvider documentVOProvider, NumberService numberService,
                    MessageHelper messageHelper, TableOfContentProcessor tableOfContentProcessor,
                    XPathCatalog xPathCatalog, TrackChangesContext trackChangesContext,
                    DocumentLanguageContext documentLanguageContext, ProposalService proposalService, AIService aiService) {
        this.billRepository = billRepository;
        this.packageRepository = packageRepository;
        this.xmlNodeProcessor = xmlNodeProcessor;
        this.xmlContentProcessor = xmlContentProcessor;
        this.xmlDocumentService = xmlDocumentService;
        this.xmlNodeConfigProcessor = xmlNodeConfigProcessor;
        this.attachmentProcessor = attachmentProcessor;
        this.validationService = validationService;
        this.documentVOProvider = documentVOProvider;
        this.numberService = numberService;
        this.messageHelper = messageHelper;
        this.tableOfContentProcessor = tableOfContentProcessor;
        this.xPathCatalog = xPathCatalog;
        this.trackChangesContext = trackChangesContext;
        this.documentLanguageContext = documentLanguageContext;
        this.proposalService = proposalService;
        this.aiService = aiService;
    }

    @Override
    public Bill findBill(String id, boolean latest) {
        LOG.trace("Finding Bill... [id={}]", id);
        Bill bill = billRepository.findBillById(id, Bill.class, latest);
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());
        return bill;
    }

    @Override
    @Cacheable(value = "docVersions")
    public Bill findBillVersion(String id) {
        LOG.trace("Finding Bill version... [it={}]", id);
        Bill bill = billRepository.findBillById(id, Bill.class, false);
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());
        return bill;
    }

    @Override
    public Bill findBillByPackagePath(String path) {
        LOG.trace("Finding Bill by package path... [path={}]", path);
        // FIXME can be improved, now we dont fetch ALL docs because it's loaded later the one needed, 
        // this can be improved adding a page of 1 item or changing the method/query.
        List<Bill> docs = packageRepository.findDocumentsByPackagePath(path, Bill.class,false);
        if (!docs.isEmpty()) {
            return findBill(docs.get(0).getId(), true);
        }
        return null;
    }

    @Override
    public Bill updateBill(Bill bill, byte[] updatedBillContent, String comments, boolean updateInternalRefs) {
        LOG.trace("Updating Bill Xml Content... [id={}]", bill.getId());
        final BillMetadata metadata = bill.getMetadata().getOrError(() -> "Bill metadata is required!");
        bill = billRepository.updateBill(bill.getId(), metadata, updatedBillContent, VersionType.MINOR, comments);
        if (updateInternalRefs) {
            updateInternalReferencesAsync(bill);
        }
        //call validation on document with updated content
        validationService.validateDocumentAsync(documentVOProvider.createDocumentVO(bill, bill.getContent().get().getSource().getBytes()));
        prepareForAIAnalysis(bill);
        return bill;
    }

    @Override
    public Bill updateBill(String ref, String id, Map<String, Object> properties, boolean latest) {
        LOG.trace("Updating Bill metadata properties... [id={}]", id);
        Bill bill = billRepository.updateBill(ref, id, properties, latest);
        updateInternalReferencesAsync(bill);
        prepareForAIAnalysis(bill);
        return bill;
    }

    @Override
    public Bill updateBill(String id, byte[] updatedContent, boolean updateInternalRefs) {
        LOG.trace("Updating Bill content... [id={}]", id);
        Bill bill = billRepository.updateBill(id, updatedContent);
        if (updateInternalRefs) {
            updateInternalReferencesAsync(bill);
        }
        prepareForAIAnalysis(bill);
        return bill;
    }

    @Override
    public Bill updateBill(String id, byte[] updatedContent, boolean updateInternalRefs, VersionType versionType, String comment) {
        LOG.trace("Updating Bill content... [id={}, versionType={}, comment={}]", id, versionType, comment);
        Bill bill = billRepository.updateBill(id, updatedContent, versionType, comment);
        if (updateInternalRefs) {
            updateInternalReferencesAsync(bill);
        }
        return bill;
    }

    @Override
    public Bill updateBill(Bill bill, BillMetadata updatedMetadata, byte[] updatedContent, VersionType versionType, String comment, boolean updateInternalRefs) {
        LOG.trace("Updating Bill... [id={}, updatedMetadata={}]", bill.getId(), updatedMetadata);
        Stopwatch stopwatch = Stopwatch.createStarted();
        byte[] updatedBytes = updateDataInXml(updatedContent, updatedMetadata);

        bill = billRepository.updateBill(bill.getId(), updatedMetadata, updatedBytes, versionType, comment);
        if (updateInternalRefs) {
            updateInternalReferencesAsync(bill);
        }
        //call validation on document with updated content
        validationService.validateDocumentAsync(documentVOProvider.createDocumentVO(bill, bill.getContent().get().getSource().getBytes()));

        LOG.trace("Updated Bill ...({} milliseconds)", stopwatch.elapsed(TimeUnit.MILLISECONDS));
        return bill;
    }

    @Override
    public Bill updateBill(Bill bill, BillMetadata updatedMetadata, VersionType versionType, String comment, boolean updateInternalRefs) {
        LOG.trace("Updating Bill... [id={}, updatedMetadata={}]", bill.getId(), updatedMetadata);
        Stopwatch stopwatch = Stopwatch.createStarted();
        byte[] updatedBytes = updateDataInXml(getContent(bill), updatedMetadata);
        
        bill = billRepository.updateBill(bill.getId(), updatedMetadata, updatedBytes, versionType, comment);
        if (updateInternalRefs) {
            updateInternalReferencesAsync(bill);
        }
        //call validation on document with updated content
        validationService.validateDocumentAsync(documentVOProvider.createDocumentVO(bill, bill.getContent().get().getSource().getBytes()));
        LOG.trace("Updated Bill ...({} milliseconds)", stopwatch.elapsed(TimeUnit.MILLISECONDS));
        prepareForAIAnalysis(bill);
        return bill;
    }

    @Override
    public void updateExternalReferencesAsync(LeosPackage leosPackage) {
        try {
            Bill bill = findBillByPackagePath(leosPackage.getPath());
            xmlDocumentService.updateExternalReferencesAsync(new UpdateInternalReferencesMessage(bill.getId(),
                    bill.getMetadata().get().getRef()));
            LOG.debug("updateExternalReferences processed for {}: ", bill.getMetadata().get().getRef());
        } catch (Exception e) {
            LOG.error("Error while updating external references", e);
        }
    }

    private void updateInternalReferencesAsync(Bill bill) {
        try {
            xmlDocumentService.updateInternalReferencesAsync(new UpdateInternalReferencesMessage(bill.getId(),
                    bill.getMetadata().get().getRef()));
            aiService.prepareAnalysis(bill);
            LOG.debug("updateExternalReferences processed for {}: ", bill.getMetadata().get().getRef());
        } catch (Exception e) {
            LOG.error("Error while updating internal references", e);
        }
        LOG.debug("updateInternalReferences processed for {}: ", bill.getMetadata().get().getRef());
    }

    private void prepareForAIAnalysis(Bill bill) {
        try {
            aiService.prepareAnalysis(bill);
            LOG.debug("Prepare AI Analysis for {}: ", bill.getMetadata().get().getRef());
        } catch (Exception e) {
            LOG.error("Error while preparing AI analysis", e);
        }
    }

    @Override
    public Bill updateBillWithMilestoneComments(Bill bill, List<String> milestoneComments, VersionType versionType, String comment){
        LOG.trace("Updating Bill... [id={}, milestoneComments={}, versionType={}, comment={}]", bill.getId(), milestoneComments, versionType, comment);
        final byte[] updatedBytes = getContent(bill);
        bill = billRepository.updateMilestoneComments(bill.getId(), milestoneComments, updatedBytes, versionType, comment);
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());
        return bill;
    }

    @Override
    public Bill updateBillWithMilestoneComments(String ref, String billId, List<String> milestoneComments){
        LOG.trace("Updating Bill... [id={}, milestoneComments={}]", billId, milestoneComments);
        Bill bill = billRepository.updateMilestoneComments(ref, billId, milestoneComments);
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());
        return bill;
    }

    @Override
    public Bill addAttachment(Bill bill, String href, String showAs, String actionMsg) {
        LOG.trace("Add attachment in bill ... [id={}, href={}]", bill.getId(), href);
        Stopwatch stopwatch = Stopwatch.createStarted();

        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());

        //Do the xml update
        byte[] xmlBytes = getContent(bill);
        byte[] updatedBytes = attachmentProcessor.addAttachmentInBill(xmlBytes, href, showAs);

        //save updated xml
        bill = billRepository.updateBill(bill.getId(), bill.getMetadata().get(), updatedBytes, VersionType.TECHNICAL, actionMsg);

        LOG.trace("Added attachment in Bill ...({} milliseconds)", stopwatch.elapsed(TimeUnit.MILLISECONDS));
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        return bill;
    }

    @Override
    public Bill removeAttachment(Bill bill, String href, String actionMsg) {
        LOG.trace("Remove attachment from bill ... [id={}, href={}]", bill.getId(), href);
        Stopwatch stopwatch = Stopwatch.createStarted();

        //Do the xml update
        byte[] xmlBytes = getContent(bill);
        byte[] updatedBytes = attachmentProcessor.removeAttachmentFromBill(xmlBytes, href);

        //save updated xml
        bill = billRepository.updateBill(bill.getId(), bill.getMetadata().get(), updatedBytes, VersionType.TECHNICAL, actionMsg);

        LOG.trace("Removed attachment from Bill ...({} milliseconds)", stopwatch.elapsed(TimeUnit.MILLISECONDS));
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());
        return bill;
    }

    @Override
    public Bill updateAttachments(Bill bill, HashMap<String, String> attachmentsElements, String actionMsg) {
        LOG.trace("Update attachments in bill ... [id={}]", bill.getId());
        Stopwatch stopwatch = Stopwatch.createStarted();

        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());

        //Do the xml update
        byte[] xmlBytes = getContent(bill);
        byte[] updatedBytes = attachmentProcessor.updateAttachmentsInBill(xmlBytes, attachmentsElements);

        //save updated xml
        bill = billRepository.updateBill(bill.getId(), bill.getMetadata().get(), updatedBytes, VersionType.TECHNICAL, actionMsg);

        LOG.trace("Update attachments in Bill ...({} milliseconds)", stopwatch.elapsed(TimeUnit.MILLISECONDS));
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        return bill;
    }

    @Override
    public Bill updateAllAttachments(Bill bill, LeosPackage leosPackage, String actionMsg) {
        LOG.trace("Update all attachments in bill ... [id={}]", bill.getId());
        Stopwatch stopwatch = Stopwatch.createStarted();

        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());

        List<Annex> annexes = packageRepository.findDocumentsByPackagePath(leosPackage.getPath(), Annex.class, false);
        //Do the xml update
        byte[] xmlBytes = getContent(bill);
        byte[] updatedBytes = attachmentProcessor.updateAllAttachmentsInBill(xmlBytes, annexes);

        //save updated xml
        bill = billRepository.updateBill(bill.getId(), bill.getMetadata().get(), updatedBytes, VersionType.TECHNICAL, actionMsg);

        LOG.trace("Update attachments in Bill ...({} milliseconds)", stopwatch.elapsed(TimeUnit.MILLISECONDS));
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        return bill;
    }

    @Override
    public Bill createVersion(String id, VersionType versionType, String comment) {
        LOG.trace("Creating Bill version... [id={}, versionType={}, comment={}]", id, versionType, comment);
        Bill bill = findBill(id, true);
        final BillMetadata metadata = bill.getMetadata().getOrError(() -> "Bill metadata is required!");
        final Content content = bill.getContent().getOrError(() -> "Bill content is required!");
        final byte[] contentBytes = content.getSource().getBytes();
        return billRepository.updateBill(id, metadata, contentBytes, versionType, comment);
    }

    @Override
    public List<Bill> findVersions(String id) {
        LOG.trace("Finding Bill versions... [id={}]", id);
        //LEOS-2813 We have memory issues is we fetch the content of all versions.
        return billRepository.findBillVersions(id, false);
    }

    @Override
    public List<String> getAncestorsIdsForElementId(Bill bill, List<String> elementIds) {
        Validate.notNull(bill, "Bill is required");
        Validate.notNull(elementIds, "Element id is required");
        List<String> ancestorIds = new ArrayList<String>();
        for(String elementId : elementIds) {
            ancestorIds.addAll(xmlContentProcessor.getAncestorsIdsForElementId(
                getContent(bill),
                elementId));
        }
        return ancestorIds;
    }

    protected byte[] updateDataInXml(final byte[] content, BillMetadata dataObject) {
        documentLanguageContext.setDocumentLanguage(dataObject.getLanguage());
        byte[] updatedBytes = xmlNodeProcessor.setValuesInXml(content, createValueMap(dataObject), xmlNodeConfigProcessor.getConfig(dataObject.getCategory()));
        return xmlContentProcessor.doXMLPostProcessingWithInternalRefs(updatedBytes);
    }

    protected byte[] getContent(Bill bill) {
        final Content content = bill.getContent().getOrError(() -> "Bill content is required!");
        return content.getSource().getBytes();
    }

    @Override
    public Bill findBillByRef(String ref) {
        LOG.trace("Finding Bill by ref... [ref=" + ref + "]");
        Bill bill = billRepository.findBillByRef(ref);
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());
        return bill;
    }

    @Override
    public Bill getBillByRef(String ref) {
        LOG.trace("Finding Bill by ref... [ref=" + ref + "]");
        Bill bill = billRepository.getBillByRef(ref);
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());
        return bill;
    }

    @Override
    public Bill saveTableOfContent(Bill bill, List<TableOfContentItemVO> tocList, String actionMsg, User user) {
        Validate.notNull(bill, "Bill is required");
        Validate.notNull(tocList, "Table of content list is required");

        byte[] newXmlContent;
        newXmlContent = xmlContentProcessor.createDocumentContentWithNewTocList(tocList, getContent(bill), user, bill.isTrackChangesEnabled());
        String language = bill.getMetadata().get().getLanguage();
        documentLanguageContext.setDocumentLanguage(language);
        newXmlContent = numberService.renumberArticles(newXmlContent, true);
        newXmlContent = numberService.renumberRecitals(newXmlContent);
        newXmlContent = numberService.renumberHigherSubDivisions(newXmlContent, tocList);
        newXmlContent = xmlContentProcessor.doXMLPostProcessing(newXmlContent);

        return updateBill(bill, newXmlContent, actionMsg, true);
    }
    
    @Override
    public List<TableOfContentItemVO> getTableOfContent(Bill bill, TocMode mode, List<TocItem> tocItems, boolean withNode) {
        final Content content = bill.getContent().getOrError(() -> "Bill content is required!");
        final byte[] xmlContent = content.getSource().getBytes();
        Stopwatch stopwatch = Stopwatch.createStarted();
        List<TableOfContentItemVO> tocList = tableOfContentProcessor.buildTableOfContent(BILL, xmlContent, mode, tocItems, withNode);
        LOG.info("getTableOfContent in {} milliseconds ({} sec)", stopwatch.elapsed(TimeUnit.MILLISECONDS), stopwatch.elapsed(TimeUnit.SECONDS));
        return tocList;
    }

    public List<TocItem> fetchTocItems(@NotNull Bill bill, StructureContext structureContext, Profile profile, boolean isAutonomousAct) {
        List<TocItem> tocItems = structureContext.getTocItems();
        if (profile != null) {
            if (!profile.isTocEdition()) {
                for (TocItem tocItem : tocItems) {
                    if (!profile.isTocSignatureEdition() ||
                            (!tocItem.getAknTag().value().equalsIgnoreCase(ROLE)
                                    && !tocItem.getAknTag().value().equalsIgnoreCase(PERSON))) {
                        tocItem.setDraggable(false);
                    }
                }
            }
            if (!profile.isSignatureEdition()) {
                for (TocItem tocItem : tocItems) {
                    List<eu.europa.ec.leos.vo.structure.Profile> profiles = tocItem.getProfiles() != null ? tocItem.getProfiles().getProfiles() : null;
                    if (tocItem.getAknTag().value().equals(BLOCK)
                            && profiles != null && profiles.size() > 0
                            && profiles.get(0).getElementSelector() != null
                            && profiles.get(0).getElementSelector().contains("signatory")
                            && profiles.get(0).getElementSelector().contains(BLOCK)) {
                        tocItem.setEditable(false);
                    }
                }
            }
        }
        if (!isAutonomousAct) {
            for (TocItem tocItem : tocItems) {
                if (tocItem.getAknTag().value().equalsIgnoreCase(ROLE)
                                || tocItem.getAknTag().value().equalsIgnoreCase(PERSON)) {
                    tocItem.setDraggable(false);
                }
            }
        }
        return tocItems;
    }

    @Override
    public List<VersionVO> getAllVersions(String documentId, String docRef, int pageIndex, int pageSize) {
        // TODO temporary call. paginated loading will be implemented in the future Story
        List<Bill> majorVersions = findAllMajors(docRef, pageIndex, pageSize);
        LOG.trace("Found {} majorVersions for [id={}]", majorVersions.size(), documentId);
        
        List<VersionVO> majorVersionsVO = VersionsUtil.buildVersionVO(majorVersions, messageHelper);
        return majorVersionsVO;
    }
    
    @Override
    public List<Bill> findAllMinorsForIntermediate(String docRef, String currIntVersion, int startIndex, int maxResults) {
        return billRepository.findAllMinorsForIntermediate(docRef, currIntVersion, startIndex, maxResults);
    }
    
    @Override
    public int findAllMinorsCountForIntermediate(String docRef, String currIntVersion) {
        return billRepository.findAllMinorsCountForIntermediate(docRef, currIntVersion);
    }

    @Override
    public Integer findAllMajorsCount(String docRef) {
        return billRepository.findAllMajorsCount(docRef);
    }

    @Override
    public List<Bill> findAllMajors(String docRef, int startIndex, int maxResults) {
        return billRepository.findAllMajors(docRef, startIndex, maxResults);
    }
    
    @Override
    public List<Bill> findRecentMinorVersions(String documentId, String documentRef, int startIndex, int maxResults) {
        return billRepository.findRecentMinorVersions(documentId, documentRef, startIndex, maxResults);
    }

    @Override
    public Integer findRecentMinorVersionsCount(String documentId, String documentRef) {
        return billRepository.findRecentMinorVersionsCount(documentId, documentRef);
    }

    @Override
    public Bill findFirstVersion(String documentRef) {
        return billRepository.findFirstVersion(documentRef);
    }

    @Override
    public Bill createBill(String templateId, String path, BillMetadata metadata, String actionMsg, byte[] content) {
        LOG.trace("Creating Bill... [templateId={}, path={}, metadata={}]", templateId, path, metadata);
        final String language = metadata.getLanguage();
        String ref = metadata.getRef() != null ?
                getTranslatedProposalReference(metadata.getRef(), language) :
                generateBillReference(content, language);
        metadata = metadata
                .builder()
                .withRef(ref)
                .build();
        Bill bill = billRepository.createBill(templateId, path, ref + XML_DOC_EXT, metadata);
        LOG.info("Created Bill with ref '{}' in path {}", ref, path);
        byte[] updatedBytes = updateDataInXml((content == null) ? getContent(bill) : content, metadata);
        bill = billRepository.updateBill(bill.getId(), metadata, updatedBytes, VersionType.MINOR, actionMsg);
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());
        return bill;
    }

    @Override
    public Bill createBillFromContent(String path, BillMetadata metadata, String actionMsg, byte[] content, String name) {
        LOG.trace("Creating Bill From Content... [path={}, metadata={}]", path, metadata);
        Bill bill = billRepository.createBillFromContent(path, name, metadata, content);
        bill = billRepository.updateBill(bill.getId(), metadata, content, VersionType.MINOR, actionMsg);
        trackChangesContext.setTrackChangesEnabled(bill.isTrackChangesEnabled());
        documentLanguageContext.setDocumentLanguage(bill.getMetadata().get().getLanguage());
        return bill;
    }

    @Override
    @Async("delegatingSecurityContextAsyncTaskExecutor")
    public void updateReferencesAsync(Bill bill, Map<String, String> refsMatching) {
        try {
            byte[] xmlContent = bill.getContent().get().getSource().getBytes();
            xmlContent = xmlContentProcessor.updateReferencesOnImport(xmlContent, refsMatching);
            updateBill(bill.getId(), xmlContent, false);
        } catch (Exception e) {
            LOG.error("Error while updating references on import: " + e.getMessage(), e);
        }
    }
}
