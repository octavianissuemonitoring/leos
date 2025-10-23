class detailsTabPage {
    elements = {
        rowLabel: () => cy.get('.row label'),
        eeARelevanceCheckBox: () => this.elements.rowLabel().contains('EEA Relevance').prev('input')

    }

    clickEEARelevance(){
        this.elements.eeARelevanceCheckBox().click();

    /*clickAuthenticLanguage() : void {
        this.elements.click*/

        }
    // }
}
