const { Before, After } = require('@cucumber/cucumber');
const { chromium } = require('playwright');

Before(async function () {
    this.browser = await chromium.launch({ headless: false, args: ['--start-maximized']});
    this.context = await this.browser.newContext({
        ignoreHTTPSErrors: true,
        javaScriptEnabled: true,
        viewport: null,
        storageState: undefined});
    this.page = await this.context.newPage();
    this.page.setDefaultTimeout(15000);
    this.page.setDefaultNavigationTimeout(30000);
});

After(async function () {
    if (this.browser) {
        await this.browser.close();
    }
});