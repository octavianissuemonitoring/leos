import { When, Then } from "@badeball/cypress-cucumber-preprocessor";
import repositoryBrowserPage from "../pages/repositoryBrowserPage";
import headerPage from "../pages/headerPage";

Then('user is on repository browser page', () => {
    headerPage.getCurrentPageName().should("have.text", "Workspace");
})

When('click on Create act button', () => {
    repositoryBrowserPage.clickCreateProposalBtn();
})

When(`click on upload button`, () => {
    repositoryBrowserPage.clickUploadBtn();
});

When('click on act {int}', (proposalIndex) => {
    repositoryBrowserPage.clickOnNthProposal(proposalIndex);
});

When(`upload act button is not present`, () => {
    repositoryBrowserPage.elements.uploadBtn().should('not.exist');
});

Then('name of act {int} contains {string}', (proposalIndex, name) => {
    repositoryBrowserPage.getNameOfProposal(proposalIndex).should('include.text', name);
});

Then('contribution status of act {int} contains {string}', (proposalIndex, status) => {
    repositoryBrowserPage.getRightContentOfProposal(proposalIndex).should('include.text', status)
});

Then ('label container {int} of act {int} header contains {string}', (containerNumber, proposalIndex, headerValue) => {
    repositoryBrowserPage.getLabelContainerNumberOfAct(proposalIndex, containerNumber)
        .should('have.text',headerValue);
});