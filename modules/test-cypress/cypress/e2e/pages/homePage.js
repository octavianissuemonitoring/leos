class homePage {
    elements = {
        //createProposalBtn: () => cy.contains('Create act'),
        //uploadBtn: () => cy.contains('Upload act'),
        //searchFilterInputBtn: () => cy.get("input[placeholder='Search for a proposal']"),
        euiLabel: () => cy.get("eui-label.hero-text"),
        viewAllActs: () => cy.contains("View all acts"),
        supportBtn: () => cy.get('.eui-button').contains('Support'),
        supportOptions: () => cy.get('div.eui-dropdown__panel-container a'),
        notificationIcon: () => cy.get("button[aria-label='Notifications']"),
        languageIcon: () => cy.get('button.eui-language-selector-button'),
        languageOptions: () => cy.get('.eui-language-selector-menu-language-item .eui-dropdown-item__content-text'),
        searchInput: () => cy.get('#searchInput'),
        searchBtn: () => cy.get('button.input-container'),
        searchCardContainer: () => cy.get('app-proposal-home-card.search-card-container'),
        proposalLinksInSearchCardContainer: () => this.elements.searchCardContainer().find('.proposals-list-container app-proposal-item-home-card a'),
        totalSearchResults: () => cy.get('div.search-total-results'),
        myLatestActivityHomeCard: () => cy.get("app-proposal-home-card[labelkey='page.home.my-latest-activity']"),
        myLatestActivityItemHomeCard: () => this.elements.myLatestActivityHomeCard().find('app-proposal-item-home-card'),
        myFavouritesHomeCard: () => cy.get("app-proposal-home-card[labelkey='page.home.my-favourites']"),
        myFavouritesItemHomeCard: () => this.elements.myFavouritesHomeCard().find('app-proposal-item-home-card'),
        AdministrationBtn: () => cy.get('.eui-button').contains('Administration'),
        ManageEdiTCatalog: () => cy.get('eui-dropdown-content a').contains('Manage EdiT catalog'),
    }

/*    clickCreateProposalBtn() {
        this.elements.createProposalBtn().click();
    }

    clickUploadBtn() {
        this.elements.uploadBtn().click();
    }*/

    clickViewAllActs(){
        this.elements.viewAllActs().click();
    }

    clickSupportBtn(){
        this.elements.supportBtn().click();
    }

    clickNotificationIcon(){
        this.elements.notificationIcon().click();
    }

    clickLanguageIcon() {
        this.elements.languageIcon().click();
    }

    searchInput(keyword) {
        this.elements.searchInput().click().type(keyword, {force: true});
    }

    clickSearchBtn() {
        this.elements.searchBtn().click();
    }

    clickProposalInSearchCardContainer(proposalIndex) {
        this.elements.proposalLinksInSearchCardContainer().eq(proposalIndex-1).click();
    }

    getProposalFromMyLatestActivityTable(rowIndex) {
        return this.elements.myLatestActivityItemHomeCard().eq(rowIndex-1).find('eui-card-header-title a');
    }

    clickProposalFromMyLatestActivityTable(rowIndex) {
        this.getProposalFromMyLatestActivityTable(rowIndex).click();
    }

    getProposalFromMyLatestFavouritesTable(rowIndex) {
        return this.elements.myFavouritesItemHomeCard().eq(rowIndex-1).find('eui-card-header-title a');
    }

    clickProposalFromMyFavouritesTable(rowIndex) {
        this.getProposalFromMyLatestFavouritesTable(rowIndex).click();
    }

    clickManageEdiTCatalog(){
        this.elements.ManageEdiTCatalog().click();
    }
}
export default new homePage();