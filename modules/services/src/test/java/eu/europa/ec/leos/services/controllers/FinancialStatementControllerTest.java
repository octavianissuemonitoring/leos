package eu.europa.ec.leos.services.controllers;

import eu.europa.ec.leos.domain.common.TocMode;
import eu.europa.ec.leos.domain.repository.metadata.ProposalMetadata;
import eu.europa.ec.leos.model.action.VersionVO;
import eu.europa.ec.leos.services.api.FinancialStatementApiService;
import eu.europa.ec.leos.services.api.GenericDocumentApiService;
import eu.europa.ec.leos.services.api.GenericDocumentTocApiService;
import eu.europa.ec.leos.services.dto.response.DocumentViewResponse;
import eu.europa.ec.leos.services.dto.response.VersionInfoVO;
import eu.europa.ec.leos.services.response.DocumentConfigResponse;
import eu.europa.ec.leos.vo.toc.TableOfContentItemVO;
import eu.europa.ec.leos.vo.structure.TocItem;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class FinancialStatementControllerTest {

    @Mock
    private GenericDocumentApiService genericDocumentApiService;
    @Mock
    private GenericDocumentTocApiService genericDocumentTocApiService;
    @Mock
    private FinancialStatementApiService financialStatementApiService;
    @Mock
    private HttpServletRequest request;
    @InjectMocks
    private FinancialStatementController financialStatementController;

    @Test
    void getDocumentByRef() {
        final String TEST_DOC_REF = "testDocRef";
        final String TEST_PROPOSAL_REF = "testProposalRef";
        final String TEST_XML = "testXml";
        final VersionInfoVO TEST_VERSION_INFO = new VersionInfoVO(null, null, null, null, null);

        Mockito.when(this.genericDocumentApiService.getDocumentByRef(Mockito.anyString()))
                .thenReturn(new DocumentViewResponse(TEST_PROPOSAL_REF, TEST_XML, TEST_VERSION_INFO, null, null));

        DocumentViewResponse response = this.financialStatementController.getDocumentByRef(TEST_DOC_REF);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(TEST_PROPOSAL_REF, response.getProposalRef());
        Assertions.assertEquals(TEST_XML, response.getEditableXml());
        Assertions.assertEquals(TEST_VERSION_INFO, response.getVersionInfoVO());

        Mockito.verify(this.genericDocumentApiService).getDocumentByRef(Mockito.eq(TEST_DOC_REF));
    }

    @Test
    void getToc() {
        final String TEST_DOC_REF = "testDocRef";
        final TocMode TEST_TOC_MODE = TocMode.SIMPLIFIED;

        Mockito.when(this.genericDocumentTocApiService.getTableOfContent(Mockito.anyString(), Mockito.any(TocMode.class)))
                .thenReturn(new ArrayList<>());

        List<TableOfContentItemVO> response = this.financialStatementController.getToc(TEST_DOC_REF, TEST_TOC_MODE);

        Assertions.assertNotNull(response);
        Assertions.assertTrue(response.isEmpty());

        Mockito.verify(this.genericDocumentTocApiService).getTableOfContent(Mockito.eq(TEST_DOC_REF), Mockito.eq(TEST_TOC_MODE));
    }

    @Test
    void getTocItems() {
        final String TEST_DOC_REF = "testDocRef";

        Mockito.when(this.genericDocumentApiService.getTocItems(Mockito.anyString()))
                .thenReturn(new ArrayList<>());

        List<TocItem> response = this.financialStatementController.getTocItems(TEST_DOC_REF);

        Assertions.assertNotNull(response);
        Assertions.assertTrue(response.isEmpty());

        Mockito.verify(this.genericDocumentApiService).getTocItems(Mockito.eq(TEST_DOC_REF));
    }

    @Test
    void getVersionData() {
        final String TEST_DOC_REF = "testDocRef";

        Mockito.when(this.genericDocumentApiService.getMajorVersionsData(Mockito.anyString(), Mockito.eq(0), Mockito.eq(9999)))
                .thenReturn(new ArrayList<>());

        List<VersionVO> response = this.financialStatementController.getMajorVersionsData(TEST_DOC_REF, 0, 9999);

        Assertions.assertNotNull(response);
        Assertions.assertTrue(response.isEmpty());

        Mockito.verify(this.genericDocumentApiService).getMajorVersionsData(Mockito.eq(TEST_DOC_REF), Mockito.eq(0), Mockito.eq(9999));
    }

    @Test
    void getDocumentConfig() {
        final String TEST_DOC_REF = "testDocRef";
        ProposalMetadata proposalMetadata = new ProposalMetadata("", "REGULATION for EC", "",
                "PR-00.xml", "EN", "", "proposal-id", "", "0.1.0", false);
        final DocumentConfigResponse TEST_RESPONSE = new DocumentConfigResponse(
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new HashMap<>(),
                new HashMap<>(),
                "testRef",
                proposalMetadata,
                new HashMap<>(),
                false,
                false,
                false, "latin", "en", null, null);

        Mockito.when(this.financialStatementApiService.getDocumentConfig(Mockito.anyString(), Mockito.anyString())).thenReturn(TEST_RESPONSE);

        Mockito.when(this.request.getHeader(Mockito.anyString())).thenReturn("eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJhdWQiOm51bGwsIm5iZiI6MTczMDI5NjAzOCwicm9sZSI6Ik9XTkVSIiwic3lzdGVtTmFtZSI6IkRHVF9FRElUIiwiaXNzIjoiZGd0Q2xpZW50SWQiLCJleHAiOjE3NjE4MzIwMzgsImlhdCI6MTczMDI5NjAzOCwidXNlciI6ImphbmUiLCJzeXN0ZW1DbGllbnRJZCI6ImRndENsaWVudElkIn0.jaaOr-PRWDt-fjhWh_8K4JituhOvvUMZqz2gZAeOD7c");

        DocumentConfigResponse response = this.financialStatementController.getDocumentConfig(TEST_DOC_REF, this.request);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(TEST_RESPONSE, response);

        // This verification was originally Mockito.spy, which is generally not needed for
        // verifying interactions on mocks. We'll verify the actual interaction that happens.
        Mockito.verify(this.financialStatementApiService).getDocumentConfig(Mockito.eq(TEST_DOC_REF), Mockito.anyString());
    }

    @Test
    void getRecentChanges() {
        final String TEST_DOC_REF = "testDocRef";

        Mockito.when(this.genericDocumentApiService.getRecentMinorVersions(Mockito.anyString(), Mockito.eq(0), Mockito.eq(Integer.MAX_VALUE)))
                .thenReturn(new ArrayList<>());

        List<VersionVO> response = this.financialStatementController.getRecentChanges(TEST_DOC_REF, 0, Integer.MAX_VALUE);

        Assertions.assertNotNull(response);
        Assertions.assertTrue(response.isEmpty());

        Mockito.verify(this.genericDocumentApiService).getRecentMinorVersions(Mockito.eq(TEST_DOC_REF), Mockito.eq(0), Mockito.eq(Integer.MAX_VALUE));
    }
}