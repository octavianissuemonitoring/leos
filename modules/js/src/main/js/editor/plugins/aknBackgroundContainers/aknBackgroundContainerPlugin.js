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
; // jshint ignore:line
define(function aknBackgroundContainerPluginModule(require) {
    "use strict";

    // load module dependencies
    var pluginTools = require("plugins/pluginTools");
    var leosHierarchicalElementTransformerStamp = require("plugins/leosHierarchicalElementTransformer/hierarchicalElementTransformer");
    var leosKeyHandler = require("plugins/leosKeyHandler/leosKeyHandler");
    var pluginName = "aknBackgroundContainer";
    var UTILS = require("core/leosUtils");
    var leosPluginUtils = require("plugins/leosPluginUtils");

    var ENTER_KEY = 13;
    var SHIFT_ENTER = CKEDITOR.SHIFT + ENTER_KEY;
    var UNDERLINE = CKEDITOR.CTRL + 85;
    var BOLD = CKEDITOR.CTRL + 66;
    var ITALIC = CKEDITOR.CTRL + 73;

    var pluginDefinition = {
        requires : "widget,leosWidget",
        init : function init(editor) {
            editor.on("toDataFormat", _transformParagraph, null, null, 15);
            $(editor.element.$).on("keyup mouseup", null, [editor], _handleClickEvent);

            editor.on('toHtml', function(evt) {
                var fragment = evt.data.dataValue;
                return _removeEmptyElements(fragment);
            }, null, null, 6);

            leosKeyHandler.on({
                editor : editor,
                eventType : 'key',
                key : ENTER_KEY,
                action : _onEnterKey
            });

            leosKeyHandler.on({
                editor : editor,
                eventType : 'key',
                key : SHIFT_ENTER,
                action : _onShiftEnterKey
            });
            
            leosKeyHandler.on({
                editor : editor,
                eventType : 'key',
                key : UNDERLINE,
                action : _onCtrlUKey
            });

            leosKeyHandler.on({
                editor : editor,
                eventType : 'key',
                key : BOLD,
                action : _onCtrlBKey
            });

            leosKeyHandler.on({
                editor : editor,
                eventType : 'key',
                key : ITALIC,
                action : _onCtrlIKey
            });

            editor.on('selectionChange', function(event) {
                var tableCommand = event.editor.getCommand('table');
                if (tableCommand) {
                    let selection = event.editor.getSelection();
                    let element = leosKeyHandler.getSelectedElement(selection);
                    tableCommand.setState(_isSubparagraphElement(element) || leosPluginUtils.isInsideTable(element) ? TRISTATE_DISABLED : TRISTATE_OFF);
                }
            }, null, null, 100);
        }
    };

    function _removeEmptyElements(fragment){
        var htmlElement = fragment.getOuterHtml();
        var eventDataAsObject = $(htmlElement);
        var elementsToRemove = eventDataAsObject
            .find("p").addBack().filter(function () {
                return UTILS.isEmptyElement(this);
            });
        elementsToRemove.each(_removeElements);
        var toHtml = eventDataAsObject.html();
        fragment.setHtml(toHtml);
    }

    function _removeElements(index, elem){
        $(elem).remove();
    }

    function _onCtrlUKey(context) {
        context.event.cancel();
    }

    function _onCtrlBKey(context) {
        context.event.cancel();
    }

    function _onCtrlIKey(context) {
        context.event.cancel();
    }

    var _handleClickEvent = function _handleClickEvent(event) {
        if(event.data[0].getSelection()) {
            var range = event.data[0].getSelection().getRanges()[0];
            if(range.collapsed) {
                range.checkEndOfBlock(true);
            }
        }
    }

    function _onEnterKey(context) {
        let selection = context.event.editor.getSelection();
        let element = leosKeyHandler.getSelectedElement(selection);
        if ((UTILS.getElementOrigin(element) === ORIGIN_EC && !context.event.editor.LEOS.isClonedProposal)
          || leosPluginUtils.isAnnexSubparagraphElement(element)
          || leosKeyHandler.isContentEmptyTextNode(element)) {
            context.event.cancel();
        }
    }

    function _isSubparagraphElement(element) {
        var elementName = element.getName && element.getName();
        if (elementName === 'p') {
            var parentElement = element.getAscendant('ol');
            if (parentElement && 'aknAnnexList' === parentElement.getAttribute('data-akn-name')
              && 'paragraph' === parentElement.getAttribute('data-akn-element')) {
                return true;
            }
        }
        return false;
    }

    function _onShiftEnterKey(context) {
        var shiftEnterCmd = context.editor.getCommand("leosHierarchicalElementShiftEnterHandler");
        if (!shiftEnterCmd || shiftEnterCmd.state == CKEDITOR.TRISTATE_DISABLED) {
            context.event.cancel();
        }
    }

    function _transformParagraph(event) {
        if (!event.data.dataValue.includes("</list>") && event.data.dataValue.includes("</subparagraph>")) {
            event.data.dataValue = event.data.dataValue.replace(/<subparagraph[^>]*(?:>)/, "").replace("</paragraph>", "").replace(/subparagraph>/g, "paragraph>").replace(/<subparagraph /g, "<paragraph ");
        }
    }

    pluginTools.addPlugin(pluginName, pluginDefinition);

    var CONTAINER = "container";

    var leosHierarchicalElementTransformer = leosHierarchicalElementTransformerStamp({
        firstLevelConfig: {
            akn: CONTAINER,
            html: 'ol[data-akn-name=backgroundInfo]',
            attr: [{
                html: "data-akn-element=container"
            }, {
                akn: "xml:id",
                html: "id"
            }, {
                akn: "name",
                html: "data-akn-name"
            },]
        },
        rootElementsForFrom: [CONTAINER],
        contentWrapperForFrom: "subparagraph",
        rootElementsForTo: ["ol","li"]
    });

    var transformationConfig = leosHierarchicalElementTransformer.getTransformationConfig();

    // return plugin module
    var pluginModule = {
        name: pluginName,
        transformationConfig: transformationConfig
    };

    return pluginModule;
});