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
package eu.europa.ec.digit.leos.pilot.export.service.impl;

import eu.europa.ec.digit.leos.pilot.export.exception.ToolboxServiceException;
import eu.europa.ec.digit.leos.pilot.export.model.ImportOptionsFormat;
import eu.europa.ec.digit.leos.pilot.export.service.ConfigurationService;
import eu.europa.ec.digit.leos.pilot.export.service.ToolboxService;
import eu.europa.ec.digit.leos.pilot.export.util.HttpUtils;
import eu.europa.ec.digit.leos.pilot.export.util.StringUtil;
import eu.europa.ec.digit.leos.pilot.export.util.XmlUtil;
import eu.europa.ec.digit.leos.pilot.export.util.XmlUtil.XmlFile;
import eu.europa.ec.digit.leos.pilot.export.util.ZipUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.w3c.dom.Element;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.HashMap;

@Service
public class ToolboxServiceImpl implements ToolboxService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ToolboxServiceImpl.class);

    private final ConfigurationService configurationService;

    public ToolboxServiceImpl(ConfigurationService configurationService){
        this.configurationService = configurationService;
    }

    @Override
    public byte[] sendLegToConverter(byte[] legFile, String legName, String importOptions, ImportOptionsFormat importOptionsFormat)
            throws ToolboxServiceException, IOException {
        byte[] proposalZip = this.createProposalZip(legFile, legName, importOptions, importOptionsFormat);
        byte[] toolboxZip = this.createToolboxZip(proposalZip);
        return new byte[0];
    }

    /**
     * Creates the proposal zip file including the LEG file and the content file
     * @param legFile Data of the LEG file zip
     * @param legName Name of the LEG file
     * @param importOptions Content of the context.(xml | json) that is needed from the converter
     * @param importOptionsFormat Format of the import options (XML or JSON)
     * @return Zip content as byte array
     * */
    private byte[] createProposalZip(byte[] legFile, String legName, String importOptions, ImportOptionsFormat importOptionsFormat)
            throws ToolboxServiceException, IOException {
        if (StringUtil.isEmpty(importOptions)) {
            throw ToolboxServiceException.createInvalidImportOptionsException();
        }

        Map<String,Object> zipContent = new HashMap<>();
        String contentFileName = ImportOptionsFormat.JSON.equals(importOptionsFormat) ? "content.json" : "content.xml";
        zipContent.put(contentFileName, importOptions.getBytes(StandardCharsets.UTF_8));
        zipContent.put(legName, legFile);
        return ZipUtil.zipByteArray(zipContent);
    }

    private byte[] createToolboxZip(byte[] proposalZip) throws IOException {
        byte[] manifestXml = this.buildManifestXml();
        byte[] mimetypeFile = this.buildMimeTypeFile();

        Map<String,Object> zipContent = new HashMap<>();
        zipContent.put("manifest.xml", manifestXml);
        zipContent.put("mimetype", mimetypeFile);
        zipContent.put("Proposal.zip", proposalZip);
        return ZipUtil.zipByteArray(zipContent);
    }

    /**
     * Creates the manifest xml that is needed from the code converter
     * */
    private byte[] buildManifestXml() {
        try {
            XmlFile xmlFile = XmlUtil.newXmlFile();
            Element rootNode = xmlFile.createRoot("toolboxManifest");
            XmlUtil.setNodeAttributeValue(rootNode, "xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance");
            XmlUtil.setNodeAttributeValue(rootNode, "xmlns:xsd", "http://www.w3.org/2001/XMLSchema");

            Element fileNode = xmlFile.newElement("file");
            XmlUtil.setNodeAttributeValue(fileNode, "id", "File01");
            XmlUtil.setNodeAttributeValue(fileNode, "purged", "false");
            XmlUtil.setNodeAttributeValue(fileNode, "created", "false");
            fileNode.setTextContent("Proposal.zip");
            Element filesNode = xmlFile.newElement("files");
            filesNode.appendChild(fileNode);

            Element actionNode = xmlFile.newElement("action");
            XmlUtil.setNodeAttributeValue(actionNode, "id", "Action01");
            XmlUtil.setNodeAttributeValue(actionNode, "name", "AkomaNtosoToLegisWrite");
            XmlUtil.setNodeAttributeValue(actionNode, "startTime", "0001-01-01T00:00:00");
            XmlUtil.setNodeAttributeValue(actionNode, "endTime", "0001-01-01T00:00:00");

            Element keyNode = xmlFile.newElement("key");
            keyNode.appendChild(xmlFile.createTextNode("inputfile"));
            Element valueNode = xmlFile.newElement("value");
            valueNode.appendChild(xmlFile.createTextNode("File01"));

            Element dataNode = xmlFile.newElement("data");
            dataNode.appendChild(keyNode);
            dataNode.appendChild(valueNode);

            Element actionDataNode = xmlFile.newElement("actionData");
            actionDataNode.appendChild(dataNode);
            actionNode.appendChild(actionDataNode);

            Element actionsNode = xmlFile.newElement("actions");
            actionsNode.appendChild(actionNode);

            rootNode.appendChild(filesNode);
            rootNode.appendChild(actionsNode);
            return xmlFile.getBytes();
        } catch(Exception ex) {
            return new byte[0];
        }
    }

    /**
     * Return the content of the mimetype file
     * */
    private byte[] buildMimeTypeFile() {
        return "application/ToolboxCoDe".getBytes(StandardCharsets.UTF_8);
    }

    private byte[] sendZip(byte[] toolboxZip) {
        try {
            HttpUtils.createHttpClient().doPost(this.getToolboxUrl(), new HashMap<>(), new HashMap<>(), toolboxZip);
        }
        return null;
    }

    private String getToolboxUrl() {
        String toolboxUrl = this.configurationService.getLegisWriteUrl().endsWith("/") ? this.configurationService.getLegisWriteUrl()
                : this.configurationService.getLegisWriteUrl() + "/";
        return this.configurationService.getLegisWriteConverterUri().startsWith("/") ? this.configurationService.getLegisWriteConverterUri().substring(1)
                : this.configurationService.getLegisWriteConverterUri();
    }
}
