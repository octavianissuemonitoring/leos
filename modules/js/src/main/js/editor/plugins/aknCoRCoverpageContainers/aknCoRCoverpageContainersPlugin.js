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
define(function aknCoRCoverpageContainersPluginModule(require) {
    "use strict";

    // load module dependencies
    var pluginTools = require("plugins/pluginTools");
    var leosKeyHandler = require("plugins/leosKeyHandler/leosKeyHandler");
    var pluginName = "aknCoRCoverpageContainers";
    var pluginUtils = require("plugins/leosPluginUtils");
    var UTILS = require("core/leosUtils");

    var ENTER_KEY = 13;
    var SHIFT_ENTER = CKEDITOR.SHIFT + ENTER_KEY;
    var UNDERLINE = CKEDITOR.CTRL + 85;
    var BOLD = CKEDITOR.CTRL + 66;
    var ITALIC = CKEDITOR.CTRL + 73;

    var pluginDefinition = {
        requires : "widget,leosWidget",
        init : function init(editor) {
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


    /*

    <container name="rapporteur" id="ecPUMvtHrRnd0mmkW">
        <aknp id="ecaFMHYG08s6C90Oz">
         <inline name="label" id="ecUoW1vzisqtzvqrp">Rapporteur:</inline>
         <docintroducer id="ecv9NwtooMsHhN8S7">
             <person refersto="" id="ecOjp6qdnan6bQT80">
                <i id="ec6b1cc3ZNMEYYy02">First name Last name</i>
             </person>
             (NL/
             <organization refersto="~COR_GROUP_RENEW" id="ecQo0gIkOp1t7w4Jg">
                Renew
             </organization>
             )...
          </docintroducer>
         </aknp>
     </container>
    */


    var CONTAINER = "container";

    var transformationConfig = {
        akn: CONTAINER,
        html: "div[data-element-name=container]",
        attr: [
            {
                akn: "xml:id",
                html: "id"
            },
            {
                akn: "name",
                html: "data-akn-name"
            },
            {
                html: ["data-element-name", CONTAINER].join("=")
            }
        ],
    };

    pluginTools.addTransformationConfigForPlugin(transformationConfig, pluginName);

    // return plugin module
    var pluginModule = {
        name: pluginName,
        transformationConfig: transformationConfig
    };

    return pluginModule;
});