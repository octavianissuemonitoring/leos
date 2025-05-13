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
define(function aknInlinePluginModule(require) {
    "use strict";

    // load module dependencies
    var pluginTools = require("plugins/pluginTools");
    var leosKeyHandler = require("plugins/leosKeyHandler/leosKeyHandler");
    var pluginName = "aknInline";

    var pluginDefinition = {
        requires : "widget,leosWidget",
        init : function init(editor) {
            $(editor.element.$).on("keyup mouseup", null, [editor], _handleClickEvent);
        }
    };

    var _handleClickEvent = function _handleClickEvent(event) {
        if(event.data[0].getSelection()) {
            var range = event.data[0].getSelection().getRanges()[0];
            if(range.collapsed) {
                range.checkEndOfBlock(true);
            }
        }
    }
    
    pluginTools.addPlugin(pluginName, pluginDefinition);

    var transformationConfig = {
        akn: "inline",
        html: "p",
        attr: [
            {
                akn: "xml:id",
                html: "id"
            },
            {
                akn: "name",
                html: "data-akn-name"
            }
        ],
        sub: [
            {
                akn: "text",
                html: "p/text"
            }
        ]
    }

    pluginTools.addTransformationConfigForPlugin(transformationConfig, pluginName);

    // return plugin module
    var pluginModule = {
        name: pluginName,
        transformationConfig: transformationConfig
    };

    return pluginModule;
});