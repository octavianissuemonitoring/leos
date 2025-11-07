import {When} from "@badeball/cypress-cucumber-preprocessor";
import detailsTabPage from "../pages/detailsTabPage";
import ckEditorWindow from "../pages/ckEditorWindow";
import createActPage from "../pages/createActPage";

const {Given} = require("@cucumber/cucumber");

When(/^tick eea relevance$/, function () {
    detailsTabPage.clickEEARelevance();
});

When('click save button of detailsTabPage', () => {
    detailsTabPage.clickSaveBtn();
})



/*When(/^tick Authentic Language$/, function () {
    detailsTabPage.clickauthenticLanguage();

});*/

