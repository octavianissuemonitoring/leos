class ckEditorWindow {
    elements = {
        ckEditableInline: () => cy.get('.cke_editable.cke_editable_inline'),
        saveAndCloseBtn: () => cy.get('.cke_button__leosinlinesaveclose'),
        closeBtn: () => cy.get('.cke_button__leosinlinecancel'),
        saveBtn: () => cy.get('.cke_button__leosinlinesave'),
        undoBtn: () => cy.get('.cke_button__undo'),
        footNoteBtn: () => cy.get('.cke_button__authorialnotewidget'),
        internalReferenceBtn: () => cy.get('.cke_button__leoscrossreference')
    }

    addTextAtCurrentCursorPositionWhenCKEditorOpen(newContent) {
        cy.get('.cke_editable.cke_editable_inline').type('{insert}' + newContent);
    }

    clickDeleteFromKeyboardWhenCKEditorOpen() {
        cy.get('.cke_editable.cke_editable_inline').type('{del}');
    }

    clickEnterFromKeyboardWhenCKEditorOpen() {
        cy.get('.cke_editable.cke_editable_inline').type('{enter}');
    }

    getCkEditableInlineElement() {
        cy.wait(15000);
        return this.elements.ckEditableInline();
    }

    clickSaveAndCloseBtn() {
        this.elements.saveAndCloseBtn().click();
    }

    clickCloseBtn() {
        this.elements.closeBtn().click();
    }

    clickSaveBtn() {
        this.elements.saveBtn().click();
    }

    moveCursorToSpecificOffsetInParagraphOfArticle(offset, paragraphNumber, articleNumber) {
        this.moveCursor(offset, "#_art_" + articleNumber + "__para_" + paragraphNumber);
    }

    appendContentInParagraphInArticle(newContent, offset, paragraphNumber, articleNumber) {
        this.addContent(newContent, offset, "#_art_" + articleNumber + "__para_" + paragraphNumber);
    }

    addContentInCitation(newContent, offset, citationNumber) {
        this.addContent(newContent, offset, "#_cit_" + citationNumber);
    }

    addContentInRecital(newContent, offset, recitalNumber) {
        this.addContent(newContent, offset, "#_rec_" + recitalNumber);
    }

    selectContentInCitation(offsetStart, offsetEnd, citationNumber) {
        this.selectContent(offsetStart, offsetEnd, "#_cit_" + citationNumber);
    }

    selectContentInRecital(offsetStart, offsetEnd, recitalNumber) {
        this.selectContent(offsetStart, offsetEnd, "#_rec_" + recitalNumber);
    }

    selectContent(offsetStart, offsetEnd, element){
        cy.window().then((w) => {
            cy.wait(1000).then(() => {
                let editor = w.CKEDITOR.instances[Object.keys(w.CKEDITOR.instances)[0]];
                let elementToPutCursorParent = editor.element.findOne(element);
                let elementToPutCursor = elementToPutCursorParent.getChild(0);
                let range = editor.createRange();
                range.moveToPosition(elementToPutCursor, w.CKEDITOR.POSITION_AFTER_START);
                range.setStart(elementToPutCursor, offsetStart);
                range.setEnd(elementToPutCursor, offsetEnd);
                range.select();
            })
        });
    }

    addContent(newContent, offset, element){
        cy.window().then((w) => {
            cy.wait(1000).then(() => {
                let editor = w.CKEDITOR.instances[Object.keys(w.CKEDITOR.instances)[0]];
                let elementToPutCursorParent = editor.element.findOne(element);
                let elementToPutCursor = elementToPutCursorParent.getChild(0);
                let range = editor.createRange();
                range.moveToPosition(elementToPutCursor, w.CKEDITOR.POSITION_AFTER_START);
                range.setStart(elementToPutCursor, offset);
                range.setEnd(elementToPutCursor, offset);
                range.collapse(true);
                range.select();
                cy.get('.cke_editable.cke_editable_inline').type('{insert}' + newContent);
                editor.fire("change");
            })
        });
    }

    moveCursor(offset, element){
        cy.window().then((w) => {
            cy.wait(1000).then(() => {
                let editor = w.CKEDITOR.instances[Object.keys(w.CKEDITOR.instances)[0]];
                let elementToPutCursorParent = editor.element.findOne(element);
                let elementToPutCursor = elementToPutCursorParent.getChild(0);
                let range = editor.createRange();
                range.moveToPosition(elementToPutCursor, w.CKEDITOR.POSITION_AFTER_START);
                range.setStart(elementToPutCursor, offset);
                range.setEnd(elementToPutCursor, offset);
                range.collapse(true);
                range.select();
            })
        });
    }
}
export default new ckEditorWindow();