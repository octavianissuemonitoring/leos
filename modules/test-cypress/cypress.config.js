const cucumber = require('cypress-cucumber-preprocessor').default;
// const { rmdir, readdirSync } = require('fs');
const decompress = require('decompress');
const { defineConfig } = require("cypress");
const unzip = ({ path, file }) => decompress(path + '/' + file, path);
var path = require('path');
var fs = require('fs');

module.exports = {
  unzip,
}

module.exports = defineConfig({
  defaultCommandTimeout: 15000,
  viewportHeight: 720,
  viewportWidth: 1280,
  video: false,
  e2e: {
    setupNodeEvents(on, config) {
      // implement node event listeners here
      on('file:preprocessor', cucumber());
      on('task', {
        deleteFolder(folderName) {
          if (!fs.existsSync(folderName)) {
            fs.mkdirSync(folderName);
          }
          return new Promise((resolve, reject) => {
            fs.rmdir(folderName, { maxRetries: 10, recursive: true }, (err) => {
              if (err) {
                console.error(err)
                return reject(err)
              }
              resolve(null)
            })
          })
        },
      });
      on('task', {
        'unzipping': unzip
      });
      on('task', {
        getFiles: ({ downloadspath, extension }) => {
          var files = fs.readdirSync(downloadspath);
          var result = [];
          files.forEach(
            function (file) {
              var newbase = path.join(downloadspath, file);
              if (!fs.statSync(newbase).isDirectory()) {
                if (file.substr(-1 * (extension.length + 1)) == '.' + extension) {
                  result.push(file);
                }
              }
              // else {
              //   result = getFiles({ downloadspath: newbase, extension: extension });
              // }
            }
          )
          return result;
        }
      })
    },
    experimentalStudio: true,
    specPattern: "cypress/e2e/**/*.feature",
    watchForFileChanges: false
  },
  env: {
    "localDraftingUrl": "localhost:8080/leos-pilot/ui",
    "devDraftingUrl": "intragate.development.ec.europa.eu/decide-drafting/ui/"
  }
});