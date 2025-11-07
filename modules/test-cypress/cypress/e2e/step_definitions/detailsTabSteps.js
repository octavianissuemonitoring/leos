import {When} from "@badeball/cypress-cucumber-preprocessor";
import detailsTabPage from "../pages/detailsTabPage";


When(/^tick eea relevance$/, function () {
    detailsTabPage.clickEEARelevance();
});

When('click save button of detailsTabPage', () => {
    detailsTabPage.clickSaveBtn();
})



/*When(/^tick Authentic Language$/, function () {
    detailsTabPage.clickauthenticLanguage();

});*/

