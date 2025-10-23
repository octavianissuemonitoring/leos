import {When} from "@badeball/cypress-cucumber-preprocessor";
import detailsTabPage from "../pages/detailsTabPage";

When(/^tick eea relevance$/, function () {
    detailsTabPage.clickEEARelevance();
});

/*When(/^tick Authentic Language$/, function () {
    // detailsTabPage.clickAuthenticLanguage = function () {
    detailsTabPage.clickAuthenticLanguage();

});*/
