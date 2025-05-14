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
define(function aknPreventBKSPElementDeletionPluginModule(require) {
    "use strict";

    // load module dependencies
    var pluginTools = require("plugins/pluginTools");
    var leosKeyHandler = require("plugins/leosKeyHandler/leosKeyHandler");
    var pluginUtils = require("plugins/leosPluginUtils");

    var pluginName = "aknPreventBKSPElementDeletion";
    var BACKSPACE = 8;

    var pluginDefinition = {
        init: function init(editor) {

            leosKeyHandler.on({
                editor : editor,
                eventType : 'key',
                key : BACKSPACE,
                action : _onBKSPKey
            });

        }
    };

    function _onBKSPKey(context) {
        var selection = context.event.editor.getSelection();
        var range = selection && selection.getRanges()[0];
        const startContainer = range.startContainer.$;
        const endContainer = range.endContainer.$;
    }


    pluginTools.addPlugin(pluginName, pluginDefinition);

    // return plugin module
    var pluginModule = {
        name: pluginName,
    };

    return pluginModule;
});