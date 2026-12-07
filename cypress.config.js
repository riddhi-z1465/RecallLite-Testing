
const { defineConfig } = require("cypress");

module.exports = defineConfig({

  e2e: {
    baseUrl: "https://recalllite.vercel.app",

    viewportWidth: 1366,
    viewportHeight: 768,

    defaultCommandTimeout: 15000,

    video: true,

    screenshotOnRunFailure: true
  }

});
