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
define(function aknCoRCoverpageDocIntroducerPluginModule(require) {
    "use strict";

    // load module dependencies
    var pluginTools = require("plugins/pluginTools");
    var leosKeyHandler = require("plugins/leosKeyHandler/leosKeyHandler");
    var pluginName = "aknCoRCoverpageDocIntroducer";

    var ENTER_KEY = 13;
    var SHIFT_ENTER = CKEDITOR.SHIFT + ENTER_KEY;
    var UNDERLINE = CKEDITOR.CTRL + 85;
    var BOLD = CKEDITOR.CTRL + 66;
    var ITALIC = CKEDITOR.CTRL + 73;

    var pluginDefinition = {
        requires : "widget,leosWidget",
        init : function init(editor) {
            editor.on("toHtml", removeInitialSnapshot, null, null, 100);
            $(editor.element.$).on("keyup mouseup", null, [editor], _handleClickEvent);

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
        }
    };

    /*
 * Removes the initial snapshot which don't have 'level' as top level element
 */
    function removeInitialSnapshot(event) {
        if (event.editor.undoManager.snapshots.length > 0) {
            if (event.editor.undoManager.snapshots[0].contents.indexOf("level") < 0) {
                event.editor.undoManager.snapshots.shift();
            }
        }
    }

    function _onShiftEnterKey(context) {
        context.event.cancel();
    }

    function _onEnterKey(context) {
        context.event.cancel();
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
    
    pluginTools.addPlugin(pluginName, pluginDefinition);


    var DOC_INTRODUCER = "docintroducer";

    var transformationConfig = {
        akn: DOC_INTRODUCER,
        html: "div[data-element-name=docintroducer]",
        attr: [
            {
                akn: "xml:id",
                html: "id"
            },
            {
                html: ["data-element-name", DOC_INTRODUCER].join("=")
            }
        ],
        sub: [{
                akn: "text",
                html: "div/text"
            }]
    };

    pluginTools.addTransformationConfigForPlugin(transformationConfig, pluginName);

    // return plugin module
    var pluginModule = {
        name: pluginName,
        transformationConfig: transformationConfig
    };

    return pluginModule;
});