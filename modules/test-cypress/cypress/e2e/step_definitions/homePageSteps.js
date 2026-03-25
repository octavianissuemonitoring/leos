import { When, Then } from "@badeball/cypress-cucumber-preprocessor";
import homePage from "../pages/homePage";

Then('user is on home page', () => {
    cy.wait(1000);
    homePage.elements.euiLabel().should('have.text', 'The online collaboration tool for drafting legislation');
})

When('click on view all acts button', () => {
    homePage.clickViewAllActs();
})

When(/^click on support button$/, function () {
    homePage.clickSupportBtn();
});

Then(/^below options are displayed in support menu$/, function (datatable) {
    const actualElementList = [];
    datatable.hashes().forEach((element) => {
        actualElementList.push(element.optionList);
    });
    homePage.elements.supportOptions()
        .then(($els) => {
            return (
                Cypress.$.makeArray($els)
                    .map((el) => el.innerText)
            )
        })
        .should('deep.equal', actualElementList)
});

When(/^click on notification icon$/, function () {
    homePage.clickNotificationIcon();
});

When(/^click on language icon$/, function () {
    homePage.clickLanguageIcon();
});

Then(/^below buttons are displayed under language icon$/, function (datatable) {
    const actualElementList = [];
    datatable.hashes().forEach((element) => {
        actualElementList.push(element.ButtonName);
    });
    homePage.elements.languageOptions()
        .then(($els) => {
            return (
                Cypress.$.makeArray($els)
                    .map((el) => el.innerText)
            )
        })
        .should('deep.equal', actualElementList)
});

When(/^provide "([^"]*)" keyword in search for an act input box$/, function (keyword) {
    homePage.searchInput(keyword)
});

When(/^click search button present beside of search for an act input box$/, function () {
    homePage.clickSearchBtn();
});

Then(/^search card container is displayed$/, function () {
    homePage.elements.searchCardContainer().should('be.visible');

});

When(/^click on proposal (\d+) in search card container$/, function (proposalIndex) {
    homePage.clickProposalInSearchCardContainer(proposalIndex);
});

Then(/^total search results is displayed$/, function () {
    homePage.elements.totalSearchResults().should('be.visible');
});

Then(/^my latest activity table is displayed$/, function () {
    homePage.elements.myLatestActivityItemHomeCard().should('be.visible');
});

Then(/^name of the proposal in row (\d+) of my latest activity table contains "([^"]*)"$/, function (rowIndex, proposalName) {
    homePage.getProposalFromMyLatestActivityTable(rowIndex).should('include.text', proposalName);
});

When(/^click on proposal (\d+) in my latest activity table$/, function (rowIndex) {
    homePage.clickProposalFromMyLatestActivityTable(rowIndex);
});

Then(/^my favourites table is displayed$/, function () {
    homePage.elements.myFavouritesItemHomeCard().should('be.visible');
});

Then(/^name of the proposal in row (\d+) of my favourites table contains "([^"]*)"$/, function (rowIndex, proposalName) {
    homePage.getProposalFromMyLatestFavouritesTable(rowIndex).should('include.text', proposalName);
});

When(/^click on proposal (\d+) in my favourites table$/, function (rowIndex) {
    homePage.clickProposalFromMyFavouritesTable(rowIndex);
});

Then('administration tab is visible in home page', () => {
    homePage.elements.AdministrationBtn().should('be.visible');
});

When('click on administration tab', () => {
    homePage.elements.AdministrationBtn().click();
});

Then('below options are displayed in administration tab dropdown', (dataTable) => {

    const expectedText = dataTable.raw()[1][0].trim().toLowerCase();

    homePage.elements.ManageEdiTCatalog()
        .invoke('text')
        .then(text => {
            expect(text.trim().toLowerCase()).to.eq(expectedText);
        });
});

When ('click on manage edit catalog option in administration tab dropdown', () => {
    homePage.elements.ManageEdiTCatalog().click();
});

Then ('user should see  {string} page', (headerName) => {
    homePage.elements.pageHeaderTitle().should('have.text', pageName);
})