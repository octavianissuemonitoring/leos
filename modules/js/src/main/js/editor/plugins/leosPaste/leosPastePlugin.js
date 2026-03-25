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
/**
 * @fileOverview Handles the tables. It uses the transformer 'leosPasteTransformer' more information could be found here
 * https://webgate.ec.europa.eu/CITnet/confluence/display/LEOS/Annex+Mappings
 */
; // jshint ignore:line
define(function leosPastePluginModule(require) {
    'use strict';

    // load module dependencies
    var pluginTools = require('plugins/pluginTools');
    var pluginName = 'leosPaste';
    var REF = "ref";
    var MREF = "mref";

    var pluginDefinition = {
        init: function init(editor) {

            editor.on('paste', function (evt) {
                var dataValue = evt.data.dataValue;
                if((dataValue.startsWith('<img') || dataValue.startsWith('<table'))) {
                    if(dataValue.startsWith('<table')) {
                        evt.data.dataValue = cleanWordTable(dataValue);
                    }
                } else {

                    // Parse the HTML string to pseudo-DOM structure.
                    dataValue = dataValue.replaceAll(/\sid=".*?"/g, '')
                        .replaceAll(/\sdata-akn-mp-id=".*?"/g, '')
                        .replaceAll(/<em /g, '<i ')
                        .replaceAll(/<em>/g, '<i>')
                        .replaceAll(/<\/em>/g, '<\/i>')
                        .replaceAll(/<strong/g, '<b')
                        .replaceAll(/strong>/g, 'b>')
                        .replace(/&amp;nbsp;/g, ' ')// process non breaking spaces
                        .replace(/&nbsp;/g, ' ')
                        .replace(/&#xa0;/g, ' ')
                        .replace(/&amp;#xa0;/g, ' ')
                        .replace(/\u00A0/g, ' ')
                        .replace(/&#160;/g, ' ');

                    dataValue = _stripHtmlSecurely(dataValue);
                    var fragment = CKEDITOR.htmlParser.fragment.fromHtml(dataValue);
                    fragment.forEach(function (node) {//saving editor to reuse later
                        node.editor = editor;
                    });

                    //Process the structure
                    _processPaste(editor, fragment, evt.data.type);

                    //Write back the object structure in dataValue
                    var writer = new CKEDITOR.htmlParser.basicWriter();
                    fragment.writeHtml(writer);
                    evt.data.dataValue = writer.getHtml(false);
                }
            }, 7);
        }
    };

    function cleanWordTable(htmlString) {
        const parser = new DOMParser();
        const doc = parser.parseFromString(htmlString, 'text/html');
        const table = doc.querySelector('table');

        if (!table) return '';

        // 1. Remove tbody but preserve the rows (tr)
        const tbody = table.querySelector('tbody');
        if (tbody) {
            while (tbody.firstChild) {
                // Move rows from tbody to table level
                table.insertBefore(tbody.firstChild, tbody);
            }
            tbody.remove();
        }

        // 2. Process all Rows
        const rows = table.querySelectorAll('tr');
        rows.forEach(row => {
            // Strip all attributes (class, style, aria-rowindex, etc.)
            while (row.attributes.length > 0) {
                row.removeAttribute(row.attributes[0].name);
            }

            // 3. Process all Cells
            const cells = row.querySelectorAll('td');
            cells.forEach(cell => {
                // Capture only the visible text, ignoring nested divs/spans
                const cleanText = cell.textContent.trim();

                // Strip all attributes from the td
                while (cell.attributes.length > 0) {
                    cell.removeAttribute(cell.attributes[0].name);
                }

                // Replace messy innerHTML with a clean <p> tag
                if (cleanText) {
                    cell.innerHTML = `<p>${cleanText}</p>`;
                } else {
                    // Handle empty cells with a non-breaking space to maintain layout
                    cell.innerHTML = '<p>&nbsp;</p>';
                }
            });
        });

        // 4. Strip all table-level attributes
        while (table.attributes.length > 0) {
            table.removeAttribute(table.attributes[0].name);
        }

        // Optional: Add a standard border for the editor view
        table.setAttribute('border', '1');
        table.setAttribute('style', 'border-collapse: collapse; width: 100%;');

        return table.outerHTML;
    }

// Usage:
    const rawHtml = `... your table string ...`;
    const cleanHtml = cleanWordTable(rawHtml);
    console.log(cleanHtml);

    var numberingRegex = new RegExp(/^\s*[([{]?.{1,3}(\..{1,2})*[.)\]}]?\s*$/);
    var htmlFilter = new CKEDITOR.htmlParser.filter({
        elements: {
            $: function (element) {
                //remove all styles and classes
                delete element.attributes.style;
                delete element.attributes.class;

                if (numberingRegex.test(element.getHtml()) && element.name !== REF && element.name !== MREF && element.parent) {
                    return false;
                }

                //remove element if element is block element and not allowed in editor
                if (element.parent
                    && (CKEDITOR.dtd.$block[element.name] // p etc any block element
                    || !allowedInEditor(element) )) { //TODO find solution for table in article
                    element.replaceWithChildren();
                }

                function allowedInEditor(element){
                    return (element.editor.config.pasteFilter.replace(/\[\*\]/g,'').split('; ').includes(element.name));
                }
            },
            u: function (element) {
                if (element.parent) {// if not already removed
                    var textContent = convertElementToText(element).trim();
                    if (!textContent) {//if empty, remove
                        return false;
                    }
                    element.replaceWith(element);
                }
            },
            b: function (element) {
                if (element.parent) {// if not already removed
                    var textContent = convertElementToText(element).trim();
                    if (!textContent) {//if empty, remove
                        return false;
                    }
                    element.replaceWith(element);
                }
            },
            i: function (element) {
                if (element.parent) {// if not already removed
                    var textContent = convertElementToText(element).trim();
                    if (!textContent) {//if empty, remove
                        return false;
                    }
                    element.replaceWith(element);
                }
            },
            sup: function (element) {
                if (element.parent) {// if not already removed
                    var textContent = convertElementToText(element).trim();
                    if (!textContent) {//if empty, remove
                        return false;
                    }
                    element.replaceWith(element);
                }
            },
            sub: function (element) {
                if (element.parent) {// if not already removed
                    var textContent = convertElementToText(element).trim();
                    if (!textContent) {//if empty, remove
                        return false;
                    }
                    element.replaceWith(element);
                }
            },
            a: function (element) {
                if (element.parent) {// if not already removed
                    //Convert to Authnote??
                    var textContent = convertElementToText(element).trim();
                    if (!textContent) {//if empty, remove
                        return false;
                    }
                    element.replaceWith(new CKEDITOR.htmlParser.text(textContent));
                }
            },
            span: function (element) {
                //Span needs to be kept as text only
                if (element.parent) {// if not already removed
                    var textContent = convertElementToText(element);//TODO find solution for bold/italic
                    element.replaceWith(new CKEDITOR.htmlParser.text(textContent));
                }
            },
            p:function (element) {
                //P will stay as it is but all its children will be accumulated into a single text node
                if (element.parent) {
                    // 1. Filter the children first (allows $ handler to clean up nested junk)
                    element.filterChildren(htmlFilter);
                    var text = '';
                    var childrenToRemove = []; // Store children references to remove them safely later
                    // 2. Iterate and collect all text content
                    for (var i = 0; i < element.children.length; i++) {
                        var child = element.children[i];
                        // If a child somehow lost its parent but is still in the list, re-assign it
                        // (This handles intermediate filtering steps)
                        if (!child.parent) {
                            child.parent = element;
                        }
                        // Convert the child node (and its descendants) to plain text
                        text += convertElementToText(child);
                        // Mark the child for removal
                        childrenToRemove.push(child);
                    }
                    // 3. Clean up the children first (important to avoid confusion with the parser)
                    for (var j = 0; j < childrenToRemove.length; j++) {
                        // Check if the child still has a parent (i.e., is still attached) before removing
                        if (childrenToRemove[j].parent) {
                            childrenToRemove[j].remove();
                        }
                    }
                    // 4. Add the single, concatenated text node back to the parent <p> element
                    if (text) {
                        element.add(new CKEDITOR.htmlParser.text(text));
                    }
                }
            },
            br: function (element) {
                if (element.parent) {
                    return false;
                }
            }
        }
    });

    function convertElementToText(node){
        if(node.type == CKEDITOR.NODE_TEXT){
            return node.value;
        }
        var text = '';
        for ( var i = 0, len = node.children.length; i < len; i++ ) {
            if(node.children[i].type == CKEDITOR.NODE_ELEMENT) {
                text += convertElementToText(node.children[i]);
            }
            else if(node.children[i].type == CKEDITOR.NODE_TEXT) {
                text+=node.children[i].value;
            }
        }
        return text;
    }

    function _processPaste(editor, fragment, type) {
        //Check for <span> as widget and extract its child to be added as first child
        var idx = _isWidgetPresent(fragment);
        if(idx && idx != -1) {
            let child = fragment.children[idx].getFirst(); //get first child as widget
            fragment.children[idx].replaceWith(child);
        }
        if (type === 'html') {
            fragment.filter(htmlFilter); //clean using filter for html and text
            _convertToAknXmlFragment(editor, fragment);
            _wrapUnderMref(fragment);
        }
        else if (type === 'text') {
			if(_hasElementNodes(fragment)) {
				fragment.filter(htmlFilter);//clean using filter for html and text
            	_convertToAknXmlFragment(editor, fragment);
			}
            //it will come here as text for PDF
            //TODO
        }
    }

    function _isWidgetPresent(fragment) {
        if(!fragment || !fragment.children || fragment.children.length <= 0) {
            return -1;
        }
        for ( var idx = 0, len = fragment.children.length; idx < len; idx++ ) {
            if(fragment.children[idx].type == CKEDITOR.NODE_ELEMENT) {
                return fragment.children[idx].attributes && fragment.children[idx].attributes.class &&
                    fragment.children[idx].attributes.class.includes('cke_widget_wrapper') ? idx : -1;
            }
        }
    }

    function _wrapUnderMref(fragment) {

        let refChildren = fragment.children.filter(function (child) {
            return child.name === REF;
        });
        if(refChildren && refChildren.length > 0) {
            // Create a new mref node
            let mref = new CKEDITOR.htmlParser.element('mref');
            //add existing children to mref
            fragment.children.forEach(function (child) {
                mref.add(child);
            });
            //clear the exising children
            fragment.children = [];
            //add the new mref node to fragment
            fragment.add(mref);
        }
    }

	function _hasElementNodes(fragment) {
		if(!fragment || !fragment.children || fragment.children.length <= 0) {
			return false;
		}
		for ( var idx = 0, len = fragment.children.length; idx < len; idx++ ) {
			if(fragment.children[idx].type == CKEDITOR.NODE_ELEMENT) {
				return true;
			}
		}
		return false;
	}

    function _convertToAknXmlFragment(editor, fragment) {
        var configElement = editor.config.defaultPasteElement;// this should come from profile
        if (configElement) {
            configElement
                .split('/')
                .reverse()
                .filter(tag =>(tag !== 'text'))
                .forEach(
                    function (currentValue, index, array) {
                        for (var i = 0; i < fragment.children.length; i++) {
                            fragment.children[i].wrapWith(new CKEDITOR.htmlParser.element(currentValue, {}));
                        }
                    }
                );
        }//else let it be text
    }

    function _stripHtmlSecurely(htmlString) {
        const parser = new DOMParser();
        const doc = parser.parseFromString(htmlString, 'text/html');

        // Select all script and style tags and remove them
        const elements = doc.querySelectorAll('script, style');
        elements.forEach(el => el.remove());

        return doc.body.textContent || "";
    }

    pluginTools.addPlugin(pluginName, pluginDefinition);

    // return plugin module
    var pluginModule = {
        name: pluginName,
    };

    return pluginModule;
});
