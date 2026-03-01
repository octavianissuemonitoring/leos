const {Given, When} = require("@cucumber/cucumber");

Given(/^navigate to leos application with "([^"]*)"$/, async function (user) {
    await this.page.goto("http://jane:demo@localhost:8081/leos-pilot/ui");
});