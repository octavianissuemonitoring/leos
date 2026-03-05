module.exports = {
    default: {
        require: ["./src/step_definitions/**/*.js"],
        paths: ["./src/features"],
        format: [
            'progress',
            'json:reports/cucumber-report.json',
            'allure-cucumberjs/reporter'
        ],
        formatOptions: {
            resultsDir: 'reports/allure-results'
        },
        timeout: 20 * 1000,
        publishQuiet: false,
        parallel: 1,
    }
};