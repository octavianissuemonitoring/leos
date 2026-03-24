class createActPage {
    elements = {
        dialogFooterContentButton: () => cy.get('.app-dialog-footer-content button span.eui-label'),
        nextBtn: () => this.elements.dialogFooterContentButton().contains('Next'),
        collapseAllBtn: () => cy.get("button[title='Collapse All']"),
        // previousBtn: () => cy.contains('Previous'),
        // cancelBtn: () => cy.contains('Cancel'),
        dialogHeader: () => cy.contains('Create new legislative document'),
        documentTitle: () => cy.get('input#docPurpose'),
        createBtn: () => cy.get('app-proposal-create-wizard .app-dialog-footer-content button.eui-button.eui-button--primary'),
        eeARelevanceInputCheckBox: () => cy.get("input[formcontrolname='eeaRelevance']"),
        templateList: () => cy.get('cdk-nested-tree-node label'),
        customTemplateCheckBox:() =>cy.get("input[formcontrolname='customTemplateAct']")
    }

    clickTemplateByName(templateName) {
        return cy.xpath("//label[contains(text(),'" + templateName + "')]").click();
    }

    clickNextBtn() {
        this.elements.nextBtn().click();
    }

    enterProposalTitle(title) {
        this.elements.documentTitle().clear().type(title);
    }

    clickCreateBtn() {
        this.elements.createBtn().click();
    }

    clickEEARelevanceInputCheckBox() {
        this.elements.eeARelevanceInputCheckBox().click();
    }

    clickCustomtemplateCheckBox() {
        this.elements.customTemplateCheckBox().click()
    }

}
export default new createActPage();