const {Then, When, Given} = require("@cucumber/cucumber");
const {expect} = require("../../src/support/timeout.js");

Then(/^user is on home page$/, async function () {
    await expect(this.page.getByText('The online collaboration tool for drafting legislation')).toBeVisible();
});

// Then(/^upload act button is not present$/, function () {
//
// });
//
// When(/^click on view all acts button$/, function () {
//
// });