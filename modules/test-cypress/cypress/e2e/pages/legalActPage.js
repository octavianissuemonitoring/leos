import headerPage from './headerPage';
class legalActPage extends headerPage {
    elements = {
        closeBtn: () => cy.contains('Close'),
        annotationSideBar: () => cy.contains('Annotations & document notes'),
        ribbonToolBar: () => cy.get('app-ribbon-toolbar-container'),
        threeDots: () => cy.get(".leos-actions-icon[style='display: inline-block;']"),
        editIconActionMenu: () => cy.get(".leos-actions.Vaadin-Icons span[data-widget-type='edit'][style='display: inline-block;']"),
        previousIconActionMenu: () => cy.get(".leos-actions.Vaadin-Icons span[data-widget-type='insert.before'][style='display: inline-block;']"),
        nextIconActionMenu: () => cy.get(".leos-actions.Vaadin-Icons span[data-widget-type='insert.after'][style='display: inline-block;']"),
        deleteIconActionMenu: () => cy.get(".leos-actions.Vaadin-Icons span[data-widget-type='delete'][style='display: inline-block;']"),
        trackChangesEnableToggle: () => cy.get("#SEE-TRACK_CHANGES-ID").find("input").first(),
        longTitle: () => cy.get('#_preface__longtitle__p__docpurpose'),
        bill: () => cy.get('bill'),
        preface: () => this.elements.bill().find('preface'),
        longtitle: () => this.elements.preface().find('longtitle'),
        docpurpose: () => this.elements.longtitle().find('docpurpose'),
        recitalFromImportOj: () => cy.get("recital[id^='_imp_']"),
        articleFromImportOj: () => cy.get("article[id^='_imp_']")
    }

    clickCloseBtn() {
        this.elements.closeBtn().click();
    }

    clickEnableTrackchangesToggleBtn() {
        this.elements.trackChangesEnableToggle().realClick();
    }

    getAllParagraphFromArticle(articleNumber) {
        return this.getArticle(articleNumber).find('paragraph');
    }

    getCitation(citationNumber) {
        return cy.xpath("//citation[" + citationNumber + "]");
    }

    getRecital(recitalNumber) {
        return cy.xpath("//recital[" + recitalNumber + "]");
    }

    getArticle(articleNumber) {
        return cy.get('article').eq(articleNumber-1);
    }

    mouseHoverAndClickOnArticle(articleNumber) {
        this.getArticle(articleNumber).invoke('attr', 'id').then(id => cy.get("#" + id).realHover({ position: "top" }).realClick({ position: "top" }));
    }

    mouseHoverAndClickOnCitation(citationNumber) {
        cy.xpath("//citation[" + citationNumber + "]").realHover().invoke('attr', 'id').then(id => cy.get("#" + id).realHover().realClick({ position: "topLeft" }));
    }

    mouseHoverAndClickOnRecital(recitalNumber) {
        cy.xpath("//recital[" + recitalNumber + "]").realHover().invoke('attr', 'id').then(id => cy.get("#" + id).realHover().click({ force: true }));
    }

    mouseHoverOnThreeDots() {
        this.elements.threeDots().trigger('mouseover');
    }

    getMRefTextFromCitation(mreferenceNumber,citationNumber){
        return this.getCitation(citationNumber).find('mref').eq(mreferenceNumber-1);
    }

    getMRefTextFromRecital(mreferenceNumber,recitalNumber){
        return this.getRecital(recitalNumber).find('mref').eq(mreferenceNumber-1);
    }

    getMRefTextFromPointOfParagraphOfArticle(mreferenceNumber, pointNumber, listNumber, paragraphNumber, articleNumber){
        return this.getContentOfPointOfParagrapFromArticle(pointNumber, listNumber, paragraphNumber, articleNumber).find('mref').eq(mreferenceNumber-1);
    }

    getMRefTextFromParagraphOfArticle(mreferenceNumber, paragraphNumber, articleNumber){
        return this.getContentOfParagraphFromArticle(paragraphNumber, articleNumber).find('mref').eq(mreferenceNumber-1);
    }

    clickRefOfMRefOfCitation(mreferenceNumber, citationNumber){
        this.getCitation(citationNumber).find('mref').eq(mreferenceNumber-1).find('ref').click();
    }

    clickRefOfMRefOfRecital(mreferenceNumber, recitalNumber){
        this.getRecital(recitalNumber).find('mref').eq(mreferenceNumber-1).find('ref').click();
    }

    clickRefOfMRefOfParagraphOfArticle(mreferenceNumber, paragraphNumber, articleNumber){
        this.getParagraphFromArticle(paragraphNumber, articleNumber).find('mref').eq(mreferenceNumber-1).find('ref').click();
    }

    clickRefOfMRefOfPointOfParagraphOfArticle(mreferenceNumber, pointNumber, listNumber, paragraphNumber, articleNumber){
        this.getPointOfParagrapFromArticle(pointNumber, listNumber, paragraphNumber, articleNumber).find('mref').eq(mreferenceNumber-1).find('ref').click();
    }

    clickEditIconOfCitation(citationNumber) {
        this.getCitation(citationNumber).invoke('attr', 'id').then(id => cy.get("#" + id).trigger('mouseover').next('div .leos-actions').find('.leos-actions-icon').realHover({ position: "top" }).click('top', { force: true }).parent().find("span[data-widget-type='edit']").click({ force: true }));
    }

    clickEditIconOfArticle(articleNumber) {
        this.getArticle(articleNumber).invoke('attr', 'id').then(id => cy.get("#" + id).trigger('mouseover').next('div .leos-actions').find('.leos-actions-icon').realHover({ position: "top" }).click('top', { force: true }).parent().find("span[data-widget-type='edit']").click({ force: true }));
    }

    clickInsertAfterIconOfArticle(articleNumber) {
        this.getArticle(articleNumber).invoke('attr', 'id').then(id => cy.get("#" + id).trigger('mouseover').next('div .leos-actions').find('.leos-actions-icon').realHover({ position: "top" }).click('top', { force: true }).parent().find("span[data-widget-type='insert.after']").click({ force: true }));
    }

    getIndentTagFromArticle(articleNumber) {
        return this.getArticle(articleNumber).find('indent');
    }

    getParagraphFromArticle(paragraphNumber, articleNumber) {
        return this.getArticle(articleNumber).children('paragraph').eq(paragraphNumber-1);
    }

    getPointOfParagrapFromArticle(pointNumber, listNumber, paragraphNumber, articleNumber){
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).children('list').eq(listNumber-1).children('point').eq(pointNumber-1);
    }

    getPointOfPointOfParagrapFromArticle(pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber){
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).children('list').eq(listNumber1-1).children('point').eq(pointNumber1-1).children('list').eq(listNumber2-1).children('point').eq(pointNumber2-1);
    }

    getPointOfPointOfPointOfParagrapFromArticle(pointNumber3, listNumber3, pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber){
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).children('list').eq(listNumber1-1).children('point').eq(pointNumber1-1).children('list').eq(listNumber2-1).children('point').eq(pointNumber2-1).children('list').eq(listNumber3-1).children('point').eq(pointNumber3-1);
    }

    getIndentOfPointOfPointOfPointOfParagrapFromArticle(indentNumber, listNumber4, pointNumber3, listNumber3, pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber){
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).children('list').eq(listNumber1-1).children('point').eq(pointNumber1-1).children('list').eq(listNumber2-1).children('point').eq(pointNumber2-1).children('list').eq(listNumber3-1).children('point').eq(pointNumber3-1).children('list').eq(listNumber4-1).children('indent').eq(indentNumber-1);
    }

    getSubparagraphOfListOfParagrapFromArticle(subparagraphNumber, listNumber, paragraphNumber, articleNumber){
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).children('list').eq(listNumber-1).children('subparagraph').eq(subparagraphNumber-1);
    }

    getSubParagraphOfPointOfParagraphOfArticle(subparagraphNumber, subParagraphListNumber, pointNumber, poinListNumber, paragraphNumber, articleNumber){
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).children('list').eq(poinListNumber-1).children('point').eq(pointNumber-1).children('list').eq(subParagraphListNumber-1).children('subparagraph').eq(subparagraphNumber-1);
    }

    getSubParagraphOfPointOfPointOfParagraphOfArticle(subparagraphNumber, subParagraphListNumber, pointNumber2, poinListNumber2, pointNumber1, poinListNumber1, paragraphNumber, articleNumber){
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).children('list').eq(poinListNumber1-1).children('point').eq(pointNumber1-1).children('list').eq(poinListNumber2-1).children('point').eq(pointNumber2-1).children('list').eq(subParagraphListNumber-1).children('subparagraph').eq(subparagraphNumber-1);
    }

    getSubParagraphOfPointOfPointOfPointOfParagraphOfArticle(subparagraphNumber, subParagraphListNumber, pointNumber3, poinListNumber3, pointNumber2, poinListNumber2, pointNumber1, poinListNumber1, paragraphNumber, articleNumber){
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).children('list').eq(poinListNumber1-1).children('point').eq(pointNumber1-1).children('list').eq(poinListNumber2-1).children('point').eq(pointNumber2-1).children('list').eq(poinListNumber3-1).children('point').eq(pointNumber3-1).children('list').eq(subParagraphListNumber-1).children('subparagraph').eq(subparagraphNumber-1);
    }

    getSubparagraphOfParagrapFromArticle(subparagraphNumber, paragraphNumber, articleNumber){
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).children('subparagraph').eq(subparagraphNumber-1);
    }

    getSubParagraphRefersToListOfParagraphOfArticle(subparagraphRefersTo, listNumber, paragraphNumber, articleNumber){
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).children('list').eq(listNumber-1).children("subparagraph[refersto='"+subparagraphRefersTo+"']");
    }

    getHeadingFromArticle(articleNumber) {
        return this.getArticle(articleNumber).children('heading');
    }

    getNumTagOfParagraphFromArticle(paragraphNumber, articleNumber){
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).children('num');
    }

    getNumTagOfPointOfParagraphFromArticle(pointNumber, listNumber, paragraphNumber, articleNumber){
        return this.getPointOfParagrapFromArticle(pointNumber, listNumber, paragraphNumber, articleNumber).children('num');
    }
    
    getNumTagOfPointOfPointOfParagraphFromArticle(pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber){
        return this.getPointOfPointOfParagrapFromArticle(pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber).children('num');
    }

    getNumTagOfPointOfPointOfPointOfParagraphFromArticle(pointNumber3, listNumber3, pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber){
        return this.getPointOfPointOfPointOfParagrapFromArticle(pointNumber3, listNumber3, pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber).children('num');
    }

    getNumTagOfIndentOfPointOfPointOfPointOfParagraphFromArticle(indentNumber, listNumber4, pointNumber3, listNumber3, pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber){
        return this.getIndentOfPointOfPointOfPointOfParagrapFromArticle(indentNumber, listNumber4, pointNumber3, listNumber3, pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber).children('num');
    }

    getContentOfParagraphFromArticle(paragraphNumber, articleNumber) {
        return this.getParagraphFromArticle(paragraphNumber, articleNumber).find('content aknp');
    }

    getContentOfPointOfParagrapFromArticle(pointNumber, listNumber, paragraphNumber, articleNumber){
        return this.getPointOfParagrapFromArticle(pointNumber, listNumber, paragraphNumber, articleNumber).find('content aknp');
    }

    getContentOfPointOfPointOfParagrapFromArticle(pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber, content){
        return this.getPointOfPointOfParagrapFromArticle(pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber).find('content aknp');
    }

    getContentOfPointOfPointOfPointOfParagrapFromArticle(pointNumber3, listNumber3, pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber){
        return this.getPointOfPointOfPointOfParagrapFromArticle(pointNumber3, listNumber3, pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber).find('content aknp');
    }

    getContentOfIndentOfPointOfPointOfPointOfParagraphFromArticle(indentNumber, listNumber4, pointNumber3, listNumber3, pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber){
        return this.getIndentOfPointOfPointOfPointOfParagrapFromArticle(indentNumber, listNumber4, pointNumber3, listNumber3, pointNumber2, listNumber2, pointNumber1, listNumber1, paragraphNumber, articleNumber).find('content aknp');
    }

    getContentOfSubparagraphOfListOfParagrapFromArticle(subparagraphNumber, listNumber, paragraphNumber, articleNumber){
        return this.getSubparagraphOfListOfParagrapFromArticle(subparagraphNumber, listNumber, paragraphNumber, articleNumber).find('content aknp');
    }

    getContentOfSubParagraphOfPointOfParagraphOfArticle(subparagraphNumber, subParagraphListNumber, pointNumber, poinListNumber, paragraphNumber, articleNumber){
        return this.getSubParagraphOfPointOfParagraphOfArticle(subparagraphNumber, subParagraphListNumber, pointNumber, poinListNumber, paragraphNumber, articleNumber).find('content aknp');
    }

    getContentOfSubParagraphOfPointOfPointOfParagraphOfArticle(subparagraphNumber, subParagraphListNumber, pointNumber2, poinListNumber2, pointNumber1, poinListNumber1, paragraphNumber, articleNumber){
        return this.getSubParagraphOfPointOfPointOfParagraphOfArticle(subparagraphNumber, subParagraphListNumber, pointNumber2, poinListNumber2, pointNumber1, poinListNumber1, paragraphNumber, articleNumber).find('content aknp');
    }

    getContentOfSubParagraphOfPointOfPointOfPointOfParagraphOfArticle(subparagraphNumber, subParagraphListNumber, pointNumber3, poinListNumber3, pointNumber2, poinListNumber2, pointNumber1, poinListNumber1, paragraphNumber, articleNumber){
        return this.getSubParagraphOfPointOfPointOfPointOfParagraphOfArticle(subparagraphNumber, subParagraphListNumber, pointNumber3, poinListNumber3, pointNumber2, poinListNumber2, pointNumber1, poinListNumber1, paragraphNumber, articleNumber).find('content aknp');
    }

    getContentOfSubparagraphOfParagrapFromArticle(subparagraphNumber, paragraphNumber, articleNumber){
        return this.getSubparagraphOfParagrapFromArticle(subparagraphNumber, paragraphNumber, articleNumber).find('content aknp');
    }

    getContentOfSubParagraphRefersToListOfParagraphOfArticle(subparagraphRefersTo, listNumber, paragraphNumber, articleNumber){
        return this.getSubParagraphRefersToListOfParagraphOfArticle(subparagraphRefersTo, listNumber, paragraphNumber, articleNumber).find('content aknp');
    }
}
export default new legalActPage();
import '@cypress/xpath';