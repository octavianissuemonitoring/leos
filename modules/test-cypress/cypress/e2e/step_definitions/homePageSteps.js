import { When, Then } from "@badeball/cypress-cucumber-preprocessor";
import homePage from "../pages/homePage";
import tableOfContent from "../pages/tableOfContent";
import importOfficeJournalWindow from "../pages/importOfficeJournalWindow";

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
    homePage.clickManageEdiTCatalog()
});


Then ('user should see My dg catalog in home page', () => {
    homePage.elements.pageHeader().should('have.text', 'My dg catalog');
})

Then ('user should see {string} in home page',(headername) => {
    homePage.elements.euCardContentHeader().should('have.text',headername)
});



Then('user can see the following templates in manage edit catalog', function(datatable) {

    const expectedList = datatable.raw().flat()
        .map(name => name.replace(/\s+/g, ' ').trim())
        .filter(name => name.startsWith("SJ"));

    homePage.elements.templateList()
        .then($els => {
            const actualList = Cypress.$.makeArray($els)
                .map(el => el.innerText.replace(/\s+/g, ' ').trim())
                .filter(name => name.startsWith("SJ"));

            expect(actualList).to.deep.equal(expectedList);
        });

});

When(`click on three vertical dots for the element contains text {string} in manage edit catalog`, (ngContent) => {
    homePage.clickThreeDotsOfmanageEditCatalog(ngContent)
});

Then(`user should see the following options in dropdown`, (datatable) => {
    const expectedOptions = datatable.hashes().map(row => row.options);

    homePage.elements.euCardContentDropdown()
        .should('have.length', expectedOptions.length)
        .each(($el, index) => {
            cy.wrap($el).should('contain.text', expectedOptions[index]);
        });
});

When('click on option "Edit template" in dropdown', () => {
    homePage.clickEditTemplateOptionInDropdown();
});


