package eu.europa.ec.digit.leos.pilot.export.util;

import eu.europa.ec.digit.leos.pilot.export.exception.metadata.MetadataFieldInvalidValueException;
import eu.europa.ec.digit.leos.pilot.export.util.XmlUtil.XmlFile;
import eu.europa.ec.digit.leos.pilot.export.exception.XmlUtilException;
import eu.europa.ec.digit.leos.pilot.export.model.ApplyMetadataRequest;
import eu.europa.ec.digit.leos.pilot.export.model.metadata.MetadataFieldType;
import eu.europa.ec.digit.leos.pilot.export.model.metadata.fieldInfo.MetadataFieldInfo;
import eu.europa.ec.digit.leos.pilot.export.model.metadata.fieldInfo.MultipleReferencesFieldInfo;
import eu.europa.ec.digit.leos.pilot.export.model.metadata.fieldInfo.ReferenceFieldInfo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.Arrays;
import java.util.Collections;

/**
 * tests on parsing the linked documents
 */
public class MetadataUtilsTests {

    @Test
    public void testLinkedDocumentsSwdWithDraft() throws MetadataFieldInvalidValueException {

        final MetadataFieldInfo actual = MetadataUtil.parseLinkedDocuments("{SWD(2012) 1234 draft}");

        Assertions.assertNotNull(actual);

        final MultipleReferencesFieldInfo typedResult = (MultipleReferencesFieldInfo) actual;
        Assertions.assertEquals(1, typedResult.getReferences().size());

        final ReferenceFieldInfo refField = typedResult.getReferences().get(0);

        Assertions.assertEquals("SWD(2012) 1234 draft", refField.getDisplayValue());
        Assertions.assertEquals("http://data.europa.eu/eli/swd/2012/1234", refField.getHref());
    }

    @Test
    public void testLinkedDocumentsComWithoutSuffixAndBrackets() throws MetadataFieldInvalidValueException {

        final MetadataFieldInfo actual = MetadataUtil.parseLinkedDocuments("COM(2014) 4");

        Assertions.assertNotNull(actual);

        final MultipleReferencesFieldInfo typedResult = (MultipleReferencesFieldInfo) actual;
        Assertions.assertEquals(1, typedResult.getReferences().size());

        final ReferenceFieldInfo refField = typedResult.getReferences().get(0);

        Assertions.assertEquals("COM(2014) 4", refField.getDisplayValue());
        Assertions.assertEquals("http://data.europa.eu/eli/com/2014/4", refField.getHref());
    }

    @Test
    public void testLinkedDocumentsSecIsConvertedToSwdInHref() throws MetadataFieldInvalidValueException {

        final MetadataFieldInfo actual = MetadataUtil.parseLinkedDocuments("{SEC(2011) 12 final}");

        Assertions.assertNotNull(actual);
        Assertions.assertTrue(actual instanceof MultipleReferencesFieldInfo);

        final MultipleReferencesFieldInfo typedResult = (MultipleReferencesFieldInfo) actual;
        Assertions.assertEquals(MetadataFieldType.LINKED_DOCUMENTS, actual.getFieldType());

        Assertions.assertEquals(1, typedResult.getReferences().size());
        final ReferenceFieldInfo refField = typedResult.getReferences().get(0);

        Assertions.assertEquals("SEC(2011) 12 final", refField.getDisplayValue());
        Assertions.assertEquals("http://data.europa.eu/eli/swd/2011/12", refField.getHref());
    }

    @Test
    public void testParseMultipleLinkedDocuments() throws MetadataFieldInvalidValueException {

        final MetadataFieldInfo actual = MetadataUtil.parseLinkedDocuments("{COM(2014) 4 final}-{SWD(2012) 1111}-{SEC(2016) 248 final}");

        Assertions.assertNotNull(actual);

        final MultipleReferencesFieldInfo typedResult = (MultipleReferencesFieldInfo) actual;
        Assertions.assertEquals(3, typedResult.getReferences().size());

        ReferenceFieldInfo refField = typedResult.getReferences().get(0);
        Assertions.assertEquals("COM(2014) 4 final", refField.getDisplayValue());
        Assertions.assertEquals("http://data.europa.eu/eli/com/2014/4", refField.getHref());

        refField = typedResult.getReferences().get(1);
        Assertions.assertEquals("SWD(2012) 1111", refField.getDisplayValue());
        Assertions.assertEquals("http://data.europa.eu/eli/swd/2012/1111", refField.getHref());

        refField = typedResult.getReferences().get(2);
        Assertions.assertEquals("SEC(2016) 248 final", refField.getDisplayValue());
        Assertions.assertEquals("http://data.europa.eu/eli/swd/2016/248", refField.getHref());
    }

    //---------------------------
    // verify space tolerance for parsing the "cote"
    //---------------------------
    @Test
    public void testParseCote_spaceLeft() throws MetadataFieldInvalidValueException {

        final MetadataFieldInfo actual = MetadataUtil.parseCote("COM(2013) 2456", MetadataFieldType.COTE);

        Assertions.assertNotNull(actual);

        final ReferenceFieldInfo typedResult = (ReferenceFieldInfo) actual;
        Assertions.assertEquals("COM/2013/2456", typedResult.getShortValue());
    }

    @Test
    public void testParseCote_noSpaceLeft() throws MetadataFieldInvalidValueException {

        final MetadataFieldInfo actual = MetadataUtil.parseCote("COM(2013)2456", MetadataFieldType.COTE);

        Assertions.assertNotNull(actual);

        final ReferenceFieldInfo typedResult = (ReferenceFieldInfo) actual;
        Assertions.assertEquals("COM/2013/2456", typedResult.getShortValue());
    }

    @Test
    public void testParseCote_spaceLeftWithSuffix() throws MetadataFieldInvalidValueException {

        final MetadataFieldInfo actual = MetadataUtil.parseCote("COM(2013) 2456 final", MetadataFieldType.FINAL_COTE);

        Assertions.assertNotNull(actual);

        final ReferenceFieldInfo typedResult = (ReferenceFieldInfo) actual;
        Assertions.assertEquals("COM/2013/2456", typedResult.getShortValue());
    }

    @Test
    public void testParseCote_noSpaceLeftWithSuffix() throws MetadataFieldInvalidValueException {

        final MetadataFieldInfo actual = MetadataUtil.parseCote("COM(2013)2456 final", MetadataFieldType.FINAL_COTE);

        Assertions.assertNotNull(actual);

        final ReferenceFieldInfo typedResult = (ReferenceFieldInfo) actual;
        Assertions.assertEquals("COM/2013/2456", typedResult.getShortValue());
    }

    @Test
    public void testAddCoteToCuidInMainXml() throws XmlUtilException, MetadataUtilsException {
        XmlFile xmlFile = createCuidXmlFile("main-cm29gm7v600276e56hvqz1k4g-en.xml", "cm29gm7v600276e56hvqz1k4g");
        ReferenceFieldInfo coteFieldInfo = createCoteFieldInfo("COM(2024) 1811");
        MetadataUtil.processCote(coteFieldInfo, xmlFile);

        Node fileCuidNode = xmlFile.getElementByName("akn4eu:fileCUID");
        Assertions.assertNull(fileCuidNode);

        Node docCuidNode = xmlFile.getElementByName("akn4eu:docCUID");
        Assertions.assertNull(docCuidNode);
    }

    @Test
    public void testAddCoteToCuidInNotMainXml() throws XmlUtilException, MetadataUtilsException {
        XmlFile xmlFile = createCuidXmlFile("notMain-cm29gm7v600276e56hvqz1k4g-en.xml", "cm29gm7v600276e56hvqz1k4g");
        ReferenceFieldInfo coteFieldInfo = createCoteFieldInfo("COM(2024) 1811");
        MetadataUtil.processCote(coteFieldInfo, xmlFile);

        Node fileCuidNode = xmlFile.getElementByName("akn4eu:fileCUID");
        Assertions.assertNotNull(fileCuidNode);
        Assertions.assertEquals("cm29gm7v600276e56hvqz1k4g", XmlUtil.getNodeAttributeValue(fileCuidNode, "value"));

        Node docCuidNode = xmlFile.getElementByName("akn4eu:docCUID");
        Assertions.assertNull(docCuidNode);
    }

    private XmlFile createCuidXmlFile(String filename, String cuid) throws XmlUtilException {
        XmlFile xmlFile = XmlUtil.newXmlFile();
        xmlFile.setName(filename);
        Node rootNode = xmlFile.createRoot("doc");

        Node metaNode = xmlFile.newElement("meta");
        rootNode.appendChild(metaNode);

        Node identiciationNode = xmlFile.newElement("identification");
        metaNode.appendChild(identiciationNode);

        Node frbrWorkNode = xmlFile.newElement("FRBRWork");
        identiciationNode.appendChild(frbrWorkNode);

        Node preservationNode = xmlFile.newElement("preservation");
        frbrWorkNode.appendChild(preservationNode);

        Node fileCuidNode = xmlFile.newElement("akn4eu:fileCUID");
        XmlUtil.setNodeAttributeValue(fileCuidNode, "value", cuid);
        preservationNode.appendChild(fileCuidNode);

        Node docCuidNode = xmlFile.newElement("akn4eu:docCUID");
        XmlUtil.setNodeAttributeValue(docCuidNode, "value", cuid);
        preservationNode.appendChild(docCuidNode);

        return xmlFile;
    }

    @Test
    public void testAssociatedReferences() throws MetadataUtilsException,XmlUtilException {
        final MultipleReferencesFieldInfo referencesFieldInfo = (MultipleReferencesFieldInfo) MetadataUtil.parseLinkedDocuments("{SEC(2021) 11 jcwtest5} - {SWD(2021) 42 final} - {SWD(2021) 43 final}");
        final XmlFile xmlFile = createAssociatedReferencesXmlFile("main.xml");
        MetadataUtil.processLinkedDocuments(referencesFieldInfo, xmlFile);

        Node referencesContainer = xmlFile.getElementByName("container");
        Assertions.assertFalse(XmlUtil.isNodeEmpty(referencesContainer));
        Assertions.assertFalse(XmlUtil.nodeHasAttribute(referencesContainer, "class"));
        Assertions.assertTrue(referencesContainer.hasChildNodes());

        NodeList childNodes = referencesContainer.getChildNodes();
        Assertions.assertEquals(3, childNodes.getLength());
        for (int i=0; i<childNodes.getLength(); i++) {
            final Node referenceNode = childNodes.item(i);
            String xmlId = XmlUtil.getNodeAttributeValue(referenceNode, "xml:id");
            Assertions.assertNotNull(xmlId);
            Assertions.assertFalse(xmlId.isEmpty());
            Assertions.assertFalse(xmlId.startsWith("_"));
        }
    }

    @Test
    public void testMissingAssociatedReferences() throws MetadataUtilsException,XmlUtilException {
        final MultipleReferencesFieldInfo referencesFieldInfo = (MultipleReferencesFieldInfo) MetadataUtil.parseLinkedDocuments("");
        final XmlFile xmlFile = createAssociatedReferencesXmlFile("main.xml");
        MetadataUtil.processLinkedDocuments(referencesFieldInfo, xmlFile);

        Node referencesContainer = xmlFile.getElementByName("container");
        Assertions.assertTrue(XmlUtil.isNodeEmpty(referencesContainer));
    }

    private XmlFile createAssociatedReferencesXmlFile(String filename) throws XmlUtilException {
        XmlFile xmlFile = XmlUtil.newXmlFile();
        xmlFile.setName(filename);
        Node rootNode = xmlFile.createRoot("doc");

        Node coverpageNode = xmlFile.newElement("coverPage");
        XmlUtil.setNodeAttributeValue(coverpageNode, "xml:id", "coverpage__container");
        rootNode.appendChild(coverpageNode);

        Node referencesContainerNode = xmlFile.newElement("container");
        XmlUtil.setNodeAttributeValue(referencesContainerNode, "name", "associatedReferences");
        XmlUtil.setNodeAttributeValue(referencesContainerNode, "class", "template");
        XmlUtil.setNodeAttributeValue(referencesContainerNode, "xml:id", "coverpage__container_associatedReferences");
        coverpageNode.appendChild(referencesContainerNode);

        Node referenceNode = xmlFile.newElement("p");
        XmlUtil.setNodeAttributeValue(referenceNode, "xml:id", "coverpage__container_2__p");

        return xmlFile;
    }

    private ReferenceFieldInfo createCoteFieldInfo(String fieldValue) throws MetadataUtilsException {
        return (ReferenceFieldInfo)MetadataUtil.parseCote(fieldValue, MetadataFieldType.COTE);
    }

    @Test
    public void testPreFinalizationLegNameWithoutInstitutionalReference() {
        ApplyMetadataRequest.ActionNode actionNode = getDummyActionNode();
        actionNode.setFields(Collections.singletonList(createFinalCoteNode("COM(2022) 666")));

        ApplyMetadataRequest.TaskNode taskNode = getDummyTaskNode();
        taskNode.setActions(Collections.singletonList(actionNode));
        ApplyMetadataRequest.DocumentNode documentNode = getDummyDocumentNode();
        taskNode.setDocument(documentNode);

        ApplyMetadataRequest request = getDummyMetadataRequest();
        request.setTasks(Collections.singletonList(taskNode));

        String legName = MetadataUtil.buildPrefinalizationLegName(request);
        Assertions.assertEquals("PROP_ACT-COM(2022)_666-final-en.leg", legName);
    }

    @Test
    public void testPreFinalizationLegNameWithInstitutionalReference() {
        ApplyMetadataRequest.ActionNode actionNode = getDummyActionNode();
        actionNode.setFields(Collections.singletonList(createCoteNode("COM(2022) 666")));

        ApplyMetadataRequest.TaskNode taskNode = getDummyTaskNode();
        taskNode.setActions(Collections.singletonList(actionNode));
        ApplyMetadataRequest.DocumentNode documentNode = getDummyDocumentNode();
        taskNode.setDocument(documentNode);

        ApplyMetadataRequest request = getDummyMetadataRequest();
        request.setTasks(Collections.singletonList(taskNode));

        String legName = MetadataUtil.buildPrefinalizationLegName(request);
        Assertions.assertEquals("PROP_ACT-COM(2022)_666-en.leg", legName);
    }

    @Test
    public void testPreFinalizationLegNameWithInstitutionalReferenceAndFinalCote() {
        ApplyMetadataRequest.ActionNode actionNode = getDummyActionNode();
        actionNode.setFields(Collections.singletonList(createFinalCoteNode("COM(2022) 666")));

        ApplyMetadataRequest.TaskNode taskNode = getDummyTaskNode();
        taskNode.setActions(Collections.singletonList(actionNode));
        ApplyMetadataRequest.DocumentNode documentNode = getDummyDocumentNode();
        taskNode.setDocument(documentNode);

        ApplyMetadataRequest request = getDummyMetadataRequest();
        request.setTasks(Collections.singletonList(taskNode));

        String legName = MetadataUtil.buildPrefinalizationLegName(request);
        Assertions.assertEquals("PROP_ACT-COM(2022)_666-final-en.leg", legName);
    }

    @Test
    public void testIsDocumentXmlFilename() {
        String fileNameSuffix = "-cm3rbjrge0004si76xfw7zuq7-en.xml";

        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("ANNEX" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("BILL" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("EXPL_MEMORANDUM" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("EXPL_COUNCIL" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("main" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("MEMORANDUM" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("REG" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("REG_DEL" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("REG_IMPL" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("DIR" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("DIR_DEL" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("DIR_IMPL" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("DEC" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("DEC_DEL" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("DEC_IMPL" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("FINANCIAL_STATEMENT" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("STAT_FINANCE" + fileNameSuffix));
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFilename("STAT_DIGIT_FINANCE" + fileNameSuffix));
        Assertions.assertFalse(MetadataUtil.isDocumentXmlFilename("main-cm3rbjrge0004si76xfw7zuq7-en.css"));
        Assertions.assertFalse(MetadataUtil.isDocumentXmlFilename("MY_DOC" + fileNameSuffix));
    }

    @Test
    public void testIsDocumentXmlFileForDocElement() throws XmlUtilException {
        final XmlFile xmlFile = XmlUtil.newXmlFile();
        xmlFile.setName("EXPL_MEMORANDUM-cm3rbjrge0004si76xfw7zuq7-en.xml");
        final Node rootNode = xmlFile.createRoot("akomaNtoso");

        final Node docNode = xmlFile.newElement("doc");
        rootNode.appendChild(docNode);
        XmlUtil.setNodeAttributeValue(docNode, "name", "EXPL_MEMORANDUM");
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFile(xmlFile));
    }

    @Test
    public void testIsDocumentXmlFileForBillElement() throws XmlUtilException {
        final XmlFile xmlFile = XmlUtil.newXmlFile();
        xmlFile.setName("REG-cm3rbjrge0004si76xfw7zuq7-en.xml");
        final Node rootNode = xmlFile.createRoot("akomaNtoso");

        final Node billNode = xmlFile.newElement("bill");
        rootNode.appendChild(billNode);
        XmlUtil.setNodeAttributeValue(billNode, "name", "REG");
        Assertions.assertTrue(MetadataUtil.isDocumentXmlFile(xmlFile));
    }

    @Test
    public void testIsDocumentXmlFileMissingDocElement() throws XmlUtilException {
        final XmlFile xmlFile = XmlUtil.newXmlFile();
        xmlFile.setName("MYDOC-cm3rbjrge0004si76xfw7zuq7-en.xml");
        Node rootNode = xmlFile.createRoot("akomaNtoso");
        Assertions.assertFalse(MetadataUtil.isDocumentXmlFile(xmlFile));
    }

    @Test
    public void testIsDocumentXmlFileMissingNameAttribute() throws XmlUtilException {
        final XmlFile xmlFile = XmlUtil.newXmlFile();
        xmlFile.setName("MYDOC-cm3rbjrge0004si76xfw7zuq7-en.xml");
        Node rootNode = xmlFile.createRoot("akomaNtoso");
        rootNode.appendChild(xmlFile.newElement("doc"));
        Assertions.assertFalse(MetadataUtil.isDocumentXmlFile(xmlFile));
    }

    @Test
    public void testIsDocumentXmlFileEmptyNameAttribute() throws XmlUtilException {
        final XmlFile xmlFile = XmlUtil.newXmlFile();
        xmlFile.setName("MYDOC-cm3rbjrge0004si76xfw7zuq7-en.xml");
        Node rootNode = xmlFile.createRoot("akomaNtoso");
        XmlUtil.setNodeAttributeValue(rootNode, "name", "");
        rootNode.appendChild(xmlFile.newElement("doc"));
        Assertions.assertFalse(MetadataUtil.isDocumentXmlFile(xmlFile));
    }

    @Test
    public void testIsPresidentRole() {
        for (String spelling : MetadataUtil.ROLE_PRESIDENT){
            Assertions.assertTrue(MetadataUtil.isRolePresident(spelling));
        }
    }

    @Test
    public void testIsVicePresidentRole() {
        for (String spelling : MetadataUtil.ROLE_VICE_PRESIDENT){
            Assertions.assertTrue(MetadataUtil.isRoleVicePresident(spelling));
        }
    }

    @Test
    public void testIsDirectorRole() {
        for (String spelling : MetadataUtil.ROLE_DIRECTOR){
            Assertions.assertTrue(MetadataUtil.isRoleDirector(spelling));
        }
    }

    @Test
    public void testIsDirectorGeneralRole() {
        for (String spelling : MetadataUtil.ROLE_DIRECTOR_GENERAL){
            Assertions.assertTrue(MetadataUtil.isRoleDirectorGeneral(spelling));
        }
    }

    @Test
    public void testIsHeadOfServiceRole() {
        for (String spelling : MetadataUtil.ROLE_HEAD_OF_SERVICE){
            Assertions.assertTrue(MetadataUtil.isRoleHeadOfService(spelling));
        }
    }

    @Test
    public void testIsHeadOfUnitRole() {
        for (String spelling : MetadataUtil.ROLE_HEAD_OF_UNIT){
            Assertions.assertTrue(MetadataUtil.isRoleHeadOfUnit(spelling));
        }
    }

    @Test
    public void testIsMemberOfCommissionRole() {
        for (String spelling : MetadataUtil.ROLE_MEMBER_OF_THE_COMMISSION){
            Assertions.assertTrue(MetadataUtil.isRoleMemberOfTheCommission(spelling));
        }
    }

    @Test
    public void testIsSecretariesRole() {
        for (String spelling : MetadataUtil.ROLE_SECRETARIES){
            Assertions.assertTrue(MetadataUtil.isRoleSecretaries(spelling));
        }
    }

    private ApplyMetadataRequest getDummyMetadataRequest() {
        return new ApplyMetadataRequest("http://example.com/test",
                "1.0.0", "1900-01-01T00:00:01.000+02:00", "12345");
    }

    private ApplyMetadataRequest.DocumentNode getDummyDocumentNode() {
        return new ApplyMetadataRequest.DocumentNode("zip://PROP_ACT-clujy4npp0000mg34snvwwcd0-en.leg",
                "PROP_ACT-clujy4npp0000mg34snvwwcd0-en.leg",
                "application/zip",
                "_body_cmp_1__dref_2");
    }

    private ApplyMetadataRequest.TaskNode getDummyTaskNode() {
        return new ApplyMetadataRequest.TaskNode("1");
    }

    private ApplyMetadataRequest.ActionNode getDummyActionNode() {
        return new ApplyMetadataRequest.ActionNode("InsertData", "true");
    }

    private ApplyMetadataRequest.FieldNode createCoteNode(final String value) {
        return new ApplyMetadataRequest.FieldNode("cote", value);
    }

    private ApplyMetadataRequest.FieldNode createFinalCoteNode(final String value) {
        return new ApplyMetadataRequest.FieldNode("finalCote", value);
    }
}
