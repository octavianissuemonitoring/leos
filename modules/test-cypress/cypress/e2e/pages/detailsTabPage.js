class detailsTabPage {
    elements = {
        rowLabel: () => cy.get('.row label'),
        eeARelevanceCheckBox: () => this.elements.rowLabel().contains('EEA Relevance').prev('input'),
        appProposalDetails: () => cy.get('app-proposal-details'),
        saveBtn: () => this.elements.appProposalDetails().find('button').contains('Save'),
        resetBtn: () => this.elements.appProposalDetails().find('button').contains('Reset'),


        authenticLanguageCheckBox: () => this.elements.rowLabel().contains('Authentic Language').prev('input'),
        authenticLanguageTooltip: () => cy.get('.tooltip.ng-star-inserted'),


        allLangCheckBox: () => cy.get('input[id="all_lang"]'),
        languageCheckbox: (lang) => cy.get('#FR').check(),
        // languageCheckbox: (lang) => cy.get(`input[value="${lang}"]`)
        // authenticLangContainer: () => cy.get('#cmhxijwpg0005w916ewtjs2gh'),

    }

    clickEEARelevance() {
        this.elements.eeARelevanceCheckBox().click();
    }


    clickSaveBtn() {
        this.elements.saveBtn().click();
    }

    clickauthenticLanguage() {
        this.elements.authenticLanguageCheckBox().click();
    }

    checkAllLang() {
        this.elements.allLangCheckBox().click();
    }


}

export default new detailsTabPage();
