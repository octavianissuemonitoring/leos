const {Given} = require("@cucumber/cucumber");
const env = require("../support/resources/config/environments/env");


Given("navigate to leos application with {string}", async function (user) {
    // console.log("Current environment:", env.environment);
    // console.log("Selected browser:", process.env.BROWSER);
    if(env.environment.includes("local")){
        await this.page.goto("http://" + env[user] + ":" + env.password + env.appUrl);
    }
    else{
        await this.page.goto(env.appUrl);
        this.page.locator('#username').should('be.visible');
        await this.page.locator('#username').fill(env[user]);
        await this.page.locator('.btn-primary').click();
        this.page.locator('#password').should('be.visible');
        await this.page.locator('#username').fill(env.password1);
        await this.page.locator('.verif-method-dd-placeholder__icon-container').click();
        await this.page.locator('.verif-method-dd-options #verif-method-dd-PASSWORD').click();
        await this.page.locator('.btn-primary').click();
        await this.page.waitForTimeout(5000);
    }
});