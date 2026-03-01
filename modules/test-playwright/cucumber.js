module.exports = {
    default: {
        require: ["src/step_definitions/**/*.js"],
        paths: ["src/features/**/*.feature"],
        format: [
            'progress',
            'json:reports/cucumber-report.json'
        ],
        timeout: 20 * 1000,
        publishQuiet: true,
        parallel: 1
    }
};