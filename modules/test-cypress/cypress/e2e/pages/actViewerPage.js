class actViewerPage {
    elements = {
        appProposalHeader: () => cy.get('app-proposal-header'),
        proposalTitle: () => this.elements.appProposalHeader().find('h1'),
        actionBtn: () => cy.get('app-proposal-actions-dropdown button'),
        euiDropDownItemContainer: () => cy.get('button .eui-dropdown-item__container'),
        euiDropDownItemContentText: () => this.elements.euiDropDownItemContainer().find('.eui-dropdown-item__content-text'),
        downloadBtn:() => this.elements.euiDropDownItemContentText().contains('Download'),
        deleteBtn: () => cy.get('button.eui-u-color-danger-100'),
        closeBtn: () => cy.contains("Close"),
        legalActLink: () => cy.get('.eui-tab-content-wrapper eui-card').contains('Legal Act'),
        coverPageLink: () => cy.get('.eui-tab-content-wrapper eui-card').contains('Cover Page'),
        expMemoLink: () => cy.get('.eui-tab-content-wrapper eui-card').contains('Explanatory Memorandum'),
        financialStatementLink: () => cy.get('.eui-tab-content-wrapper eui-card').contains('Legislative Financial and Digital Statement'),
        annexesSection: () => cy.get('div.eui-u-flex-grow > div > strong').contains('Annexes'),
        // proposalDetailsTab: () => this.elements.tabItem().contains('Details'),
        activeTab: () => cy.get('[class*="tab"][class*="active"]', { timeout: 15000 }),
        // tabItem: () => cy.get('[class*="tab"]', { timeout: 10000 }),
        draftsTab: () => cy.contains('[class*="tab"]', 'Drafts'),
        detailsTab: () => cy.contains('[class*="tab"]', 'Details'),
        milestoneTab: () => cy.contains('[class*="tab"]', 'Milestones'),
        collaboratorsTab: () => cy.contains('[class*="tab"]', 'Collaborators'),
        AddBtnAnnex: () => cy.xpath("//div/*[text()='Annexes']//ancestor::div[contains(@class,'eui-u-flex')]//button//span[text()=' Add ']"),
        reOrderBtn:()=> cy.xpath("//div/*[text()='Annexes']//ancestor::div[contains(@class,'eui-u-flex')]//button/span[text()=' Reorder ']"),
        addFinancialStatementBtn: () => cy.xpath("//div/*[text()='Legislative Financial and Digital Statement']//ancestor::div[contains(@class,'eui-u-flex')]//button//span[text()=' Add ']"),
        deleteFinancialStatementBtn: () => cy.xpath("//*[text()='Legislative Financial and Digital Statement']//ancestor::div[contains(@class,'eui-u-flex')]//button//span[text()=' Delete ']"),
        noAnnexPresent: () => cy.contains("There is no annex to this document"),
        annexCount: () => cy.get('eui-card .eui-card-content table tbody tr'),
        changeTitleBtn: () => cy.xpath("//button[text()='Change title']"),
        deleteBtnFromActionMenu: () => cy.xpath("//button[text()='Delete']"),
        chipContentContainer: () => cy.get('div.eui-chip__content-container'),
        rowLabel: () => cy.get('.row label'),
        templateLabelValue: () => this.elements.rowLabel().contains('Template').closest('div').next('div'),
        languageLabelValue: () => this.elements.rowLabel().contains('Language').closest('div').next('div'),
        confidentialityLevelLabelValue: () => this.elements.rowLabel().contains('Confidentiality Level').closest('div').next('div'),
        eeARelevanceCheckBoxValue: () => this.elements.rowLabel().contains('EEA Relevance').prev('input'),
        favouriteIcon: () => this.elements.appProposalHeader().find("eui-icon-svg svg[class*='eui-bookmark']"),
        }

    clickCloseBtn(){
        this.elements.closeBtn().click();
    }

    clickLegalActLink(){
        this.elements.legalActLink().click();
    }

    clickOnActionButton(){
        this.elements.actionBtn().click();
    }

    clickDownloadButton(){
        this.elements.downloadBtn().click();
        cy.wait(5000);
    }

    clickOnDeleteButton(){
        this.elements.deleteBtn().click();
    }

    clickCoverPageLink(){
        this.elements.coverPageLink().click();
    }

    clickAddAnnexBtn(){
        this.elements.AddBtnAnnex().click().wait(500);
    }

    clickReorderButton(){
        this.elements.reOrderBtn().click();
    }

    clickNthAnnex(annexNumber){
        this.elements.annexCount().eq(annexNumber-1).find('a').click();
    }

    clickActionsMenuOfAnnex(annexNumber){
        this.elements.annexCount().eq(annexNumber-1).find("button[aria-label='Annex Actions']").find("*[icon='eui-ellipsis-vertical']").scrollIntoView().click();
    }

    clickChangeTitleBtn(){
        this.elements.changeTitleBtn().click();
    }

    getTitleElementOfAnnex(annexNumber){
        return this.elements.annexCount().eq(annexNumber-1).find('a strong');
    }
    
    clickDeleteBtnFromActionMenu(){
        this.elements.deleteBtnFromActionMenu().scrollIntoView().click();
    }

    clickMilestonesTab(){
        this.elements.milestoneTab().click();
    }

    clickDraftsTab(){
        this.elements.draftsTab().click();
    }

    clickExpMemoLink() {
        this.elements.expMemoLink().click();
    }

    clickAddFinancialStatementBtn() {
        this.elements.addFinancialStatementBtn().click();
    }

    clickDeleteFinancialStatementBtn() {
        this.elements.deleteFinancialStatementBtn().click();
    }

    clickFinancialStatementLink() {
        this.elements.financialStatementLink().click();
    }

    checkLabel(label) {
        return cy.contains(label);
    }

    getChipContentContainerElement(chipContentContainerNumber) {
        return this.elements.chipContentContainer().eq(chipContentContainerNumber-1);
    }

    clickCollaboratorsTab() {
        this.elements.collaboratorsTab().click();
    }

    clickDetailsTab() {
        cy.wait(2000);
        this.elements.detailsTab().click();
    }

    clickFavouriteIcon() {
        this.elements.favouriteIcon().click({force:true});
    }
}
export default new actViewerPage();
import '@cypress/xpath';