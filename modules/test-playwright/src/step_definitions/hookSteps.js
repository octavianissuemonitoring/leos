const { Before, After, Status} = require('@cucumber/cucumber');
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

After(async function (scenario) {
    if (scenario.result?.status === Status.FAILED &&
        this.page &&
        !this.page.isClosed()) {
        const screenshot = await this.page.screenshot({
            path: `reports/allure-results/screenshots/${scenario.pickle.name}.png`,
            type: 'png'
        });
        await this.attach(screenshot, 'image/png');
    }
    // Close AFTER screenshot
    await this.browser?.close();
});