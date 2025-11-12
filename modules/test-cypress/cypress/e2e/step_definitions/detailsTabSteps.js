import {Then, When} from "@badeball/cypress-cucumber-preprocessor";
import detailsTabPage from "../pages/detailsTabPage";
import coverPage from "../pages/coverPage";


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



/*When(/^tick Authentic Language$/, function () {
    detailsTabPage.clickauthenticLanguage();

});*/

