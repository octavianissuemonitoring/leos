class createProposalPage {
    elements = {
        nextBtn: () => cy.contains('Next'),
        previousBtn: () => cy.contains('Previous'),
        cancelBtn: () => cy.contains('Cancel'),
        dialogHeader: () => cy.contains('Create new legislative document'),
        documentTitle: () => cy.get('input#docPurpose'),
        createBtn: () => cy.get('app-proposal-create-wizard .app-dialog-footer-content button.eui-button.eui-button--primary')
    }

    clickTemplateByName(templateName) {
        return cy.xpath("//app-proposal-create-template-selector//label[contains(text(),'" + templateName + "')]").realClick();
    }

    clickNextBtn() {
        this.elements.nextBtn().realClick();
    }

    enterProposalTitle(title) {
        this.elements.documentTitle().clear().type(title);
    }

    clickCreateBtn() {
        this.elements.createBtn().realClick();
    }
}
export default new createProposalPage();