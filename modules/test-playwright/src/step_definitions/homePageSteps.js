const {Then, When, Given} = require("@cucumber/cucumber");
const { expect } = require('@playwright/test');

Then(/^user is on home page$/, async function () {
    await expect(this.page.getByText('The online collaboration tool for drafting legislation1')).toBeVisible();
});

// Then(/^upload act button is not present$/, function () {
//
// });
//
// When(/^click on view all acts button$/, function () {
//
// });
Given(/^navigate to leos application$/, async function () {
    await this.page.goto("http://jane:demo@localhost:8081/leos-pilot/ui");
});