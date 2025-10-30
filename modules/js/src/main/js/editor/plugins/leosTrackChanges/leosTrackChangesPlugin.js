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
define(function leosTrackChangesPluginModule(require) {
    "use strict";

    // load module dependencies
    var log = require("logger");
    var pluginTools = require("plugins/pluginTools");
    var leosPluginUtils = require("plugins/leosPluginUtils");
    var trackChanges = require("./leosTrackChanges"), trackChangesStyle = require("./leosTrackChangesStyle"),
        trackChangesTable = require("./leosTrackChangesTable");
    var UTILS = require("core/leosUtils");
    var numberModule = require("plugins/leosNumber/listItemNumberModule");
    var unumberModule = require("plugins/leosUnumber/listUnumberModule");
    var dialogDefinition = require("./leosTrackChangesWarningDialog");
    var pluginName = "leosTrackChanges";

    var pluginDefinition = {
        requires: 'richcombo',
        init: function init(editor) {
            // Plugin not allowed COUNCIL
            if (editor.LEOS.instanceType === "COUNCIL") {
                return;
            }
            numberModule.init(editor);
            var core = trackChanges.core, actions = trackChanges.actions, style = trackChangesStyle.style, table = trackChangesTable.table;
            var isTrackChangesShowed = editor.LEOS.isTrackChangesShowed, isTrackChangesEnabled = editor.LEOS.isTrackChangesEnabled;
            var canUserAcceptChanges = core.canUserAcceptChanges(editor), canUserRejectChanges = core.canUserRejectChanges(editor);
            var deleteTcStyle = new CKEDITOR.style({ element: core.TRACKCHANGES_ELEMENT, attributes: core.getTrackChangeAttributes(editor, core.DELETE_ACTION) });
            var originalSelectedElement, selectedElement, handleMutations = false;
            var handleMutationsDoneBySpellChecker = false, spellCheckerOriginalText, spellCheckerReplacementText;

            // adds dialog
            pluginTools.addDialog(dialogDefinition.dialogName, dialogDefinition.initializeDialog);
            //creates dialog command
            var dialogCommand = editor.addCommand(dialogDefinition.dialogName, new CKEDITOR.dialogCommand(dialogDefinition.dialogName));

            // Add toggle display
            editor.ui.addButton("toggleDisplay", {
                label: "Toggle track changes display",
                icon: this.path + "icons/display.png",
                command: "toggleDisplayCommand",
                toolbar: "trackChanges",
                isToggle: isTrackChangesShowed
            });
            editor.addCommand("toggleDisplayCommand", {
                canUndo: false,
                exec: function(editor) {
                    isTrackChangesShowed = !isTrackChangesShowed;
                    this.setState(isTrackChangesShowed ? CKEDITOR.TRISTATE_ON : CKEDITOR.TRISTATE_OFF);
                    core.updateTrackChangesStyles(core.getUserId(editor), editor.LEOS.proposalRef, isTrackChangesShowed);
                }
            });

            // Add dropdown with Accept All & Reject All buttons
            if(!editor.config.isAlternative && !editor.config.isClause) {
                editor.ui.addRichCombo('trackChangeActions', {
                    label: 'TC',
                    title: $(editor.getData()).attr('leos\:action') === 'insert' ? 'Element needs to be accepted first' : 'Accept/reject all changes',
                    toolbar: 'trackChanges',
                    className: 'cke_format',
                    multiSelect: false,
                    panel: {
                        css: [editor.config.contentsCss, CKEDITOR.skin.getPath('editor')],
                        multiSelect: false
                    },

                    init: function () {
                        if (canUserAcceptChanges) {
                            this.add('acceptAll', 'Accept All', 'Accept All');
                        }
                        this.add('rejectAll', 'Reject All', 'Reject All');
                        if($(editor.getData()).attr('leos\:action') === 'insert'){
                            this.disable();
                        }
                    },

                    onClick: function (value) {
                        if(value === 'acceptAll') {
                            actions.acceptAllChanges(editor);
                        } else {
                            actions.rejectAllChanges(editor);
                        }
                    },

                    refresh: function() {
                        if($(editor.getData()).attr('leos\:action') === 'insert'){
                            this.disable();
                        }
                    },
                });
                editor.addCommand("acceptElement", {
                    canUndo: true,
                    editorFocus: false,
                    exec: function(editor, element) {
                        if(element.getName() === 'tr') {
                            actions.acceptRowChange(editor, element);
                        } else {
                            actions.acceptChange(editor, element, numberModule);
                        }
                    }
                });
                editor.addCommand("rejectElement", {
                    canUndo: true,
                    editorFocus: false,
                    exec: function(editor, element) {
                        if(element.getName() === 'tr') {
                            actions.rejectRowChange(editor, element, numberModule);
                        } else {
                            actions.rejectChange(editor, element, numberModule);
                        }
                    }
                });
            }

            // Add context menu accept and reject options
            if (editor.contextMenu) {
                editor.addMenuGroup("trackChangesGroup");
                editor.addMenuItem("acceptOneChangeItem", {
                    label: "Accept this change",
                    icon: this.path + "icons/ok.png",
                    command: "acceptOneChange",
                    group: "trackChangesGroup"
                });
                editor.addMenuItem("rejectOneChangeItem", {
                    label: "Reject this change",
                    icon: this.path + "icons/remove.png",
                    command: "rejectOneChange",
                    group: "trackChangesGroup"
                });
                editor.addMenuItem("acceptSelectedChangesItem", {
                    label: "Accept selected changes",
                    icon: this.path + "icons/ok.png",
                    command: "acceptSelectedChanges",
                    group: "trackChangesGroup"
                });
                editor.addMenuItem("rejectSelectedChangesItem", {
                    label: "Reject selected changes",
                    icon: this.path + "icons/remove.png",
                    command: "rejectSelectedChanges",
                    group: "trackChangesGroup"
                });
                editor.addMenuItem("acceptRowChangeItem", {
                    label: "Accept this row change",
                    icon: this.path + "icons/ok.png",
                    command: "acceptRowChange",
                    group: "trackChangesGroup"
                });
                editor.addMenuItem( "rejectRowChangeItem", {
                    label: "Reject this row change",
                    icon: this.path + "icons/remove.png",
                    command: "rejectRowChange",
                    group: "trackChangesGroup"
                });
                editor.addCommand("acceptOneChange", {
                    readOnly: 1,
                    canUndo: true,
                    editorFocus: false,
                    exec: function(editor) {
                        actions.acceptChange(editor, editor.getSelection().getStartElement(), numberModule);
                    }
                });
                editor.addCommand("rejectOneChange", {
                    readOnly: 1,
                    canUndo: true,
                    editorFocus: false,
                    exec: function(editor) {
                        actions.rejectChange(editor, editor.getSelection().getStartElement(), numberModule);
                    }
                });
                editor.addCommand("acceptSelectedChanges", {
                    readOnly: 1,
                    canUndo: true,
                    exec: function(editor) {
                        var tcElements = core.findElementsInSelection(editor.getSelection());
                        for (var i = tcElements.length - 1; i >= 0; i--) {
                            actions.acceptChange(editor, tcElements[i], numberModule);
                        }
                    }
                });
                editor.addCommand("rejectSelectedChanges", {
                    readOnly: 1,
                    canUndo: true,
                    exec: function(editor) {
                        var tcElements = core.findElementsInSelection(editor.getSelection());
                        for (var i = tcElements.length - 1; i >= 0; i--) {
                            actions.rejectChange(editor, tcElements[i], numberModule);
                        }
                    }
                });
                editor.addCommand("acceptRowChange", {
                    canUndo: true,
                    exec: function(editor) {
                        actions.acceptRowChange(editor, selectedElement);
                    }
                });
                editor.addCommand("rejectRowChange", {
                    canUndo: true,
                    exec: function(editor) {
                        actions.rejectRowChange(editor, selectedElement, numberModule);
                    }
                });
                editor.contextMenu.addListener(function(element) {
                    originalSelectedElement = element;
                    var isAi = element.getAttribute('data-akn-uid') && element.getAttribute('data-akn-uid') === leosPluginUtils.AI_USER;
                    editor.getMenuItem('acceptOneChangeItem').label = isAi ? "Accept this AI's prefilled text" : "Accept this change";
                    editor.getMenuItem('rejectOneChangeItem').label = isAi ? "Reject this AI's prefilled text" : "Reject this change";
                    var elementWithPseudoElt = core.getClosestElementWithPseudoElt(element, core.BEFORE);
                    if (elementWithPseudoElt && (elementWithPseudoElt.getAttribute(core.DATA_AKN_ACTION_NUMBER) || elementWithPseudoElt.getAttribute(core.DATA_AKN_ACTION_ENTER))
                        && !elementWithPseudoElt.getAttribute(core.ACTION_ATTR) && core.isMouseOverPseudoElt(elementWithPseudoElt, core.BEFORE, editor.LEOS.mousePosition)) {
                        editor.getSelection().fake(new CKEDITOR.dom.element(elementWithPseudoElt));
                        if ((elementWithPseudoElt.getAttribute(core.DATA_AKN_ACTION_NUMBER) && elementWithPseudoElt.getAttribute(leosPluginUtils.DATA_AKN_NUM))
                            || elementWithPseudoElt.getAttribute(core.DATA_AKN_ACTION_ENTER)) {
                            return {
                                acceptOneChangeItem: canUserAcceptChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED,
                                rejectOneChangeItem: canUserRejectChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED
                            };
                        } else if (elementWithPseudoElt.getAttribute(core.DATA_AKN_ACTION_NUMBER)
                            && (elementWithPseudoElt.getAttribute(leosPluginUtils.DATA_INDENT_ORIGIN_NUMBER)
                                || elementWithPseudoElt.getAttribute(leosPluginUtils.DATA_AKN_TC_ORIGINAL_NUMBER))){
                            return {
                                acceptOneChangeItem: canUserAcceptChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED,
                                rejectOneChangeItem: canUserRejectChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED
                            };
                        } else {
                            return {
                                acceptOneChangeItem: canUserAcceptChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED
                            };
                        }
                    } else {
                        var tcElement = element.$.closest(core.TRACKCHANGES_TABLE_ROW_ELEMENT_SELECTOR);
                        if (tcElement) { // Is a track change deleted row
                            selectedElement = new CKEDITOR.dom.element(tcElement);
                            isAi = selectedElement.getAttribute('data-akn-uid') && selectedElement.getAttribute('data-akn-uid') === leosPluginUtils.AI_USER;
                            editor.getMenuItem('acceptOneChangeItem').label = isAi ? "Accept this AI's prefilled text" : "Accept this change";
                            editor.getMenuItem('rejectOneChangeItem').label = isAi ? "Reject this AI's prefilled text" : "Reject this change";
                            return {
                                acceptRowChangeItem: canUserAcceptChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED,
                                rejectRowChangeItem: canUserRejectChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED
                            };
                        } else if (editor.getSelection().isCollapsed() && (element.getAttribute(core.ACTION_ATTR) === core.INSERT_ACTION)
                            && (element.getAttribute(core.DATA_AKN_SOFTACTION) === core.SOFTACTION_MOVE_FROM)) {
                            return {
                                acceptOneChangeItem: canUserAcceptChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED,
                                rejectOneChangeItem: canUserRejectChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED
                            };
                        } else if (editor.getSelection().isCollapsed() && (element.getAttribute(core.ACTION_ATTR) === core.DELETE_ACTION)
                            && (element.getAttribute(core.DATA_AKN_SOFTACTION) === core.SOFTACTION_MOVE_TO)) {
                            return {
                                acceptOneChangeItem: canUserAcceptChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED,
                                rejectOneChangeItem: canUserRejectChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED
                            };
                        }else if ((editor.getSelection().isCollapsed() || element.$.classList.contains("cke_widget_inline")) && !core.isInsideTrackedDeletedOrSoftMovedToElement(editor)) {
                            tcElement = element.$.closest(core.TRACKCHANGES_ELEMENT_SELECTOR);
                            if (tcElement) {
                                selectedElement = new CKEDITOR.dom.element(tcElement);
                                isAi = selectedElement.getAttribute('data-akn-uid') && selectedElement.getAttribute('data-akn-uid') === leosPluginUtils.AI_USER;
                                editor.getMenuItem('acceptOneChangeItem').label = isAi ? "Accept this AI's prefilled text" : "Accept this change";
                                editor.getMenuItem('rejectOneChangeItem').label = isAi ? "Reject this AI's prefilled text" : "Reject this change";
                                editor.getSelection().fake(new CKEDITOR.dom.element(tcElement));
                                return {
                                    acceptOneChangeItem: canUserAcceptChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED,
                                    rejectOneChangeItem: canUserRejectChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED
                                };
                            }
                        } else if (!editor.getSelection().isCollapsed()) {
                            var tcElements = core.findElementsInSelection(editor.getSelection());
                            if (tcElements.length > 0) {
                                return {
                                    acceptSelectedChangesItem: canUserAcceptChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED,
                                    rejectSelectedChangesItem: canUserRejectChanges ? CKEDITOR.TRISTATE_OFF : CKEDITOR.TRISTATE_DISABLED
                                };
                            }
                        }
                    }
                });
            }

            editor.on("change", function(event) {
                actions.handleEnterInTrackChanges(event.editor);
            }, null, null, 100);

            editor.on("handleTcAlternateClause", function (event) {
                function changeOption(option, callback) {
                    var currentElement = editor.element.$.firstChild;
                    if (currentElement && (currentElement.firstChild && currentElement.firstChild.id === 'spellchecker-contextmenu'
                            || !currentElement.getAttribute('leos:alternative'))
                        && editor.element.$.childNodes[1]) {
                        currentElement = editor.element.$.childNodes[1];
                    }
                    core.addTrackChangesAttributesForAlternative(editor, currentElement, currentIndex);
                    var isSignatory = currentElement && currentElement.getAttribute('data-akn-name') === core.SIGNATORY;
                    var isArticle = currentElement && currentElement.getAttribute('data-akn-name') === core.ARTICLE;
                    if(isArticle) {
                        currentElement.childNodes.forEach(child => {
                            if(!child.getAttribute('data-cke-widget-wrapper')) {
                                child.childNodes.forEach(subChild => {
                                    core.addTrackChangesAttributesForNumbering(editor, subChild, core.DELETE_ACTION);
                                })
                                editor.getSelection().selectElement(new CKEDITOR.dom.element(child));
                            }
                        });
                    } else {
                        editor.getSelection().selectElement(new CKEDITOR.dom.element(currentElement));
                    }
                    if (!core.isInsideTrackChangeElement(editor, core.DELETE_ACTION)) {
                        const insertedAlternativeSignatures = $(currentElement).find(core.TRACKCHANGES_ELEMENT_SELECTOR + core.SIGNATURE_SELECTOR);
                        // condition added in #2738, check if it can be removed in #2739
                        if (isSignatory && insertedAlternativeSignatures.length > 0) {
                            let insertedAlternativeSignature = new CKEDITOR.dom.element(insertedAlternativeSignatures[0]);
                            insertedAlternativeSignature.getChildren().toArray().forEach(child => {
                                child.getFirst().remove();
                                child.appendBogus();
                            });
                            insertedAlternativeSignature.setAttribute(core.ACTION_ATTR, core.DELETE_ACTION);
                            editor.getSelection().selectElement(insertedAlternativeSignature);
                        } else {
                            style.apply(editor, deleteTcStyle);
                        }
                    }
                    var tempEle = editor.document.createElement('div');
                    tempEle.$.innerHTML = option.content;
                    var content = isArticle || isSignatory ? tempEle.$.innerHTML : tempEle.$.innerText;
                    actions.insertNewData(editor, content);

                    if(callback) {
                        callback.call(editor);
                    }
                }

                if (isTrackChangesEnabled) {
                    var ckeditor = event.editor;
                    var optionList = event.data.optionList;
                    var callback = event.data.callback;
                    var newIndex = event.data.index;
                    var newOption = optionList.list.find(listOfOption => listOfOption.index == newIndex);

                    var currentElement = ckeditor.element.$.firstChild;
                    if (currentElement && (currentElement.firstChild && currentElement.firstChild.id === 'spellchecker-contextmenu'
                            || !currentElement.getAttribute('leos:alternative'))
                        && editor.element.$.childNodes[1]) {
                        currentElement = ckeditor.element.$.childNodes[1];
                    }
                    var currentIndex = currentElement.getAttribute("leos:selectedoption");
                    var trackChangeElements = $(currentElement).find("[data-akn-action]");
                    if(trackChangeElements.length > 0) {
                        trackChangeElements.each(function() {
                            actions.rejectChange(ckeditor, new CKEDITOR.dom.element(this), numberModule);
                        });
                        core.removeTrackChangesAttributesForAlternative(currentElement);
                    }
                    changeOption(newOption, callback);
                }
            });

            editor.on("handleTcEnter", function(event) {
                if(isTrackChangesEnabled) {
                    var element = event.data.data;
                    if (element.$.attributes && element.$.attributes[leosPluginUtils.DATA_REJECT_INSERTED_ENTER] && !element.$.attributes[leosPluginUtils.DATA_AKN_NUM]) {
                        element.getChildren().toArray().forEach(function(child) {
                            if (!child.getText().trim()) {
                                child.remove();
                            }
                        });

                        if(element.getChildCount() > 0) {
                            var previousSibling = element.getPrevious();

                            if (!previousSibling) {
                                var parent = element.getParent();
                                var prevParent = parent.getPrevious();

                                if (prevParent) {
                                    // Get the last child of the previous parent
                                    previousSibling = prevParent.getLast();
                                }
                            }
                            if(previousSibling) {
                                element.moveChildren(previousSibling, false);
                                var commonParent = element.getCommonAncestor( previousSibling ),
                                    node = element,
                                    removableParent = node;

                                while ( ( node = node.getParent() ) && !commonParent.equals( node ) && node.getChildCount() == 1 )
                                    removableParent = node;

                                removableParent.remove();
                            }
                        }

                        if (element && !element.getText().trim()) {
                            element.remove();
                        }

                        leosPluginUtils.manageParagraphs(editor);
                        leosPluginUtils.manageEmptyLists(editor);
                        leosPluginUtils.managePoints(editor);
                        leosPluginUtils.manageEmptySubparagraphs(editor);
                        leosPluginUtils.manageCrossheadings(editor);
                        leosPluginUtils.manageSiblingLists(editor);
                    }
                }
            });

            editor.on("handleTcIndent", function (event) {
                if (isTrackChangesEnabled) {
                    var element = event.data.data;
                    core.setOriginalNumber(element, event.data.previousNumber);
                    if ((element.getAttribute(core.DATA_AKN_TC_ORIGINAL_NUMBER) !== core.UNNUMBERED)
                        && (element.getAttribute(core.DATA_AKN_TC_ORIGINAL_NUMBER) !== core.NEW)
                        && element.getAttribute(leosPluginUtils.DATA_AKN_NUM)) {
                        if (element.getAttribute(core.DATA_AKN_TC_ORIGINAL_NUMBER) !== element.getAttribute(leosPluginUtils.DATA_AKN_NUM)
                            || element.getAttribute(core.DATA_INDENT_ORIGIN_LEVEL)
                            && element.getAttribute(core.DATA_INDENT_ORIGIN_LEVEL) != leosPluginUtils.calculateListDepthWithoutRoot(CKEDITOR.dom.element.get(element))) {
                            core.addTrackChangesAttributesForNumbering(editor, element, core.INSERT_ACTION);
                        } else {
                            core.removeTrackChangesAttributesForNumbering(element);
                        }
                    } else if ((element.getAttribute(core.DATA_AKN_TC_ORIGINAL_NUMBER) !== core.UNNUMBERED)
                        && (element.getAttribute(core.DATA_AKN_TC_ORIGINAL_NUMBER) !== core.NEW)
                        && !element.getAttribute(leosPluginUtils.DATA_AKN_NUM)) {
                        core.addTrackChangesAttributesForNumbering(editor, element, core.DELETE_ACTION);
                    } else if (element.getAttribute(core.DATA_AKN_TC_ORIGINAL_NUMBER) === core.UNNUMBERED) {
                        if (element.getAttribute(leosPluginUtils.DATA_AKN_NUM)) {
                            core.addTrackChangesAttributesForNumbering(editor, element, core.INSERT_ACTION);
                        } else if (element.getAttribute(core.DATA_AKN_ACTION_ENTER) !== core.DELETE_ACTION) {
                            core.removeTrackChangesAttributesForNumbering(element);
                        }
                    } else if (element.getAttribute(core.DATA_AKN_TC_ORIGINAL_NUMBER) === core.NEW) {
                        var closestList = $(element).closest('ol');
                        if (!!closestList && closestList.length > 0 && !isNumberedList(closestList[0])) {
                            element.removeAttribute("data-akn-num");
                        }
                        core.addTrackChangesAttributesForNumbering(editor, element, core.INSERT_ACTION);
                    }
                }

                function isNumberedList(orderedList) {
                    var listItems = unumberModule.removeCrossHeadingsFromListItems(orderedList.children);
                    var isNumbered = false;
                    if (!!listItems && listItems.length > 0) {
                        for (const element of listItems) {
                            if (element && !!element.attributes[leosPluginUtils.DATA_AKN_NUM]
                                && (!element.attributes['data-akn-action-number']
                                    || element.attributes['data-akn-action-number'].value !== 'delete')){
                                    isNumbered = true;
                                    break;
                            }
                        }
                    }
                    return isNumbered;
                }

            });

            editor.on("handleTrackTraceForEnterCreated", function (event) {
                if (isTrackChangesEnabled) {
                    var editor = event.editor;
                    var selection = editor.getSelection();
                    var ranges = selection && selection.getRanges();
                    var range = ranges && ranges[0];
                    var el = range && range.startContainer;
                    if (el) {
                        core.addTrackChangesAttributesForEnter(editor, el, core.INSERT_ACTION);
                    }
                }
            });

            editor.on("handleTrackTraceForEnterDeleted", function (event) {
                function getElementToSetAttributes(element) {
                    var elementToSetAttribute = element;
                    if (elementToSetAttribute.type === CKEDITOR.NODE_TEXT) { elementToSetAttribute = elementToSetAttribute.getParent() }
                    while (elementToSetAttribute.getName() !== 'li' && elementToSetAttribute.getName() !== 'p' && elementToSetAttribute.getParent()) {
                        elementToSetAttribute = elementToSetAttribute.getParent();
                    }
                    if (leosPluginUtils.isListIntroAndFirstSubparaOfPointOrPara(elementToSetAttribute)) {
                        elementToSetAttribute = getElementToSetAttributes(elementToSetAttribute.getParent());
                    }
                    return elementToSetAttribute;
                }
                if (isTrackChangesEnabled) {
                    var element = event.data;
                    var elementToSetAttribute = getElementToSetAttributes(element.startContainer);

                    // Not add the attributes if the attributes are already there
                    if (elementToSetAttribute.getAttribute(core.DATA_AKN_ACTION_ENTER) !== core.DELETE_ACTION) {
                        core.addTrackChangesAttributesForEnter(editor, elementToSetAttribute, core.DELETE_ACTION);
                        if (elementToSetAttribute.getAttribute(leosPluginUtils.DATA_AKN_NUM)) {
                            core.addTrackChangesAttributesForNumbering(editor, elementToSetAttribute, core.DELETE_ACTION);
                        } else {
                            elementToSetAttribute.setAttribute(core.DATA_AKN_TC_ORIGINAL_NUMBER, core.UNNUMBERED);
                        }
                        editor.fire("change");
                    }
                }
            });

            editor.on("setOriginalTcNumber", function (event) {
                if (isTrackChangesEnabled) {
                    var element = event.data.data;
                    var previousNumber = event.data.previousNumber;
                    core.setOriginalNumber(element, previousNumber);
                }
            });
            editor.on("handleTcComplexStructure", function (event) {
                if (isTrackChangesEnabled) {
                    dialogCommand.exec();
                }
            }, null, null, 100);

            // Update toggle display state when editor has focus
            editor.on("focus", function () {
                editor.getCommand("toggleDisplayCommand")
                    .setState(isTrackChangesShowed ? CKEDITOR.TRISTATE_ON : CKEDITOR.TRISTATE_OFF);
            });

            editor.on("toDataFormat", function(event) {
                event.data.dataValue = event.data.dataValue.replace(/leos:title="([\s\S][^:]+?)"/g, "leos:title=\"$1 : " + core.getDateFormat() + "\"");
                event.data.dataValue = event.data.dataValue.replace(/leos:title-number="([\s\S][^:]+?)"/g, "leos:title-number=\"$1 : " + core.getDateFormat() + "\"");
                event.data.dataValue = event.data.dataValue.replace(/leos:title-enter="([\s\S][^:]+?)"/g, "leos:title-enter=\"$1 : " + core.getDateFormat() + "\"");
                event.data.dataValue = event.data.dataValue.replace(/xml:id="XtempXtcX([\s\S][^:]+?)"/g, "");
            }, null, null, 15);

            editor.on("toHtml", function() {
                $(editor.editable().$).find("[data-akn-action='delete']").attr("data-wsc-ignore-checking", "true");
            }, null, null, 15);

            // Bind events if the Dom is ready!
            editor.on("contentDom", function() {

                var editable = editor.editable();

                // Initialize styles with selected track changes showed option
                core.updateTrackChangesStyles(core.getUserId(editor), editor.LEOS.proposalRef, isTrackChangesShowed);

                // Attach key listeners for table
                table.keyboardIntegration(editor);

                // Used for CTRL-X, to get the content BEFORE been deleted
                editable.attachListener(editor.document, "keydown", function(e) {
                    if (!editor.readOnly && !CKEDITOR.dialog?.getCurrent() && isTrackChangesEnabled && (editor.getSelection().getRanges().length > 0)) {
                        var event = new EventWrapper(e);
                        if (e.data.$.ctrlKey && event.getKeyCode() === UTILS.KEYS.KEY_X) {
                            editor.execCommand("copy");
                            style.apply(editor, deleteTcStyle);
                            var range = editor.getSelection().getRanges()[0];
                            range.collapse(false);
                            range.select();
                            event.getInstance().data.preventDefault();
                            event.getInstance().stop();
                        }
                        if (e.data.$.ctrlKey && event.getKeyCode() === UTILS.KEYS.KEY_V) {
                            style.apply(editor, insertTcStyle);
                            var range = editor.getSelection().getRanges()[0];
                            range.collapse(false);
                            range.select();
                            event.getInstance().data.preventDefault();
                            event.getInstance().stop();
                        }
                        
                        if ((event.getKeyCode() === UTILS.KEYS.KEY_DELETE) || (event.getKeyCode() === UTILS.KEYS.KEY_BACKSPACE)) {
                            editor.element.fire("input", new CKEDITOR.dom.event(new InputEvent("input")));
                        }
                    }
                });

                // Delete functionality - key - catch snapshots
                editable.attachListener(editor, "key", function(e) {
                    if (!editor.readOnly && !CKEDITOR.dialog?.getCurrent() && isTrackChangesEnabled && (editor.getSelection().getRanges().length > 0)) {
                        var event = new EventWrapper(e);

                        // On delete functionality(prevents/backup of text)
                        if ((event.getKeyCode() === UTILS.KEYS.KEY_DELETE) || (event.getKeyCode() === UTILS.KEYS.KEY_BACKSPACE)) {

                            if (core.isInsideTrackedDeletedOrSoftMovedToElement(editor)) { // Modifications inside a tracked element(no span) is not allowed
                                event.getInstance().data.domEvent.preventDefault();
                                event.getInstance().stop();
                                return;
                            }

                            editor.getSelection().getRanges()[0].optimize();
                            var range = editor.getSelection().getRanges()[0];
                            var initialRange = range.clone();
                            var initialCommonAncestor = initialRange.getCommonAncestor();
                            var deleteKey = (event.getKeyCode() === UTILS.KEYS.KEY_DELETE);

                            if (!deleteKey) {
                                var elementToDelete = range.getPreviousNode();
                                if (elementToDelete.type === CKEDITOR.NODE_TEXT && elementToDelete.$.textContent.replace(/\u200B/g,'') === '' && elementToDelete.getParent().getAttribute(core.DATA_AKN_ACTION_ENTER) === 'insert') {
                                    return;
                                }
                            }

                            var originalBackspace = false;
                            if (range.collapsed && range.startContainer.$.attributes && range.startContainer.$.attributes[leosPluginUtils.DATA_REJECT_INSERTED_ENTER]) {
                                var previousHtml = range.startContainer.getHtml();
                                range.startContainer.setText(" ");
                                range.startContainer.appendHtml(previousHtml);
                                originalBackspace = true;
                            }
                            if (!deleteKey && range.collapsed && range.startOffset === 0 && range.endOffset === 0 && range.startContainer.type === CKEDITOR.NODE_TEXT) {
                                var originalRange = range;
                                while (range.startContainer.$.localName !== "p" && range.startContainer.$.localName !== "li") {
                                    core.setToPosition(editor, range.startContainer, CKEDITOR.POSITION_BEFORE_START);
                                    range = editor.getSelection().getRanges()[0];
                                }
                                if (range.startOffset !== 0 || range.endOffset !== 0) {
                                    range = originalRange;
                                }
                            }
                            if (!deleteKey && range.collapsed && range.startOffset === 0 && range.endOffset === 0
                                && range.startContainer.$.attributes && range.startContainer.$.attributes[core.DATA_AKN_ACTION_ENTER]
                                && range.startContainer.$.attributes[core.DATA_AKN_ACTION_ENTER].value === core.INSERT_ACTION) {
                                var previousHtml = range.startContainer.getHtml();
                                range.startContainer.setText(" ");
                                range.startContainer.appendHtml(previousHtml);
                                originalBackspace = true;
                            }
                            if (!originalBackspace) {

                                if ((range.collapsed && actions.selectElementToDelete(deleteKey, editor)) || !range.collapsed) {
                                    var rangeWasCollapsed = range.collapsed;
                                    editor.fire("saveSnapshot");
                                    var previousElement = editor.getSelection().getRanges()[0].getPreviousEditableNode();
                                    style.apply(editor, deleteTcStyle);
                                    var noNewRange = true;
                                    if(!rangeWasCollapsed){
                                        // insert here code to delete the empty elements
                                        _removeEmptyElements(initialCommonAncestor);
                                        noNewRange = _safeSelectEnd(editor, previousElement, initialCommonAncestor, range);
                                    }
                                    editor.fire("saveSnapshot");
                                    if(noNewRange) {
                                        range = editor.getSelection().getRanges()[0];
                                        range.collapse(!deleteKey);
                                        range.select();
                                    }
                                    editor.fire("change");
                                }

                                event.getInstance().data.domEvent.preventDefault();
                                event.getInstance().stop();

                            }

                        }
                    }
                }, null, null, 9);

                // - Prevent of insert in Delete
                // - Insert functionality
                editable.attachListener(editor.document, "keypress", function(e) {
                    var event = new EventWrapper(e);
                    var character = event.getChar();
                    if (!editor.readOnly && !CKEDITOR.dialog?.getCurrent() && character && !e.data.$.ctrlKey && !e.data.$.metaKey
                        && (event.getKeyCode() != UTILS.KEYS.KEY_DELETE) && (event.getKeyCode() != UTILS.KEYS.KEY_BACKSPACE) && (event.getKeyCode() != 29)) { // Do not capture CTRL hotkeys & escape
                        if (core.isInsideTrackedDeletedOrSoftMovedToElement(editor)) { // Modifications inside a tracked element(no span) is not allowed
                            event.getInstance().data.preventDefault();
                            return;
                        }
                        if (isTrackChangesEnabled) {
                            if (!editor.getSelection().isCollapsed()) {
                                editor.fire("saveSnapshot");
                                style.apply(editor, deleteTcStyle);
                                var endContainer = editor.getSelection().getRanges()[0].endContainer; // Collapse range to write at end
                                core.setToEditablePosition(editor, endContainer, core.CARET_END);
                                editor.fire("saveSnapshot");
                            }
                            if (actions.insertNewData(editor, character)) { // Inserts the new data
                                event.getInstance().data.preventDefault(); // Prevent standard insert
                            }
                        } else {
                            var tcElement = core.isInsideTrackChangeElement(editor);
                            if (tcElement) {
                                var newTcElement = core.insertTrackChangeElement(editor, core.INSERT_ACTION, character, core.CARET_END);
                                core.breakParentAndMoveTo(editor, newTcElement, tcElement, core.CARET_END);
                                newTcElement.remove();
                                editor.insertHtml(character, "text");

                                event.getInstance().data.preventDefault(); // Prevent standard insert
                            }
                        }
                    }
                });

                // Prevent dropping and dragging text
                editable.attachListener(editor.document, "drop", function(e) {
                    e.data.preventDefault();
                });

                editable.attachListener(editor.document, "dragstart", function(e) {
                    e.data.preventDefault();
                });

                editor.on("paste", function(e) {
                    if (!CKEDITOR.dialog?.getCurrent() && isTrackChangesEnabled) {
                        var jElement = $("<div/>").html(e.data.dataValue);
                        $(jElement).find(core.TRACKCHANGES_ELEMENT + "[data-akn-action='delete']").remove();
                        var text = jElement.html();
                        var el = core.buildTrackChangeElement(editor, core.INSERT_ACTION, text, true);
                        if (editor.getSelection().getSelectedText().length > 0) { // On delete selection
                            var delEl = core.buildTrackChangeElement(editor, core.DELETE_ACTION, core.getSelectedHtml(editor), true);
                            e.data.dataValue = delEl.$.outerHTML + el.$.outerHTML;
                        } else { // Normal paste flow with track changes
                            e.data.dataValue = el.$.outerHTML;
                        }
                        editor.insertHtml(e.data.dataValue, "html");
                        e.cancel();
                    }
                });

            });

            // Catch toolbar buttons commands before execution
            editor.on("beforeCommandExec", function(event) {
                switch (event.data.name) {
                    case "bold":
                    case "italic":
                    case "subscript":
                    case "superscript":
                        if (isTrackChangesEnabled && editor.LEOS.isTrackChangesStyleFormattingEnabled) {
                            var formatStyleToBeApplied = style.FORMAT_STYLES.find(s => s.event === event.data.name);
                            if (event.data.command.state == CKEDITOR.TRISTATE_OFF) {
                                style.apply(editor, formatStyleToBeApplied.style);
                                editor.fire("change");
                                return false;
                            } else if (event.data.command.state == CKEDITOR.TRISTATE_ON) {
                                //TODO: Check style definition. Custom or default implementation no works with it.
                                //style.remove(editor, formatStyleToBeApplied.style);
                                //editor.removeStyle(formatStyleToBeApplied.style);
                            }
                        }
                        break;
                    case "authorialNoteWidget":
                    case "leosCrossReferenceWidget":
                    case "mathjax":
                    case "table":
                        if (isTrackChangesEnabled && ((editor.getSelection().isCollapsed() && (core.isInsideTrackChangeElement(editor, core.DELETE_ACTION)
                                || core.isInsideTrackedDeletedOrSoftMovedToElement(editor))) || !editor.getSelection().isCollapsed())) {
                            return false;
                        }
                        break;
                    case "specialchar":
                        if (core.isInsideTrackChangeElement(editor, core.DELETE_ACTION) || core.isInsideTrackedDeletedOrSoftMovedToElement(editor)) {
                            return false;
                        }
                        break;
                    case "tableDelete":
                    case "rowDelete":
                    case "rowInsertBefore":
                    case "rowInsertAfter":
                        if (isTrackChangesEnabled) {
                            if (editor.getSelection().isCollapsed() && originalSelectedElement) {
                                editor.getSelection().fake(originalSelectedElement);
                                originalSelectedElement = null;
                            }
                            table.execCustomCommand(editor, event.data.name);
                            editor.getSelection().fake(new CKEDITOR.dom.element(editor.editable().$.firstChild));
                            editor.fire("change");
                            return false;
                        }
                        break;
                    case "cut":
                        if (isTrackChangesEnabled) {
                            style.apply(editor, deleteTcStyle);
                            var range = editor.getSelection().getRanges()[0];
                            range.collapse(false);
                            range.select();
                            editor.fire("change");
                            return false;
                        }
                        break;
                    case "enter":
                        var trackedDeletedOrMovedToElement = core.isInsideTrackedDeletedOrSoftMovedToElement(editor);
                        if (trackedDeletedOrMovedToElement) {
                            core.setToEditablePosition(editor, trackedDeletedOrMovedToElement, core.CARET_END);
                        }
                        break;
                    case "leosIndentList":
                        handleMutations = true;
                }
            });

            editor.on("afterCommandExec", function(event) {
                if (event.data.name === "enter") {
                    addSplitAttrLiIfTextBeforeAnyTag(event);
                    var elementToRemoveAttribute = event.editor.getSelection().getStartElement().$.closest("li");
                    var newParagraph = null;
                    if (!elementToRemoveAttribute) {
                        elementToRemoveAttribute = event.editor.getSelection().getStartElement().$.closest("p");
                        if(elementToRemoveAttribute) {
                            newParagraph = $(elementToRemoveAttribute).prev('p[new]:not([data-akn-action-number])').filter(function() {
                                return $(this).text().trim() === '';
                            })[0];
                        }
                    }
                    if (elementToRemoveAttribute) {
                        elementToRemoveAttribute.removeAttribute(core.DATA_AKN_TC_ORIGINAL_NUMBER);
                        elementToRemoveAttribute.removeAttribute(core.DATA_AKN_ACTION_ENTER);
                        elementToRemoveAttribute.removeAttribute(leosPluginUtils.DATA_INDENT_ORIGIN_NUM_ID);
                        event.editor.fire("handleTcIndent", { data: elementToRemoveAttribute, previousNumber: elementToRemoveAttribute.getAttribute(leosPluginUtils.DATA_AKN_NUM) });
                        if(newParagraph) {
                            event.editor.fire("handleTcIndent", { data: newParagraph, previousNumber: newParagraph.getAttribute(leosPluginUtils.DATA_AKN_NUM) });
                        }
                    }
                }
            }, null, null, 15);

            editor.on('insertElement', function(evt) {
                if(isTrackChangesEnabled) {
                    const insertedElement = evt.data;
                    if (insertedElement && insertedElement.is('table')) {
                        const next = insertedElement.getNext();
                        if (next && next.is('p')) {
                            next.setAttribute(core.NEW, '');
                            evt.editor.fire("handleTcIndent", { data: next.$, previousNumber: null });
                        }
                    }
                }
            }, null, null, 15);

            // Implementation for tracking special characters
            // Handle element added by authorial note, references, mathjax and table
            CKEDITOR.on("dialogDefinition", function(event) {
                var theEditor = event.editor;
                isTrackChangesEnabled = theEditor.LEOS.isTrackChangesEnabled;
                if (isTrackChangesEnabled) {
                    switch (event.data.name) {
                        case "specialchar":
                            var onChoice = function(event) {
                                var target, value;
                                if (event.data)
                                    target = event.data.getTarget();
                                else
                                    target = new CKEDITOR.dom.element(event);

                                if (target.getName() == "a" && (value = target.getChild(0).getHtml())) {
                                    target.removeClass("cke_light_background");
                                    dialog.hide();

                                    // We must use "insertText" here to keep text styled.
                                    var span = theEditor.document.createElement("span");
                                    span.setHtml(value);

                                    // Special character tracking
                                    if (!theEditor.getSelection().isCollapsed()) {
                                        style.apply(theEditor, deleteTcStyle);
                                        var endContainer = theEditor.getSelection().getRanges()[0].endContainer;
                                        core.setToEditablePosition(theEditor, endContainer, core.CARET_END);
                                    }
                                    if (!actions.insertNewData(theEditor, span.getText())) {
                                        theEditor.insertText(span.getText());
                                    }
                                }
                            };
                            var onClick = CKEDITOR.tools.addFunction(onChoice);
                            var dialog = event.data.definition.dialog;
                            dialog.on("show", function() {
                                var specialCharElements = document.getElementsByClassName("cke_specialchar");
                                for (var i = 0; i < specialCharElements.length; i++) {
                                    specialCharElements[i].removeAttribute("onkeydown");
                                    specialCharElements[i].setAttribute("onclick","CKEDITOR.tools.callFunction(" + onClick + ", this); return false;");
                                }
                            });
                            break;
                        case "authorialNoteDialog":
                        case "leosCrossReferenceDialog":
                        case "leosBase64ImageDialog":
                        case "mathjax":
                            var dialog = event.data.definition.dialog;
                            dialog.on("ok", function(event) {
                                selectedElement = core.clone(event.sender._.editor.getSelection().getSelectedElement());
                                handleMutations = true;
                            });
                            break;
                        case "table":
                            var dialog = event.data.definition.dialog;
                            dialog.on("ok", function() {
                                handleMutations = true;
                            });
                            break;
                    }
                }
            });

            // Handle widgets deletion
            editor.widgets?.on("instanceCreated", function instanceCreated(event) {
                if (isTrackChangesEnabled) {
                    var widget = event.data;
                    widget.on("key", function(event) {
                        if ((event.data.keyCode === UTILS.KEYS.KEY_DELETE) || (event.data.keyCode === UTILS.KEYS.KEY_BACKSPACE)) {
                            var widgetElement = event.sender.element.$.closest(".cke_widget_inline");
                            editor.getSelection().selectElement(new CKEDITOR.dom.element(widgetElement));
                            if (!core.isInsideTrackChangeElement(editor, core.DELETE_ACTION)) {
                                style.apply(editor, deleteTcStyle);
                            }
                            // If widget is not removed then set new position
                            if (editor.getSelection().getRanges()[0].startOffset !== editor.getSelection().getRanges()[0].endOffset) {
                                core.setToEditablePosition(editor, editor.getSelection().getSelectedElement(),
                                    event.data.keyCode === UTILS.KEYS.KEY_BACKSPACE ? core.CARET_END : core.CARET_START);
                            }
                            event.cancel();
                        } else if ((event.data.keyCode === UTILS.KEYS.KEY_ENTER) &&
                                core.isInsideTrackChangeElement(editor, core.DELETE_ACTION)) {
                            event.cancel(); // Prevent open widget dialog
                        }
                    });
                    widget.on("doubleclick", function(event) {
                        if (editor.getSelection().getSelectedElement() &&
                                core.isInsideTrackChangeElement(editor, core.DELETE_ACTION)) {
                            event.cancel(); // Prevent open widget dialog
                        }
                    });
                }
            }, null, null, 11);

            // Add observer to CKEditor when data is received
            editor.on("receiveData", function() {
                function processModification(target) {
                    editor.getSelection().selectElement(target);
                    if (!core.isInsideTrackChangeElement(editor)) {
                        selectedElement.insertBefore(target);
                        style.apply(editor, deleteTcStyle);
                        core.setToEditablePosition(editor, target, core.CARET_END);
                        if (actions.insertNewData(editor, target.$.outerHTML)) {
                            target.remove();
                        }
                    }
                }
                function findFirstDiffPos(original, modified, replacementWord) {
                    if (original === modified) return -1;
                    for (var diffPos = 0; original[diffPos] == modified[diffPos]; diffPos++) {}
                    var maxBackwardPos = diffPos - replacementWord.length;
                    while ((diffPos >= 0) && !modified.substring(diffPos).startsWith(replacementWord)) {
                        if (diffPos <= maxBackwardPos) {
                            return -1;
                        }
                        diffPos--;
                    }
                    return diffPos;
                }
                function hasOnlyImage(nodeList) {
                    for (let node of nodeList) {
                        if (node.nodeType === Node.ELEMENT_NODE) {
                            if (node.tagName === 'BR' || node.tagName === 'IMG') {
                                continue;
                            }
                            else {
                                return false;
                            }
                        }
                        // Check for TEXT_NODE
                        else if (node.nodeType === Node.TEXT_NODE) {
                            const cleanedText = node.nodeValue.replace(/[\u200B\u200C\u200D\s]/g, '');
                            if (cleanedText.length === 0) {
                                continue;
                            }
                            else {
                                return false;
                            }
                        }
                        else {
                            continue;
                        }
                    }
                    return true;
                }
                function processMutations(mutations) {
                    if (handleMutations) {
                        handleMutations = false;
                        for (var mutation of mutations) {
                            if (mutation.type === "childList") {
                                for (var node of mutation.addedNodes) {
                                    if (!(node instanceof HTMLElement)) continue;
                                    if (node.classList.contains("cke_widget_authorialNoteWidget") || node.classList.contains("cke_widget_mathjax") ||
                                            node.classList.contains("cke_widget_leosCrossReferenceWidget")) {
                                        core.setToEditablePosition(editor, new CKEDITOR.dom.element(node), core.CARET_END);
                                        if (actions.insertNewData(editor, node.outerHTML)) {
                                            node.remove();
                                        }
                                        break;
                                    } else if (node.tagName === "IMG") {
                                        core.setToEditablePosition(editor, new CKEDITOR.dom.element(node), core.CARET_END);
                                        const value = hasOnlyImage(node.parentNode.childNodes);
                                        if (actions.insertNewData(editor, node.outerHTML)) {
                                            if (value) {
                                                //Images inside the <ins> tag are ignored by CKEditor and disappear if the tag has no text.
                                                // The <ins> tag is still required to wrap track changes and handle merge contributions.
                                                const parent = new CKEDITOR.dom.element(node).getParent();
                                                parent.appendText('\u200B'); // zero-width space
                                            }
                                            node.remove();
                                        }
                                    }
                                    else if ((node.tagName === "TABLE") && !node.id) { // It is a new table
                                        var rows = node.querySelectorAll("tr");
                                        rows.forEach(function (row) {
                                            if (!row.getAttribute(core.UID_ATTR)) {
                                                core.addTrackChangesAttributes(editor, row, core.INSERT_ACTION);
                                            }
                                        });
                                        break;
                                    } else if (node.tagName === "REF") {
                                        var target = node.closest(".cke_widget_inline");
                                        if (target && target.classList.contains("cke_widget_leosCrossReferenceWidget")) { // Cross-reference modification
                                            processModification(new CKEDITOR.dom.element(target));
                                        }
                                        break;
                                    } else if ((node.tagName === "DIV") && !node.id) { // It is a new list inside div (recital)
                                        var newList = node.querySelector("li");
                                        if (newList) {
                                            core.addTrackChangesAttributesForNumbering(editor, newList, core.INSERT_ACTION);
                                        }
                                        break;
                                    }
                                }
                            } else if (mutation.type === "attributes") {
                                var target = mutation.target.closest(".cke_widget_inline");
                                if (target && (target.classList.contains("cke_widget_authorialNoteWidget") || // Authorial note and Math modification
                                        target.classList.contains("cke_widget_mathjax"))) {
                                    processModification(new CKEDITOR.dom.element(target));
                                }
                                break;
                            }
                        }
                    } else if (handleMutationsDoneBySpellChecker) {
                        handleMutationsDoneBySpellChecker = false;
                        for (var mutation of mutations) {
                            if ((mutation.type === "characterData") && mutation.target.parentElement) {
                                var parentElement = mutation.target.parentElement;
                                var targetTextNode = new CKEDITOR.dom.text(mutation.target);
                                editor.getSelection().selectElement(targetTextNode);
                                var textNode = targetTextNode.$;
                                var textContent = textNode.data;
                                var updatedText = textContent.replace(/\u00A0/g, ' ');
                                textNode.replaceData(0, textContent.length, updatedText);
                                if (!core.isInsideTrackChangeElement(editor)) {
                                    if (mutation.oldValue) {
                                        var diffPos = findFirstDiffPos(mutation.oldValue, mutation.target.data, spellCheckerReplacementText);
                                        if (diffPos >= 0) {
                                            var startTextNode = new CKEDITOR.dom.text(mutation.target.data.substring(0, diffPos));
                                            startTextNode.insertBefore(targetTextNode);
                                            var finalTextNode = new CKEDITOR.dom.text(mutation.target.data.substring(diffPos + spellCheckerReplacementText.length));
                                            finalTextNode.insertAfter(targetTextNode);
                                        }
                                        var originalTextNode = new CKEDITOR.dom.text(spellCheckerOriginalText);
                                        originalTextNode.insertBefore(targetTextNode);
                                        editor.getSelection().selectElement(originalTextNode);
                                        style.apply(editor, deleteTcStyle);
                                        if (diffPos >= 0) {
                                            core.setToEditablePosition(editor, originalTextNode, core.CARET_END);
                                            if (actions.insertNewData(editor, spellCheckerReplacementText)) {
                                                targetTextNode.remove();
                                            }
                                        }
                                    } else {
                                        var originalTextNode = new CKEDITOR.dom.text(spellCheckerOriginalText);
                                        originalTextNode.insertBefore(targetTextNode);
                                        editor.getSelection().selectElement(originalTextNode);
                                        style.apply(editor, deleteTcStyle);
                                        core.setToEditablePosition(editor, originalTextNode, core.CARET_END);
                                        if (actions.insertNewData(editor, spellCheckerReplacementText)) {
                                            targetTextNode.remove();
                                        }
                                    }
                                }
                                editor.getSelection().fake(new CKEDITOR.dom.element(parentElement));
                                break;
                            }
                        }
                    }
                }
                function processSpellCheckerMutationsOnContextMenu(mutations) {
                    for (var mutation of mutations) {
                        if (mutation.type === "childList") {
                            for (var node of mutation.addedNodes) {
                                var menuButton = $(node).children("button").first();
                                if (menuButton) {
                                    menuButton.on("click", function() {
                                        handleMutationsDoneBySpellChecker = true;
                                        spellCheckerReplacementText = this.getAttribute("title");
                                        editor.fire("change"); // To enable ckeditor save buttons for spellchecker text replacement
                                    });
                                    menuButton.on("mouseenter", function() {
                                        handleMutationsDoneBySpellChecker = false;
                                        editor.getSelection().getStartElement().$.normalize(); // If user clicks on the text several text nodes are created causing several character data mutations
                                        var selectedSpellCheckerProblemElement = $("div.wsc-contenteditable-mirror").find(".wsc-problem-text--active:first").get(0);
                                        spellCheckerOriginalText = selectedSpellCheckerProblemElement.getAttribute("data-spelling-word") ?? selectedSpellCheckerProblemElement.getAttribute("data-grammar-phrase");
                                    });
                                }
                            }
                        }
                    }
                }
                if (editor.LEOS.spellCheckerName === UTILS.SPELLCHECKER.wsc) {
                    setTimeout(function() {
                        var spellCheckerContextMenuRootElement = $("div.wsc-contextmenu").get(0);
                        if (spellCheckerContextMenuRootElement && !spellCheckerContextMenuRootElement.mutationObserver) {
                            spellCheckerContextMenuRootElement.mutationObserver = new MutationObserver(processSpellCheckerMutationsOnContextMenu);
                            spellCheckerContextMenuRootElement.mutationObserver.observe(spellCheckerContextMenuRootElement,
                                { childList: true, subtree: true });
                        }
                    }, 2500);
                }
                if (isTrackChangesEnabled) {
                    var rootElement = editor.editable().$;
                    if (rootElement && !rootElement.mutationObserver) {
                        rootElement.mutationObserver = new MutationObserver(processMutations);
                        rootElement.mutationObserver.observe(rootElement, { childList: true, subtree: true,
                            attributes: true, attributeFilter: [ "data-cke-widget-data" ], characterData: true, characterDataOldValue: true });
                    }
                }
            });
        }
    }

    function _safeSelectEnd(editor, previousElement, initialCommonAncestor, oldRange) {
        if(initialCommonAncestor.type == CKEDITOR.NODE_TEXT){
            return true;
        }
        if(!previousElement ||
            (previousElement.type == CKEDITOR.NODE_ELEMENT
                && previousElement.getName() != 'p'
                && previousElement.getName() != 'li')){
            var editablesNodeList = initialCommonAncestor.find("p, li");
            if(editablesNodeList && editablesNodeList.count() > 0){
                previousElement = editablesNodeList.getItem(0);
            }
        }

        if (!previousElement
            || !previousElement.getParent
            || !previousElement.getParent()) {
            console.warn('Invalid element for selection');
            return true;
        }
        var id = (previousElement && previousElement.getId && previousElement.getId()) ?  previousElement.getId() : previousElement?.getParent().getId();
        var element = editor.editable().$.querySelector('#' + id);
        if (element) {
            previousElement = new CKEDITOR.dom.element(element);
        }
        if (!editor.editable().contains(previousElement)) {
            console.warn('Invalid element for selection');
            return true;
        }
        try {
            var newRange = editor.createRange();
            newRange.selectNodeContents(previousElement);
            newRange.collapse(false);
            editor.getSelection().selectRanges([newRange]);
            editor.focus();
            return false;
        } catch (e) {
            console.error('Selection failed:', e);
            return true;
        }
    }

    function _removeEmptyElements(fragment){
        // fragment is CKEDITOR.htmlParser.element
        if(typeof fragment.getOuterHtml === 'function') {
            var htmlElement = fragment.getOuterHtml();
            var eventDataAsObj = _cleanElements(htmlElement);
            var toHtml = eventDataAsObj.html();
            fragment.setHtml(toHtml);
        }
    }

    function _cleanElements(data) {
        var eventDataAsObject = $(data);
        var elementsToRemove = eventDataAsObject
            .find("li, p[data-akn-id], h2[data-akn-heading-id], p[data-akn-num-id], p[data-akn-element='subparagraph'], p[data-akn-name='aknParagraph']")
            .find("*").addBack().filter(function () {
                return UTILS.isEmptyElement(this);
            });
        if(elementsToRemove && elementsToRemove.length > 0){
            elementsToRemove.each(_checkEmptyAndRemove);
        }
        /*
           - empty node is the last point of a List removing it means removing also the List.
           - the list contains an intro subparagraph remove it outside the list structure
           */

        var olOrderedList = eventDataAsObject.find("ol[data-akn-name='aknOrderedList']");
        if(!olOrderedList || olOrderedList.length == 0){
            olOrderedList = eventDataAsObject.find("ol[data-akn-name='aknAnnexOrderedList']");
        }
        if (!olOrderedList || olOrderedList.length == 0) {
           olOrderedList = eventDataAsObject.find("ul[data-akn-name='UnNumberedBlockList'], ol[data-akn-name='NumberedBlockList']");
        }
        if(!!olOrderedList && olOrderedList.length > 0){
            for (let i = 0; i < olOrderedList.length; i++) {
                _checkEmptyOLAndRemove(olOrderedList[i], eventDataAsObject.attr('id'));
            }
        }
        return eventDataAsObject;
    }

    function  _checkEmptyOLAndRemove(elem, idToExit ){
        if (elem.childNodes.length === 0 ||
            (elem.childNodes.length === 1 && elem.childNodes[0].getAttribute("data-akn-element") !== "point")) {
            var parent = elem.parentNode;
            if (parent === null || parent.nodeType !== Node.ELEMENT_NODE || parent.getAttribute('id') === idToExit) {
                return;
            }
            var doRemove = true;
            if(elem.childNodes.length > 0 ) {
                if(parent.tagName !== 'OL' && elem.tagName !== 'LI') {
                    for (var i = 0; i < elem.childNodes[0].childNodes.length; i++) {
                        parent.appendChild(elem.childNodes[0].childNodes[i]);
                    }
                }else{
                    doRemove = false;
                }
            }
            if(doRemove) {
                elem.remove();
            }
            _checkEmptyOLAndRemove(parent, idToExit );
        }
    }

    function _checkEmptyAndRemove(index, elem){
        var isPBeforeTable = $(elem).is('p') && $(elem).prev().is('table');
        var isGrandParentAnnexList = $(elem).parent().parent().attr('data-akn-name') === 'aknAnnexList';
        isPBeforeTable = isPBeforeTable && !isGrandParentAnnexList;
        if (($(elem).parents('table').length === 0)  && !isPBeforeTable &&
            UTILS.isEmptyElement(elem) && ($.trim($(elem).text()) === '')) {
            var parent = $(elem).parent();
            $(elem).remove();
            _checkEmptyAndRemove(0, parent);
        }
    }

    var EventWrapper = function(_event) {
        var event = function() {
            return _event || window.event;
        }
        this.getInstance = function() {
            return event();
        }
        this.getChar = function() {
            var charCode = getCharCode();
            if (charCode === 0) {
                return null;
            }
            return String.fromCharCode(charCode);
        }
        this.getKeyCode = function() {
            var e = event();
            var charCode = e.data.domEvent ? e.data.domEvent.$.keyCode : (e.data.$ ? e.data.$.keyCode : e.data.keyCode);
            return charCode;
        }
        var getCharCode = function() {
            var e = event();
            var charCode = (CKEDITOR.env.ie ? (e.data.domEvent ? e.data.domEvent.$.keyCode : e.data.$.keyCode) : (e.data.domEvent ? e.data.domEvent.$.charCode : e.data.$.charCode));
            return charCode;
        }
    };

    function addSplitAttrLiIfTextBeforeAnyTag(event) {

        var selection = event.editor.getSelection();
        if (!selection) return;

        var range = selection.getRanges()[0];
        var currentLi = range.startContainer.getAscendant('li', true);
        if (!currentLi || currentLi.getName() !== 'li') return;
        currentLi.removeAttribute('data-akn-split-content');
        var children = currentLi.getChildren();
        if (children.count() === 0) return;

        var firstTextIndex = -1;
        var firstElementIndex = -1;

        for (var i = 0; i < children.count(); i++) {
            var child = children.getItem(i);

            if (child.type === CKEDITOR.NODE_TEXT) {
                if (child.getText().length > 0 && firstTextIndex === -1) {
                    firstTextIndex = i;
                }
            } else if (child.type === CKEDITOR.NODE_ELEMENT) {
                if (child.getName() !== 'br' && child.getName() !== 'em' && firstElementIndex === -1) {
                    firstElementIndex = i;
                }
            }
        }

        if (firstTextIndex !== -1 && (firstElementIndex === -1 || firstTextIndex < firstElementIndex)) {
            var prevLi = currentLi.getPrevious();
            var currentText = currentLi.getText() ? currentLi.getText().trim() : '';
            if (prevLi) {
                var prevText =  prevLi.getText() ? prevLi.getText().trim() : '';
                if (prevText.length > 0 && currentText.length > 0) {
                    if(event.editor.LEOS.isTrackChangesEnabled){
                        console.log(" Split detected  part of the content stayed above, part moved down.", currentLi.getId());
                        currentLi.setAttribute('data-akn-split-content', 'child');
                        prevLi.setAttribute('data-akn-split-content', 'parent');
                        var parentOl = prevLi.getParent();
                        if (parentOl && parentOl.getName() === 'ol') {
                            var outerLi = parentOl.getParent();
                            if (outerLi && outerLi.getName() === 'li') {
                               outerLi.setAttribute('data-akn-split-content', 'parent');
                            }
                        }
                    }
                } else if (prevText.length > 0 && currentText.length === 0) {
                     console.log("Just a blank new line after Enter.");
                } else if (prevText.length === 0 && currentText.length > 0) {
                    console.log(" Content was fully moved to new line.");
                } else {
                    console.log(" Both lines are empty unclear action.");
                }
            } else {
                console.log(" This is the first <li>, no previous sibling to compare.");
            }


        } else {
            currentLi.removeAttribute('data-akn-split-content');
            console.log(" Skipped <li>: first text does not come before any valid element (excluding <br>)");
        }
    }

    pluginTools.addPlugin(pluginName, pluginDefinition);

    // return plugin module
    var pluginModule = {
        name : pluginName,
        trackChanges: trackChanges
    };

    return pluginModule;
});
