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
package eu.europa.ec.leos.services.support;

import com.google.common.collect.ImmutableMap;
import eu.europa.ec.leos.i18n.MessageHelper;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.vo.structure.OptionsType;
import eu.europa.ec.leos.vo.structure.TocItem;
import eu.europa.ec.leos.vo.toc.TableOfContentItemVO;
import io.atlassian.fugue.Pair;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.apache.tika.Tika;
import org.apache.tika.io.TikaInputStream;
import org.jsoup.Jsoup;
import org.jsoup.parser.Parser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.util.UriUtils;

import javax.xml.XMLConstants;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;

import org.verapdf.gf.foundry.VeraGreenfieldFoundryProvider;
import org.verapdf.pdfa.Foundries;
import org.verapdf.pdfa.PDFAParser;
import org.verapdf.pdfa.PDFAValidator;
import org.verapdf.pdfa.results.ValidationResult;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamReader;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class XmlHelper {
    protected static final Logger LOG = LoggerFactory.getLogger(XmlHelper.class);

    public static final Charset UTF_8 = Charset.forName("UTF-8");
    public static final String OPEN_TAG = "<";
    public static final String CLOSE_TAG = ">";
    public static final String OPEN_END_TAG = "</";
    public static final String CLOSE_END_TAG = "/>";
    public static final String XML_DOC_EXT = ".xml";

    public static final String MARKER_ATTRIBUTE = "marker";
    public static final String PLACEMENT = "placement";
    public static final String BOTTOM = "bottom";

    public static final String AKNBODY = "aknbody";
    public static final String DOC = "doc";
    public static final String BILL = "bill";
    public static final String MEMORANDUM = "memorandum";
    public static final String FINANCIAL_STATEMENT = "FinancialStatement";
    public static final String PROPOSAL = "proposal";
    public static final String AKOMANTOSO = "akomaNtoso";
    public static final String META = "meta";
    public static final String XML_STYLESHEET = "xml-stylesheet";
    public static final String BLOCKCONTAINER = "blockContainer";
    public static final String AUTHORIAL_NOTE = "authorialNote";
    public static final String MATHJAX = "mathjax";
    public static final String MREF = "mref";
    public static final String REF = "ref";
    public static final String HREF = "href";
    public static final String BOLD = "b";
    public static final String ITALICS = "i";
    public static final String UNDERLINE = "u";
    public static final String SUP = "sup";
    public static final String SUB = "sub";
    public static final String INLINE = "inline";
    public static final String FORMULA = "formula";
    public static final String INTRO = "intro";
    public static final String HEADING = "heading";
    public static final String NUM = "num";
    public static final String P = "p";
    public static final String AKNP = "aknp";
    public static final String IMG = "img";
    public static final String COVERPAGE = "coverPage";
    public static final String ATTACHMENTS = "attachments";
    public static final String ATTACHMENT = "attachment";

    public static final String EC = "ec";
    public static final String CN = "cn";
    public static final String LS = "ls";

    public static final String PREFACE = "preface";
    public static final String PREAMBLE = "preamble";
    public static final String CITATIONS = "citations";
    public static final String CITATION = "citation";
    public static final String RECITALS = "recitals";
    public static final String RECITAL = "recital";
    public static final String BODY = "body";
    public static final String PART = "part";
    public static final String TITLE = "title";
    public static final String DIVISION = "division";
    public static final String CHAPTER = "chapter";
    public static final String SECTION = "section";
    public static final String ARTICLE = "article";
    public static final String PARAGRAPH = "paragraph";
    public static final String SUBPARAGRAPH = "subparagraph";
    public static final String LIST = "list";
    public static final String POINT = "point";
    public static final String INDENT = "indent";
    public static final String SUBPOINT = "alinea";
    public static final String TABLE = "table";
    public static final String SUBPOINT_LABEL = "subparagraph";
    public static final String CLAUSE = "clause";
    public static final String CONCLUSIONS = "conclusions";
    public static final String ORGANIZATION = "organization";
    public static final String SIGNATURE = "signature";
    public static final String ROLE = "role";
    public static final String PERSON = "person";
    public static final String MAIN_BODY = "mainBody";
    public static final String TBLOCK = "tblock";
    public static final String LEVEL = "level";
    public static final String CONTENT = "content";
    public static final String CROSSHEADING = "crossHeading";
    public static final String BLOCK = "block";
    public static final String TLC_CONCEPT = "TLCConcept";
    public static final String EXPL_COUNCIL = "EXPL_COUNCIL";
    public static final List<String> HIGHER_ELEMENTS = Arrays.asList(PART, TITLE, CHAPTER, SECTION);
    public static final List<String> OJ_IMPORT_ELEMENTS = Arrays.asList(PART, TITLE, CHAPTER, SECTION, ARTICLE, RECITALS, RECITAL);

    public static final String ID = "id";
    public static final String XMLID = "xml:id";
    public static final String LEOS_HTML_OL_ID_ATTR = "leos:listIdAttr";
    public static final String LEOS_REF = "leos:ref";
    public static final String LEOS_OPTIONAL = "leos:optional";
    public static final String LEOS_GROUP = "leos:group";
    public static final String INLINE_NUM = "crossHnum";
    public static final String SIGNATORY = "signatory";
    public static final String INDENT_LEVEL_PROPERTY = "--indent-level";
    public static final String INLINE_NUM_PROPERTY = "--inline-num";
    public static final String STYLE = "style";
    public static final String WHITESPACE = " ";
    public static final String REFERS_TO_ATTR = "refersTo";
    public static final String TLC_CONCEPT_INP_ID = "INP";
    public static final String INTRODUCTORY_PART = "~INP";
    public static final String TLC_CONCEPT_WRP_ID = "WRP";
    public static final String ENDING_PART = "~WRP";

    public static final String LEOS_ANONYMOUS = "Anonymous";
    public static final String LEOS_UID = "leos:uid";
    public static final String LEOS_TITLE = "leos:title";
    public static final String LEOS_ORIGIN_ATTR = "leos:origin";
    public static final String LEOS_INITIAL_NUM = "leos:initial-num";
    public static final String LEOS_DELETABLE_ATTR = "leos:deletable";
    public static final String LEOS_EDITABLE_ATTR = "leos:editable";
    public static final String LEOS_ALTERNATIVE_ATTR = "leos:alternative";
    public static final String LEOS_OPTION_LIST_ATTR = "leos:optionlist";
    public static final String LEOS_SELECTED_OPTION_ATTR = "leos:selectedoption";
    public static final String LEOS_REPEATED_ATTR = "leos:repeated";
    public static final String LEOS_AFFECTED_ATTR = "leos:affected";
    public static final String LEOS_CROSS_HEADING_BLOCK_NAME = "leos:name";
    public static final String LEOS_REF_BROKEN_ATTR = "leos:broken";
    public static final String LEOS_DEPTH_ATTR = "leos:depth";

    // Track Changes
    public static final String LEOS_ACTION_ATTR = "leos:action";
    public static final String LEOS_TITLE_ATTR = "leos:title";
    public static final String LEOS_UID_ATTR = "leos:uid";
    public static final String LEOS_INITIAL_NUM_ATTR = "leos:initial-num";
    public static final String LEOS_TC_ORIGINAL_NUMBER = "leos:tc-original-number";
    public static final String LEOS_TC_ORIGINAL_ITEM_TYPE = "leos:tc-original-item-type";
    public static final String LEOS_ACTION_ENTER = "leos:action-enter";
    public static final String LEOS_UID_ENTER = "leos:uid-enter";
    public static final String LEOS_TITLE_ENTER = "leos:title-enter";
    public static final String LEOS_ACTION_NUMBER = "leos:action-number";
    public static final String LEOS_UID_NUMBER = "leos:uid-number";
    public static final String LEOS_TITLE_NUMBER = "leos:title-number";
    public static final String LEOS_TC_INSERT_ACTION = "insert";
    public static final String LEOS_TC_DELETE_ACTION = "delete";
    public static final String LEOS_TC_MOVE_ACTION = "move";
    public static final String LEOS_TC_MOVE_TO_ORIGIN_ACTION = "move-to-origin";
    public static final String LEOS_TC_DELETE_ELEMENT_NAME = "del";
    public static final String LEOS_TC_INSERT_ELEMENT_NAME = "ins";

    public static final String LEOS_LIST_TYPE_ATTR = "leos:list-type";
    public static final String LEOS_CROSSHEADING_TYPE = "leos:crossheading-type";

    public static final String LEOS_SOFT_ACTION_ATTR = "leos:softaction";
    public static final String LEOS_SOFT_ACTION_ROOT_ATTR = "leos:softactionroot";
    public static final String LEOS_SOFT_MOVED_LABEL_ATTR = "leos:softmove_label";
    public static final String LEOS_SOFT_USER_ATTR = "leos:softuser";
    public static final String LEOS_SOFT_DATE_ATTR = "leos:softdate";
    public static final String LEOS_SOFT_ACTION_DELETE = "del";
    public static final String LEOS_SOFT_ACTION_ADD = "add";
    public static final String MOVE_TO = "move_to";
    public static final String MOVE_FROM = "move_from";
    public static final String TRANS = "trans";
    public static final String LEOS_SOFT_MOVE_TO = "leos:softmove_to";
    public static final String LEOS_SOFT_MOVE_FROM = "leos:softmove_from";
    public static final String LEOS_RENUMBER_ORIGIN = "leos:renumber-origin";
    public static final String LEOS_ID_TO_BE_REMOVED = "leos:id-to-be-removed";
    public static final String LEOS_ID_TO_BE_RESTORED = "leos:id-to-be-restored";
    public static final String LEOS_SOFT_TRANS_FROM = "leos:softtrans_from";
    public static final String SOFT_MOVE_PLACEHOLDER_ID_PREFIX = "moved" + IdGenerator.PREFIX_DELIMITER;
    public static final String SOFT_DELETE_PLACEHOLDER_ID_PREFIX = "deleted" + IdGenerator.PREFIX_DELIMITER;
    public static final String SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX = "transformed" + IdGenerator.PREFIX_DELIMITER;
    public static final String SOFT_SPLITTED_PLACEHOLDER_ID_PREFIX = "splitted" + IdGenerator.PREFIX_DELIMITER;
    public static final String SOFT_TEMP_PLACEHOLDER_ID_PREFIX = "temp" + IdGenerator.PREFIX_DELIMITER;
    public static final String TOGGLED_TO_NUM = "toggled_to_num";
    public static final String BACK_TO_NUM_FROM_SOFT_DELETED = "back_to_num_from_soft_deleted";
    public static final String STATUS_IGNORED_ATTR = "status";
    public static final String STATUS_IGNORED_ATTR_VALUE = "ignored";

    public static final String CLONED_PROPOSAL_REF = "clonedProposalRef";
    public static final String CLONED_TARGET_USER = "targetUser";
    public static final String CLONED_CREATION_DATE = "creationDate";
    public static final String CLONED_STATUS = "status";
    public static final String LEOS_MERGE_ACTION_ATTR = "leos:mergeAction";

    public static final String LEOS_INDENT_LEVEL_ATTR = "leos:indent-level";
    public static final String LEOS_INDENT_NUMBERED_ATTR = "leos:indent-numbered";
    public static final String LEOS_INDENT_ORIGIN_TYPE_ATTR = "leos:indent-origin-type";
    public static final String LEOS_INDENT_ORIGIN_INDENT_LEVEL_ATTR = "leos:indent-origin-indent-level";
    public static final String LEOS_INDENT_ORIGIN_NUM_ID_ATTR = "leos:indent-origin-num-id";
    public static final String LEOS_INDENT_ORIGIN_NUM_ATTR = "leos:indent-origin-num";
    public static final String LEOS_INDENT_ORIGIN_NUM_ORIGIN_ATTR = "leos:indent-origin-num-origin";
    public static final String LEOS_INDENT_UNUMBERED_PARAGRAPH = "leos:indent-unumbered-paragraph";
    public static final String LEOS_AUTO_NUM_OVERWRITE = "leos:auto-num-overwrite";
    public static final String LEOS_RENUMBERED = "leos:renumbered";
    public static final String LEOS_SPLIT_CONTENT_ATTR = "leos:split-content";
    public static final String LEOS_SPLIT_PARENT = "parent";
    public static final String LEOS_SPLIT_CHILD = "child";
    public static final String LEOS_UPDATE_TRANSLATION = "leos:update-translation";

    public static final String EMPTY_STRING = "";
    public static final String NON_BREAKING_SPACE = "\u00A0";
    public static final String CLASS_ATTR = "class";
    public static final String DIV = "div";
    public static final String ORIENTATION_LANDSCAPE = "landscape";
    public static final String ORIENTATION_PORTRAIT = "portrait";
    public static final String ORIENTATION  = "orientation";
    public static final String HIGHER_DIVISION  = "higherdivision";

    public static final String ID_PLACEHOLDER = "${id}";
    public static final String ID_PLACEHOLDER_ESCAPED = "\\Q${id}\\E";
    private static final String NUM_PLACEHOLDER = "${num}";
    private static final String NUM_PLACEHOLDER_ESCAPED = "\\Q${num}\\E";
    private static final String HEADING_PLACEHOLDER = "${heading}";
    private static final String HEADING_PLACEHOLDER_ESCAPED = "\\Q${heading}\\E";
    private static final String CONTENT_TEXT_PLACEHOLDER = "${default.content.text}";
    private static final String CONTENT_TEXT_PLACEHOLDER_ESCAPED = "\\Q${default.content.text}\\E";

    public static final String LEVEL_NUM_SEPARATOR = ".";
    public static final String DOC_FILE_NAME_SEPARATOR = "-";

    public static final List<String> ELEMENTS_IN_TOC = Arrays.asList(PART, TITLE, CHAPTER, SECTION,
                                                                    ARTICLE, PARAGRAPH, SUBPARAGRAPH, POINT, SUBPOINT, INDENT, LIST,
                                                                    CITATION, RECITAL,
                                                                    LEVEL, CROSSHEADING, DIVISION);
    public static final List<String> ELEMENTS_TO_BE_PROCESSED_FOR_NUMBERING = Arrays.asList(ARTICLE, PARAGRAPH, SUBPARAGRAPH, POINT, SUBPOINT, INDENT, LEVEL);
    public static final List<String> ELEMENTS_TO_BE_NUMBERED = Arrays.asList(ARTICLE, PARAGRAPH, POINT, LEVEL);
    public static final List<String> STYLING_ELEMENTS = Arrays.asList(BOLD, ITALICS, UNDERLINE, SUP, SUB);
    public static final List<String> INLINE_ELEMENTS = Arrays.asList(AUTHORIAL_NOTE, MATHJAX, MREF, REF, BOLD, ITALICS, UNDERLINE, SUP, SUB, INLINE);
    private static final List<String> ELEMENTS_TO_REMOVE_FROM_CONTENT = Arrays.asList(INLINE, AUTHORIAL_NOTE);
    public static final List<String> ELEMENTS_TO_HIDE_CONTENT = Arrays.asList(PREFACE, PREAMBLE, CITATIONS, RECITALS, BODY, MAIN_BODY);
    public static final List<String> ELEMENTS_WITH_TEXT = Arrays.asList(CROSSHEADING.toLowerCase(), BLOCK);
    public static final List<String> SOFT_ACTIONS_PREFIXES = Arrays.asList(SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX, SOFT_MOVE_PLACEHOLDER_ID_PREFIX, SOFT_DELETE_PLACEHOLDER_ID_PREFIX);

    public static final String XML_NAME = "name";
    public static final String XML_SHOW_AS = "showAs";

    public static final String ANNEX = "Annex";
    public static final String ANNEX_FILE_PREFIX = "ANNEX";
    public static final String REG_FILE_PREFIX = "REG";
    public static final String DIR_FILE_PREFIX = "DIR";
    public static final String DEC_FILE_PREFIX = "DEC";
    public static final String MEMORANDUM_FILE_PREFIX = "EXPL_MEMORANDUM";
    public static final String STAT_DIGIT_FINANC_LEGIS_FILE_PREFIX = "STAT_DIGIT_FINANC_LEGIS";
    public static final String PROPOSAL_FILE = "main";
    public static final String PROP_ACT = "PROP_ACT";
    public static final String ACT_AUTO_COM = "ACT_AUTO_COM";
    public static final String COUNCIL_EXPLANATORY = "EXPL_COUNCIL";
    public static final String STAT_DIGIT_FINANC_LEGIS = "STAT_DIGIT_FINANC_LEGIS";

    public static final String CONTENT_REMOVED_CLASS = "leos-content-removed";
    public static final String CONTENT_NEW_CLASS = "leos-content-new";
    public static final String LIST_CLOSE = "</list>";
    public static final String PARA_START = "<paragraph>";
    public static final String PARA_END = "</paragraph>";
    public static final String PARA_OPEN_TAG = "<paragraph";
    public static final String SUBPARA_END = "</subparagraph>";
    public static final String SUBPARA_REGEX = "<subparagraph[^>]*(?:>)";

    public static String extractContentFromTocItem(TableOfContentItemVO tocItem) {
        if (tocItem.getContent() == null) {
            return "";
        }
        Pair<Integer, Integer> indexes = getStartEndIndexesOfContent(tocItem);

        return tocItem.getContent().substring(indexes.left(), indexes.right());
    }

    public static String removeXmlTags(String content) {
        return content.replaceAll("<[^>]+>", "");
    }

    public static boolean containsXmlTags(String content) {
        return content.contains(OPEN_TAG) || content.contains(CLOSE_TAG);
    }

    private static Pair<Integer, Integer> getStartEndIndexesOfContent(TableOfContentItemVO tocItem) {
        String content = tocItem.getContent();
        boolean containTagContent = content.contains(OPEN_TAG + CONTENT) && content.contains(OPEN_END_TAG + CONTENT + CLOSE_TAG);
        String tagName = tocItem.getTagName().value();
        boolean containTagName = content.contains(OPEN_TAG + tagName.toLowerCase()) && content.contains(OPEN_END_TAG + tagName.toLowerCase(Locale.ROOT) + CLOSE_TAG);
        if (!containTagName) {
            containTagName = content.contains(OPEN_TAG + tagName) && content.contains(OPEN_END_TAG + tagName + CLOSE_TAG);
        } else {
            tagName = tagName.toLowerCase();
        }
        int startIndexContent = 0;
        int endIndexContent = content.length();
        if (containTagContent) {
            startIndexContent = content.indexOf(CLOSE_TAG, content.indexOf(OPEN_TAG + CONTENT)) + 1;
            endIndexContent = content.indexOf(OPEN_END_TAG + CONTENT + CLOSE_TAG, startIndexContent);
        } else if (containTagName) {
            startIndexContent = content.indexOf(CLOSE_TAG, content.indexOf(OPEN_TAG + tagName)) + 1;
            endIndexContent = content.indexOf(OPEN_END_TAG + tagName + CLOSE_TAG, startIndexContent);
        }

        String tmpContent = content.substring(startIndexContent, endIndexContent);
        boolean containP = tmpContent.contains(OPEN_TAG + P)
                && tmpContent.contains(OPEN_END_TAG + P + CLOSE_TAG);
        if (containP) {
            int startPTag = content.indexOf(OPEN_TAG + P, startIndexContent) + 1;
            startIndexContent = content.indexOf(CLOSE_TAG, startPTag) + 1;
            endIndexContent = content.indexOf(OPEN_END_TAG + P + CLOSE_TAG, startIndexContent);
        }
        boolean containInline = tmpContent.startsWith(OPEN_TAG + INLINE) && tmpContent.contains(XML_NAME.concat("=\"").concat(INLINE_NUM).concat("\""));
        if (containInline) {
            int startInlineTag = content.indexOf(OPEN_TAG + INLINE, startIndexContent) + 1;
            int indexEndOfInlineTag = content.indexOf(OPEN_END_TAG + INLINE + CLOSE_TAG, startInlineTag);
            if (indexEndOfInlineTag == -1) {
                startIndexContent = content.indexOf(CLOSE_END_TAG, startIndexContent) +  CLOSE_END_TAG.length();
            } else {
                startIndexContent = content.indexOf(OPEN_END_TAG + INLINE + CLOSE_TAG, startIndexContent) + new String(OPEN_END_TAG + INLINE + CLOSE_TAG).length();
            }
        }
        return new Pair<>(startIndexContent, endIndexContent);
    }

    public static String getTemplate(String tagName) {
        return "<" + tagName + " xml:id=\"" + IdGenerator.generateId() + "\"></" + tagName + ">";
    }

    public static String getTemplate(TocItem tocItem, MessageHelper messageHelper) {
        return getTemplate(tocItem, ImmutableMap.of(NUM, Collections.emptyMap(), HEADING, Collections.emptyMap(),
                CONTENT, Collections.singletonMap(CONTENT_TEXT_PLACEHOLDER_ESCAPED, getDefaultContentText(tocItem.getAknTag().value(), messageHelper))));
    }

    public static String getTemplate(TocItem tocItem, String num, MessageHelper messageHelper) {
        return getTemplate(tocItem, ImmutableMap.of(NUM, Collections.singletonMap(NUM_PLACEHOLDER_ESCAPED, StringUtils.isNotEmpty(num) && tocItem.isNumWithType() ? StringUtils.capitalize(tocItem.getAknTag().value()) + " " + num : num),
                HEADING, Collections.singletonMap(HEADING_PLACEHOLDER_ESCAPED, StringUtils.EMPTY), CONTENT, Collections.singletonMap(CONTENT_TEXT_PLACEHOLDER_ESCAPED, getDefaultContentText(tocItem.getAknTag().value(), messageHelper))));
    }

    public static String getTemplate(TocItem tocItem, String num, String heading, MessageHelper messageHelper) {
        return getTemplate(tocItem, ImmutableMap.of(NUM, Collections.singletonMap(NUM_PLACEHOLDER_ESCAPED, StringUtils.isNotEmpty(num)
                        && tocItem.isNumWithType()
                        ? StringUtils.capitalize(messageHelper.getMessage("toc.item.type." + tocItem.getAknTag().value() + ".number"))
                        + " " + num : num),
                HEADING, Collections.singletonMap(HEADING_PLACEHOLDER_ESCAPED, getHeadingText(tocItem.getAknTag().value(),heading, messageHelper) ), CONTENT,
                Collections.singletonMap(CONTENT_TEXT_PLACEHOLDER_ESCAPED, getDefaultContentText(tocItem.getAknTag().value(), messageHelper))));
    }

    public static String getTemplateForFinancialStatement(TocItem tocItem, MessageHelper messageHelper) {
    	Map<String, Map<String, String>> templateItems = ImmutableMap.of(NUM, Collections.emptyMap(), HEADING, Collections.emptyMap(),
                CONTENT, Collections.singletonMap(CONTENT_TEXT_PLACEHOLDER_ESCAPED, getDefaultContentText(tocItem.getAknTag().value(), messageHelper)));
        StringBuilder template = tocItem.getTemplate() != null ? new StringBuilder(tocItem.getTemplate()) : getDefaultTemplateForFinancialStatement(tocItem);
        return replaceContent(tocItem, templateItems, template);
    }

    private static String getTemplate(TocItem tocItem, Map<String, Map<String, String>> templateItems) {
        StringBuilder template = tocItem.getTemplate() != null ? new StringBuilder(tocItem.getTemplate()) : getDefaultTemplate(tocItem);
        return replaceContent(tocItem, templateItems, template);
    }
    
    private static String replaceContent(TocItem tocItem, Map<String, Map<String, String>> templateItems, StringBuilder template) {
    	   replaceAll(template, ID_PLACEHOLDER_ESCAPED, IdGenerator.generateId());

        replaceTemplateItems(template, NUM, tocItem.getItemNumber(), templateItems.get(NUM));
        replaceTemplateItems(template, HEADING, tocItem.getItemHeading(), templateItems.get(HEADING));
        replaceTemplateItems(template, CONTENT, OptionsType.MANDATORY, templateItems.get(CONTENT));

        return template.toString();
    }

    private static StringBuilder getDefaultTemplateForFinancialStatement(TocItem tocItem) {
        StringBuilder defaultTemplate = new StringBuilder("<" + tocItem.getAknTag().value() + " xml:id=\"" + ID_PLACEHOLDER + "\" " +
                LEOS_EDITABLE_ATTR+"=\"true\">");
        return appendContent(tocItem, defaultTemplate);
    }

    private static StringBuilder getDefaultTemplate(TocItem tocItem) {
        StringBuilder defaultTemplate = new StringBuilder("<" + tocItem.getAknTag().value() + " xml:id=\"" + ID_PLACEHOLDER + "\">");
        return appendContent(tocItem, defaultTemplate);
    }
    
    private static StringBuilder appendContent(TocItem tocItem, StringBuilder defaultTemplate) {
    	if (OptionsType.MANDATORY.equals(tocItem.getItemNumber()) || OptionsType.OPTIONAL.equals(tocItem.getItemNumber())) {
            defaultTemplate.append(tocItem.isNumberEditable() ? "<num>" + NUM_PLACEHOLDER + "</num>" : "<num leos:editable=\"false\">" + NUM_PLACEHOLDER + "</num>");
        }
        if (OptionsType.MANDATORY.equals(tocItem.getItemHeading()) || OptionsType.OPTIONAL.equals(tocItem.getItemHeading())) {
            defaultTemplate.append("<heading>" + HEADING_PLACEHOLDER + "</heading>");
        }
        defaultTemplate.append("<content><p>" + CONTENT_TEXT_PLACEHOLDER + "</p></content></" + tocItem.getAknTag().value() + ">");
        return defaultTemplate;
    }

    private static void replaceTemplateItems(StringBuilder template, String itemName, OptionsType itemOption, Map<String, String> templateItem) {
        if (OptionsType.MANDATORY.equals(itemOption)) {
            templateItem.forEach((itemPlaceHolder, itemValue) -> {
                replaceAll(template, itemPlaceHolder, StringUtils.isEmpty(itemValue) ? "" : itemValue);
            });
        } else if (OptionsType.OPTIONAL.equals(itemOption)) {
            templateItem.forEach((itemPlaceHolder, itemValue) -> {
                if (StringUtils.isEmpty(itemValue)) {
                    replaceAll(template, "<" + itemName + ".*?" + itemPlaceHolder + "</" + itemName + ">", "");
                } else {
                    replaceAll(template, itemPlaceHolder, itemValue);
                }
            });
        }
    }

    public static void replaceAll(StringBuilder sb, String toReplace, String replacement) {
        int start = 0;
        Matcher m = Pattern.compile(toReplace).matcher(sb);
        while (m.find(start)) {
            sb.replace(m.start(), m.end(), replacement);
            start = m.start() + replacement.length();
        }
    }

    private static String getHeadingText(String tocTagName, String heading, MessageHelper messageHelper) {
       String defaultHeadingContent = messageHelper.getMessage("toc.item.type." + tocTagName + ".heading");
        if (("toc.item.type." + tocTagName + ".heading").equals(defaultHeadingContent)) {
            return heading;
        }
        return defaultHeadingContent;
    }

    private static String getDefaultContentText(String tocTagName, MessageHelper messageHelper) {
        String defaultTextContent = messageHelper.getMessage("toc.item.template." + tocTagName + ".content.text");
        if (defaultTextContent.equals("toc.item.template." + tocTagName + ".content.text")) {
            defaultTextContent = messageHelper.getMessage("toc.item.template.default.content.text");
        }
        return defaultTextContent;
    }

    private static final ArrayList<String> prefixTobeUsedForChildren = new ArrayList<String>(Arrays.asList(ARTICLE, RECITALS, CITATIONS));

    public static String determinePrefixForChildren(String tagName, String idOfNode, String parentPrefix) {
        return prefixTobeUsedForChildren.contains(tagName) ? idOfNode : parentPrefix;  //if(root Node Name is in Article/Reictals/Citations..set the prefix)
    }

    private static final ArrayList<String> nodeToSkip = new ArrayList<String>(Arrays.asList(META));

    public static boolean skipNodeAndChildren(String tagName) {
        return nodeToSkip.contains(tagName) ? true : false;
    }

    private static final ArrayList<String> tagNamesToSkip = new ArrayList<String>(Arrays.asList(AKOMANTOSO, BILL, "documentCollection", "doc", "attachments",BOLD,ITALICS,UNDERLINE,SUB,SUP));

    public static boolean skipNodeOnly(String tagName) {
        return tagNamesToSkip.contains(tagName) ? true : false;
    }

    private static final ArrayList<String> parentEditableNodes = new ArrayList<String>(Arrays.asList(ARTICLE, RECITALS, CITATIONS, BLOCKCONTAINER));

    public static boolean isParentEditableNode(String tagName) {
        return parentEditableNodes.contains(tagName) ? true : false;
    }
    public static final ArrayList<String> orientableNodes = new ArrayList<String>(Arrays.asList(ARTICLE, LEVEL, BLOCKCONTAINER));

    public static boolean isOrientableNode(String tagName) {
        return orientableNodes.contains(tagName);
    }
    private static final ArrayList<String> exclusionList = new ArrayList<String>(Arrays.asList(AUTHORIAL_NOTE, NUM, CLAUSE));

    public static boolean isExcludedNode(String tagName) {
        return exclusionList.contains(tagName) ? true : false;
    }

    public static EditableAttributeValue getEditableAttribute(String tagName, String attrVal) {
        if (isExcludedNode(tagName)) {
            return EditableAttributeValue.FALSE; // editable = false;
        } else if (attrVal != null) {
            return attrVal.equalsIgnoreCase("true") ? EditableAttributeValue.TRUE : EditableAttributeValue.FALSE;
        } else if (isParentEditableNode(tagName)) {
            return EditableAttributeValue.FALSE; // editable = false;
        } else {
            return EditableAttributeValue.UNDEFINED; // editable not present;
        }
    }

    public static String getDateAsXml() {
        return getDateAsXml(new GregorianCalendar());
    }

    public static String getDateAsXml(GregorianCalendar calendar) {
        try {
            return DatatypeFactory.newInstance().newXMLGregorianCalendar(calendar).toXMLFormat();
        } catch (DatatypeConfigurationException e) {
            throw new IllegalStateException("Cannot instantiate new XMLGregorianCalendar");
        }
    }

    public static String getTrimmedXmlId(String content) {
        //TODO: Make it generic to trim extra spaces for all the attributes inside a tag
        //look for extra spaces after the xml:id attributes (<authorialnote xml:id="authNote_1"  marker="1"><p xml:id="authNote_1_p" >Footnote</p></authorialnote>)
        Pattern patternXmlIds = Pattern.compile("xml:id=\"([^\"]*)\"\\s(\\s|>)");
        Matcher matcherXmlIds = patternXmlIds.matcher(content);
        while (matcherXmlIds.find()) {
            String[] result = content.split(matcherXmlIds.group());
            result[0] += matcherXmlIds.group().replaceFirst("\\s", "");
            content = String.join("", result);
        }
        return content;
    }

    public static byte[] updateSoftTransFromAttribute(byte[] tag, String newValue) {
        StringBuilder tagStr = new StringBuilder(new String(tag, UTF_8));
        insertOrUpdateAttributeValue(tagStr, LEOS_SOFT_TRANS_FROM, newValue);
        return tagStr.toString().getBytes(UTF_8);
    }

    public static String insertAttribute(String attrTag, Object attrVal) {
        return attrVal != null ? (" ").concat(attrTag).concat("=\"").concat(attrVal.toString()).concat("\"") : EMPTY_STRING;
    }

    public static StringBuilder insertOrUpdateAttributeValue(StringBuilder tagStr, String attrName, Object attrValue) {
        if (tagStr != null && attrName != null) {
            int attributePosition = tagStr.substring(0, tagStr.indexOf(">") + 1).indexOf(attrName);
            if (attributePosition != -1) {
                int attrValStartPos = tagStr.indexOf("=", attributePosition) + 2;
                int attrValEndPos = tagStr.indexOf("\"", attrValStartPos);
                if (attrName.equalsIgnoreCase(CLASS_ATTR)) {
                    if (tagStr.indexOf((String) attrValue, attrValStartPos) == -1) {
                        tagStr.insert(attrValEndPos, " ".concat((String) attrValue), 0, ((String) attrValue).length() + 1);
                    }
                } else {
                    tagStr = attrValue != null ? tagStr.replace(attrValStartPos, attrValEndPos, attrValue.toString()) :
                            tagStr.replace(attributePosition, attrValEndPos + 1, EMPTY_STRING);
                }
            } else {
                int position = tagStr.indexOf(">");
                if (position >= 0) {
                    tagStr.insert(position, insertAttribute(attrName, attrValue));
                }
            }
        }
        return tagStr;
    }

    public static StringBuilder removeAttribute(StringBuilder tagStr, String leosAttr) {
        if (tagStr != null && leosAttr != null) {
            int editableAttrPos = tagStr.indexOf(leosAttr);
            if (editableAttrPos != -1) {
                int editableAttrValStartPos = tagStr.indexOf("=", editableAttrPos) + 2;
                int editableAttrValEndPos = tagStr.indexOf("\"", editableAttrValStartPos) + 1;
                tagStr.delete(editableAttrPos - 1, editableAttrValEndPos);
            }
        }
        return tagStr;
    }

    public static String removeTag(String itemContent) {
        for (String element : ELEMENTS_TO_REMOVE_FROM_CONTENT) {
            itemContent = itemContent.replaceAll("<" + element + ".*?</" + element + ">", "");
        }
        itemContent = itemContent.replaceAll("<[^>]+>", "");
        return itemContent.replaceAll("\\s+", " ").trim();
    }

    public static String removeEnclosingTags(String nodeAsStr) {
        Pattern p = Pattern.compile("^<[^>]+>(.*)</[^ ]+>$", Pattern.MULTILINE | Pattern.DOTALL);
        Matcher m = p.matcher(nodeAsStr);
        while (m.find()) {
            nodeAsStr = m.group(1);
        }
        return nodeAsStr;
    }

    public static String trimmedXml(String str) {
//        final String WHITESPACE_REGEX = "(^( )*|( )*$)";
        return str != null ? str.replaceAll("\\s+", " ").trim() : "";
    }

    public static String addLeosNamespace(String str) {
        String namespace = "xmlns:leos=\"urn:eu:europa:ec:leos\"";

        // Find the first element start tag
        int firstTagEnd = str.indexOf(">");
        if (firstTagEnd == -1) {
            return str; // malformed, nothing to do
        }

        String openingTag = str.substring(0, firstTagEnd);

        // Only add if the namespace is NOT in the opening tag
        if (openingTag.contains(namespace)) {
            return str; // already present on root element
        }

        return openingTag + " " + namespace + str.substring(firstTagEnd);
    }

    public static String addDummyNamespace(String str) {
        return str.replaceFirst(">", " xmlns=\"dummyURL\">");

    }

    public static String removeAllNameSpaces(String str) {
        return str.replaceAll(" xmlns=\"http://docs\\.oasis-open\\.org/legaldocml/ns/akn/3\\.0\"", "")
                .replaceAll(" xmlns:leos=\"urn:eu:europa:ec:leos\"", "")
                .replaceAll(" xmlns:fmx=\"http://formex.*?xd\"", "")
                .replaceAll(" xmlns:xml=\"http://www.w3.org/XML/1998/namespace\"", "")
                .replaceAll(" xmlns:xs=\"http://www.w3.org/2001/XMLSchema\"", "")
                .replaceAll("<\\?xml *version=\"1\\.0\" *encoding=\"UTF-8\" *\\?>", "")
                .replaceAll("<\\?xml *version=\"1\\.0\" *encoding=\"UTF-8\" *standalone=\"no\" *\\?>", "");
    }

    public static String parseXml(String str) {
        str = str == null ? "" : str;
        return Jsoup.parse(str, EMPTY_STRING, Parser.xmlParser()).toString();
    }
    
    public static String replaceNonBreakingSpace(String str) {
    	return str == null ? str : str.replaceAll("&nbsp;", " ").replaceAll("\u00a0", " ");
    }

    /**
     * Escape the string from only characters interfering with Xerces parsing: "<", ">" and "&". The rest of special characters
     * are left in their UTF representation.
     * In case a full escaping is needed use StringEscapeUtils.escapeHtml()
     */
    public static String escapeXml(String str) {
        return str.replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll("&", "&amp;")
//                .replaceAll("'", "&apos;")
//                .replaceAll("\"", "&quot;")
                ;
    }

    public static String getOpeningTag(String attrName, String attrValue) {
        return "<span " + attrName + "=\"" + attrValue + "\">";
    }

    public static String getClosingTag() {
        return "</span>";
    }

    public static GregorianCalendar convertStringDateToCalendar(String strDate) {
        try {
            GregorianCalendar gregorianCalendar = (GregorianCalendar) GregorianCalendar.getInstance();
            gregorianCalendar.setTime(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse(strDate));
            return gregorianCalendar;
        } catch (Exception ex) {
            return null;
        }
    }

    public static String findString(String nodeAsString, String regex) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(nodeAsString);
        String foundString = null;
        if (matcher.find()) {
            foundString = matcher.group(0);
        }
        return foundString;
    }

    // LEOS-2639: replace XML self-closing tags not supported in HTML
    public static String removeSelfClosingElements(String fragment) {
        String removeSelfClosingRegex = "<([^>^\\s]+)([^>]*)/>";
        String insOrDelSelfClosingRegex = "<([ins|del][^>^\\s]+)([^>]*)/>";

        // add space to self closing <ins or <del element
        String result = fragment.replaceAll(insOrDelSelfClosingRegex, "<$1$2> </$1>");
        result =  result.replaceAll(removeSelfClosingRegex, "<$1$2></$1>");
        // add space to empty <ins or <del element
        result =  result.replace("></ins>", "> </ins>");
        result =  result.replace("></del>", "> </del>");
        return result;
    }

    public static String extractNumber(String numberStr, boolean isNumWithType) {
        if (numberStr != null) {
            if (isNumWithType) {
                return (numberStr.contains(WHITESPACE)) ?
                        numberStr.substring(numberStr.lastIndexOf(WHITESPACE) + 1) : numberStr;
            } else {
                return numberStr;
            }
        }
        return null;
    }

    public static String wrapXPathWithQuotes(String value) {
        String wrappedValue = value;
        String apostrophe = "'";
        String quote = "\"";

        if (value.contains(quote)) {
            wrappedValue = apostrophe + value + apostrophe;
        } else {
            wrappedValue = quote + value + quote;
        }
        return wrappedValue;
    }

    public static ImmutableTriple<String, Integer, Integer> getSubstringAvoidingTags(String text, int txtStartOffset, int txtEndOffset) {
        int xmlStartIndex = -1;
        int textCounter = -1;
        boolean stopCounting = false;
        boolean stopCountingAfterLineBreak = false;
        for (char c : text.toCharArray()) {
            if (textCounter == txtStartOffset) {
                break;
            }
            if (c == '\n' && !stopCounting) {
                stopCountingAfterLineBreak = true;
            } else if (c != ' ' && stopCountingAfterLineBreak) {
                stopCountingAfterLineBreak = false;
                // Keep one space
                xmlStartIndex--;
            }
            if (c == '<') {
                stopCounting = true;
            } else if (c == '>') {
                stopCounting = false;
            } else if (!stopCounting && !stopCountingAfterLineBreak) {
                textCounter++;
            }
            xmlStartIndex++;
        }
        text = text.substring(xmlStartIndex);

        int xmlEndIndex = xmlStartIndex;
        int textCounterI = txtStartOffset;
        stopCounting = false;
        stopCountingAfterLineBreak = false;
        for (char c : text.toCharArray()) {
            if (textCounterI == txtEndOffset) {
                break;
            }
            if (c == '\n' && !stopCounting) {
                stopCountingAfterLineBreak = true;
            } else if (c != ' ' && stopCountingAfterLineBreak) {
                stopCountingAfterLineBreak = false;
                // Keep one space
                xmlEndIndex--;
            }
            if (c == '<') {
                stopCounting = true;
            } else if (c == '>') {
                stopCounting = false;
            } else if (!stopCounting && !stopCountingAfterLineBreak) {
                textCounterI++;
            }
            xmlEndIndex++;
        }
        String matchingText = text.substring(0, xmlEndIndex - xmlStartIndex);
        return new ImmutableTriple<>(matchingText, xmlStartIndex, xmlEndIndex);
    }

    public static String normalizeNewText(String origText, String newText) {
        return new StringBuilder(origText.startsWith(WHITESPACE) ? WHITESPACE : EMPTY_STRING)
                .append(org.apache.commons.lang3.StringUtils.normalizeSpace(newText))
                .append(origText.endsWith(WHITESPACE) ? WHITESPACE : EMPTY_STRING).toString();
    }

    public static Integer getAttributeValueAsInteger(String content, String attrName) {
        String attrVal = getAttributeValue(content, attrName);
        return attrVal != null ? Integer.valueOf(attrVal) : null;
    }

    public static Boolean getAttributeValueAsBoolean(String content, String attrName) {
        String attrVal = getAttributeValue(content, attrName);
        return attrVal != null ? Boolean.valueOf(attrVal) : null;
    }

    public static String getAttributeValue(String content, String attrName) {
        String attr = null;
        String search = " " + attrName + "=\"";
        int startIndex = content.indexOf(search);
        if (startIndex != -1) {
            startIndex += search.length();
            int endIndex = content.indexOf("\"", startIndex + 1);
            if (endIndex != -1) {
                attr = content.substring(startIndex, endIndex);
            }
        }
        return attr;
    }

    public static String getSoftUserAttribute(User user) {
        return user.getName().concat("(").
                concat(user.getDefaultEntity().getOrganizationName()).concat(")");
    }

    public static byte[] cleanDiffingClassesForTag(byte[] xmlContent, String tagName, List<String> classValues) {
        String content = new String(xmlContent, StandardCharsets.UTF_8);
        Pattern p = Pattern.compile("(<" + tagName + "[^>]*>.*<\\/" + tagName + ">)",Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher m = p.matcher(content);
        while (m.find()) {
            String tagAndContent = m.group(1);
            String cleanTagAndContent = tagAndContent;
            for (String classValue : classValues) {
                cleanTagAndContent = cleanTagAndContent.replaceAll("\\s" + CLASS_ATTR + "=\"" + classValue + "\"", "");
            }
            content = content.replace(tagAndContent, cleanTagAndContent);
        }
        return content.getBytes(StandardCharsets.UTF_8);
    }

    public static String encodeParam(String value) {
        return UriUtils.encodePath(value, StandardCharsets.UTF_8);
    }

    public static void validatePath(String path) {
        if (path != null && path.contains("../")) {
            path = encodeParam(path);
            throw new SecurityException("you are not allowed to write in the path:" + path);
        }
    }

    public static Path validateBasePath(Path path, String baseDir) {
        if (path == null || baseDir == null) {
            throw new SecurityException("Invalid path");
        }
        try {
            Path basePath = Paths.get(baseDir).toRealPath();
            Path resolved = basePath.resolve(path).toRealPath();
            if (!resolved.startsWith(basePath)) {
                throw new SecurityException("Access outside allowed directory");
            }
            return resolved;
        } catch (IOException e) {
            throw new SecurityException("Invalid path", e);
        }
    }

    public static String sanitizeFilename(String filename) {
        if (filename == null || filename.isEmpty()) {
            throw new SecurityException("Invalid filename: " + filename);
        }
        String normalized = FilenameUtils.normalize(filename);
        if (normalized == null || normalized.isEmpty()) {
            throw new SecurityException("Invalid filename: " + filename);
        }
        if (normalized.contains("..") || !normalized.matches("^[A-Za-z0-9._-]+$")) {
            throw new SecurityException("Filename contains invalid characters: " + filename);
        }
        return normalized;
    }

    public static boolean isValidFileName(String fileName) {
        Pattern pattern = Pattern.compile("^[A-Za-z0-9\\.\\-_]+\\.leg$");
        if (fileName.length() > 400) {
            return false;
        }
        return pattern.matcher(fileName).matches();
    }

    public static boolean isValidFileNameForBinaryFile(String fileName) {
        Pattern pattern = Pattern.compile("^[A-Za-z0-9\\.\\-_ ()]+\\.(pdf|docx|xlsx|PDF|DOCX|XLSX)$");
        if (fileName.length() > 400) {
            return false;
        }
        return pattern.matcher(fileName).matches();
    }

    public static boolean isValidMimeTypeForBinaryFile(byte[] binaryContent, String fileName) throws IOException {
        Tika tika = new Tika();
        String mimeType = tika.detect(TikaInputStream.get(binaryContent), fileName);
        List<String> allowedTypes = Arrays.asList(
                "application/pdf",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        return allowedTypes.contains(mimeType);
    }

    static {
        VeraGreenfieldFoundryProvider.initialise();
    }

    public static boolean isPdfA(byte[] binaryContent) throws Exception {
        try (InputStream is = new ByteArrayInputStream(binaryContent);
                PDFAParser parser = Foundries.defaultInstance().createParser(is);
                PDFAValidator validator = Foundries.defaultInstance().createValidator(parser.getFlavour(), false)) {
            ValidationResult result = validator.validate(parser);
            return result.isCompliant();
        }
    }

    public static String getMimeType(String extension) {
        String mimeType = "";
        switch (extension) {
            case "DOCX":
                mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                break;
            case "XLSX":
                mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
                break;
            case "PDF":
                mimeType = "application/pdf";
                break;
        }
        return mimeType;
    }

    public static boolean isValidSizeFileForBinaryFile(long sizeofBinaryFile) {
        // Max 50 MB
        if (sizeofBinaryFile > (50 * 1024 * 1024)) {
            return false;
        }
        return true;
    }

    public static boolean isValidFileNameForZipFile(String fileName) {
        Pattern pattern = Pattern.compile("^[A-Za-z0-9\\.\\-_]+\\.zip$");
        if (fileName.length() > 400) {
            return false;
        }
        return pattern.matcher(fileName).matches();
    }

    public static boolean isValidMimeTypeForLegFile(byte[] binaryContent) throws IOException {
        Tika tika = new Tika();
        String mimeType = tika.detect(TikaInputStream.get(binaryContent));
        List<String> allowedTypes = Arrays.asList(
                "application/zip");
        return allowedTypes.contains(mimeType);
    }

    public static boolean isValidDocumentRef(String documentRef) {
        Pattern pattern = Pattern.compile("^[A-Za-z0-9\\-]+$");
        if (documentRef.length() > 400) {
            return false;
        }
        return pattern.matcher(documentRef).matches();
    }

    public static boolean hasIDAPrefix(String id) {
        return id.startsWith(SOFT_MOVE_PLACEHOLDER_ID_PREFIX)
                || id.startsWith(SOFT_DELETE_PLACEHOLDER_ID_PREFIX)
                || id.startsWith(SOFT_SPLITTED_PLACEHOLDER_ID_PREFIX)
                || id.startsWith(SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX);
    }

    public static String removeIDPrefix(String id) {
        return id.replaceFirst(SOFT_MOVE_PLACEHOLDER_ID_PREFIX, "")
                .replaceFirst(SOFT_DELETE_PLACEHOLDER_ID_PREFIX, "")
                .replaceFirst(SOFT_SPLITTED_PLACEHOLDER_ID_PREFIX, "")
                .replaceFirst(SOFT_TRANSFORM_PLACEHOLDER_ID_PREFIX, "");
    }

    public static <T> T loadFromFile(byte[] fileBytes, Class<T> clazz, Class objectFactory, String schemaType) {
        try {
            // Convert DOM to XMLStreamReader
            XMLInputFactory xif = XMLInputFactory.newInstance();
            xif.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
            xif.setProperty(XMLInputFactory.SUPPORT_DTD, false);
            XMLStreamReader xsr = xif.createXMLStreamReader(new ByteArrayInputStream(fileBytes));

            // Set up JAXB context and unmarshaller
            JAXBContext jaxbContext = JAXBContext.newInstance(objectFactory);
            Unmarshaller jaxbUnmarshaller = jaxbContext.createUnmarshaller();

            // Load schema
            SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = sf.newSchema(new StreamSource(loadSchema(schemaType)));
            jaxbUnmarshaller.setSchema(schema);

            // Unmarshal and return the result
            return clazz.cast(jaxbUnmarshaller.unmarshal(xsr));
        } catch (Exception e) {
            LOG.debug("Error in loadFromFile", e);
            throw new IllegalStateException("Error loading configurations", e);
        }
    }

    private static InputStream loadSchema(String schemaPath) {
        return XmlHelper.class.getClassLoader().getResourceAsStream(schemaPath);
    }

    public static String getShowAsForForeignAnnex(String extension) {
        String showAs = "";
        switch (extension) {
            case "DOCX":
                showAs = "Word DOCX";
                break;
            case "XLSX":
                showAs = "Excel XLSX";
                break;
            case "PDF":
                showAs = "Adobe PDF";
                break;
        }
        return showAs;
    }

}
