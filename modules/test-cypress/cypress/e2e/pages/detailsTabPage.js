

class detailsTabPage {
    elements = {
        rowLabel: () => cy.get('.row label'),
        eeARelevanceCheckBox: () => this.elements.rowLabel().contains('EEA Relevance').prev('input'),
        appProposalDetails: () => cy.get('app-proposal-details'),
        saveBtn: () => this.elements.appProposalDetails().find('button').contains('Save'),
        resetBtn: () => this.elements.appProposalDetails().find('button').contains('Reset'),
        // eeaRelevanceContainer: () => this.elements.coverPage().find("container[name='eeaRelevance']"),
        // eeaRelevanceContainer: () => cy.get("#cmhszxms2000ahm169znt4c0o").should("contain.text", "Text with EEA relevance")


        // authenticLanguage: () => this.elements.rowLabel().contains( 'Authentic Language')


    }

    clickEEARelevance() {
        this.elements.eeARelevanceCheckBox().click();
    }


   /* clickauthenticLanguage() {
        this.elements.authenticLanguage().click();

        }*/
    // }

    clickSaveBtn() {
        this.elements.saveBtn().click();
    }
}

export default new detailsTabPage();
