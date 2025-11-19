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
define(function aknParagraphPluginModule(require) {
    "use strict";

    // load module dependencies
    var pluginTools = require("plugins/pluginTools");
    var identityHandler = require("plugins/leosAttrHandler/leosIdentityHandlerModule");
    
    var pluginName = "aknParagraph";

    var pluginDefinition = {
       init: function init(editor) {
           //Go through p elements to set "data-akn-name" attribute.
           editor.on("change", function(event) {
               if (event.editor.checkDirty()) {
                   event.editor.fire( 'lockSnapshot' );
                   var jqEditor = $(event.editor.editable().$);
    
                   var ps = jqEditor.find("div[data-akn-name] > p:not([data-akn-name])");
                   for (var i=0; i<ps.length; i++) {
                       ps[i].setAttribute("data-akn-name","aknParagraph");
                   }
                   event.editor.fire( 'unlockSnapshot' );
               }
           });
           editor.on("change", _checkDuplicateIds, null, null, 110);
       }
    };

    function _checkDuplicateIds(event) {
        if (event.editor.checkDirty()) {
            event.editor.fire('lockSnapshot');
            var jqEditor = $(event.editor.editable().$);

            var ols = jqEditor.find("ol");
            for (var i = ols.length - 1; i >= 0; i--) {
                var idAttrValue = ols[i].getAttribute("id");
                var isAlternativeArticle = hasSameIdAsParentAlternativeArticle(ols[i]);
                if (idAttrValue && !isAlternativeArticle && $('[id="' + idAttrValue + '"]').length > 1) {
                    idAttrValue = identityHandler.generateId();
                    ols[i].setAttribute("id", idAttrValue);
                }
                var listItems = ols[i].children;
                for (var jj = listItems.length - 1; jj >= 0; jj--) {
                    idAttrValue = listItems[jj].getAttribute("id");
                    if (idAttrValue && $('[id="' + idAttrValue + '"]').length > 1) {
                        idAttrValue = identityHandler.generateId();
                        listItems[jj].setAttribute("id", idAttrValue);
                    }
                    idAttrValue = listItems[jj].getAttribute("data-akn-num-id");
                    if (idAttrValue && $('[data-akn-num-id="' + idAttrValue + '"]').length > 1) {
                        idAttrValue = identityHandler.generateId();
                        listItems[jj].setAttribute("data-akn-num-id", idAttrValue);
                    }
                }
            }
            event.editor.fire( 'unlockSnapshot' );
        }
    }

    function hasSameIdAsParentAlternativeArticle($ol) {
        // Ensure we have a jQuery object
        if (!($ol instanceof jQuery)) {
            $ol = $($ol);
        }
        const $parent = $ol.parent('article');
        // Check: parent exists, has leos:alternative="true", and same id
        return (
            $parent.length &&
            $parent.attr('leos:alternative') === 'true' &&
            $ol.attr('id') === $parent.attr('id')
        );
    }

    pluginTools.addPlugin(pluginName, pluginDefinition);

    var transformationConfig = {
            akn: 'mp',
            html: 'p[data-akn-name=aknParagraph]',
            attr: [{
                akn: "xml:id",
                html: "id"
            }, {
                akn : "leos:origin",
                html : "data-origin"
            }, {
                html: "data-akn-name=aknParagraph"
            }, {
                akn : "leos:softuser",
                html : "data-akn-attr-softuser"
            }, {
                akn : "leos:softdate",
                html : "data-akn-attr-softdate"
            }, {
                akn: "leos:id-to-be-restored",
                html: "data-akn-id-to-be-restored"
            }, {
                akn: "leos:renumber-origin",
                html: "data-akn-renumber-origin"
            }, {
                akn: "leos:id-to-be-removed",
                html: "data-akn-id-to-be-removed"
            }, {
                akn: "style",
                html: "style"
            }, {
                akn: "leos:action-number",
                html: "data-akn-action-number"
            }, {
                akn: "leos:uid-number",
                html: "data-akn-uid-number"
            }, {
                akn: "leos:title-number",
                html: "title-number"
            }, {
                akn: "leos:tc-original-number",
                html: "data-akn-tc-original-number"
            }, {
                akn: "leos:tc-original-indent-action",
                html: "data-akn-tc-original-indent-action"
            }, {
                akn : "leos:action",
                html : "data-akn-action"
            }, {
                akn : "leos:uid",
                html : "data-akn-uid"
            }, {
                akn: "leos:action-enter",
                html: "data-akn-action-enter"
            }, {
                akn: "leos:uid-enter",
                html: "data-akn-uid-enter"
            }, {
                akn: "leos:title-enter",
                html: "title-enter"
            },
            {
                akn: "leos:split-content",
                html: "data-akn-split-content"
            }],
            sub: {
                akn: "text",
                html: "p/text"
            }
    };

    pluginTools.addTransformationConfigForPlugin(transformationConfig, pluginName);

    // return plugin module
    var pluginModule = {
        name: pluginName,
        transformationConfig: transformationConfig,
    };

    return pluginModule;
});