const { Before, After, Status} = require('@cucumber/cucumber');
const { chromium, firefox} = require('playwright');

Before(async function () {
    await new Promise(resolve => setTimeout(resolve, 1000));
    const browserType = process.env.BROWSER || 'chromium';
    if (browserType === 'firefox') {
        this.browser = await firefox.launch({ headless: false, args: ['--start-maximized']});
    } else if (browserType === 'edge') {
        this.browser = await chromium.launch({ channel: 'msedge', headless: false, args: ['--start-maximized']});
    } else if (browserType === 'chrome') {
        this.browser = await chromium.launch({ channel: 'chrome', headless: false, args: ['--start-maximized']});
    } else {
        this.browser = await chromium.launch({ headless: false, args: ['--start-maximized']});
    }
    this.context = await this.browser.newContext({
        ignoreHTTPSErrors: true,
        javaScriptEnabled: true,
        viewport: null,
        storageState: undefined});
    this.page = await this.context.newPage();
    // this.page.setDefaultTimeout(30000);
    // this.page.setDefaultNavigationTimeout(30000);
});

// After(async function (scenario) {
//     if (scenario.result?.status === Status.FAILED &&
//         this.page &&
//         !this.page.isClosed()) {
//         const screenshot = await this.page.screenshot({
//             path: `reports/allure-results/screenshots/${scenario.pickle.name}.png`,
//             type: 'png'
//         });
//         await this.attach(screenshot, 'image/png');
//     }
//     // Close AFTER screenshot
//     await this.browser?.close();
// });

After(async function (scenario) {
    try {
        if (scenario.result?.status === Status.FAILED &&
            this.page &&
            !this.page.isClosed()) {

            const safeName = scenario.pickle.name
                .replace(/[^a-z0-9]/gi, '_')
                .toLowerCase();

            const screenshot = await this.page.screenshot({
                path: `reports/allure-results/screenshots/${safeName}.png`
            });

            await this.attach(screenshot, 'image/png');
        }
    } catch (e) {
        console.error('After hook error:', e);
    } finally {
        await this.browser?.close();
    }
});