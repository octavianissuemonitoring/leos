import {Then, When} from "@badeball/cypress-cucumber-preprocessor";
import detailsTabPage from "../pages/detailsTabPage";
import coverPage from "../pages/coverPage";
import legalActPage from "../pages/legalActPage";


When(/^tick eea relevance$/, function () {
    detailsTabPage.clickEEARelevance();
});

When(/^untick eea relevance$/, function () {
    detailsTabPage.elements.eeARelevanceCheckBox().then($checkbox => {
        if ($checkbox.is(':checked')) {
            detailsTabPage.clickEEARelevance();
        }
    });
});


When('click save button of detailsTabPage', () => {
    detailsTabPage.clickSaveBtn();
});

Then(/^text of eeaRelevance$/, function (text) {
    detailsTabPage.elements.eeaRelevanceContainer().should("have.text", text);
});

When(/^tick authentic language$/, function () {
    detailsTabPage.clickauthenticLanguage();
});

Then(/^text of authentic language is "([^"]*)"$/, function (expectedText) {
    detailsTabPage.elements.authenticLanguageTooltip().should('contain.text', expectedText);
});

When(/^tick all lang$/, function () {
    detailsTabPage.checkAllLang();
});

Then(/^language "([^"]*)" should be checked$/, function (lang) {
    detailsTabPage.elements.languageCheckbox(lang).should('be.visible').and('be.checked');
});
Then(/^text of authentic language container of cover page is "\(Only the French texts are authentic\)"$/, function () {
    coverPage.elements.authenticLangContainer().should("have.text", "(Only the French texts are authentic)");
});

Then(/^text of authentic language container of legal act page is "\(Only the French texts are authentic\)"$/, function () {
    legalActPage.elements.authenticLangContainer().should("have.text", "(Only the French texts are authentic)");
});


When(/^Untick authentic language$/, function () {

    detailsTabPage.elements.authenticLanguageCheckBox().then($checkbox => {
        if ($checkbox.is(':checked')) {
            detailsTabPage.clickauthenticLanguage();
        }
});

});