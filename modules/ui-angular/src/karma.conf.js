// Karma configuration file, see link for more information
// https://karma-runner.github.io/1.0/config/configuration-file.html

module.exports = function (config) {
  config.set({
    basePath: '',
    frameworks: ['jasmine', '@angular-devkit/build-angular'],
    browserDisconnectTimeout: 10000, // default 2000
    browserDisconnectTolerance: 2,
    browserNoActivityTimeout: 60000, // default 30000
    captureTimeout: 120000, // default 60000
    plugins: [
      require('karma-jasmine'),
      require('karma-chrome-launcher'),
      require('karma-jasmine-html-reporter'),
      require('karma-coverage'),
      require('karma-jasmine-order-reporter'),
      require('@angular-devkit/build-angular/plugins/karma')
    ],
    client: {
      jasmine: {
        // you can add configuration options for Jasmine here
        // the possible options are listed at https://jasmine.github.io/api/edge/Configuration.html
        // for example, you can disable the random execution with `random: false`
        // or set a specific seed with `seed: '4321'` it has to be a string.`
      },
      clearContext: false // leave Jasmine Spec Runner output visible in browser
    },
    jasmineHtmlReporter: {
      suppressAll: true // removes the duplicated traces
    },
    coverageReporter: {
      dir: require('path').join(__dirname, './coverage'),
      projectRoot: './src',
      subdir: '.',
      reporters: [{ type: 'html' }, { type: 'lcovonly' }, { type: 'text-summary' }]
    },
    reporters: [
      'progress',
      'jasmine-order', // Output the random seed of the tests run, useful reproduce test conditions on random failures.
      'kjhtml'
    ],
    colors: true,
    logLevel: config.LOG_INFO,
    autoWatch: true,
    browsers: ['Chrome', 'ChromeHeadlessNoSandbox', 'ChromeDebugging'],
    customLaunchers: {
      ChromeFg: {
        base: 'Chrome',
        flags: ['--password-store=basic']
      },
      ChromeHeadlessNoSandbox: {
        base: 'ChromeHeadless',
        flags: [
          '--no-sandbox',
          '--disable-gpu',
          '--disable-dev-shm-usage',
          '--disable-setuid-sandbox',
          '--no-first-run',
          '--no-zygote',
          '--disable-software-rasterizer',
          '--password-store=basic',
          '--remote-debugging-port=9222',
          '--enable-logging',
          '--v=1'
        ]
      },
      ChromeDebugging: {
        base: 'Chrome',
        flags: ['--remote-debugging-port=9333', '--password-store=basic', '--remote-allow-origins=*']
      }
    },
    singleRun: false,
    restartOnFileChange: true
  });
  // Set time zone to make conversions independent from host time zone
  process.env.TZ = 'utc';
};
