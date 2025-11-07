import {checkContentResult} from "../util/expectDataTable";

class detailsTabPage {
    elements = {
        rowLabel: () => cy.get('.row label'),
        eeARelevanceCheckBox: () => this.elements.rowLabel().contains('EEA Relevance').prev('input'),
        appProposalDetails: () => cy.get('app-proposal-details'),
        saveBtn: () => this.elements.appProposalDetails().find('button').contains('Save'),
        resetBtn: () => this.elements.appProposalDetails().find('button').contains('Reset')
        //saveBtn: () => cy.get('app-proposal-details .eui-button--primary').first(),
        // saveBtn: () => cy.get(`button[class=`eui-button eui-button--primary'] span[class='eui-button__container']),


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
