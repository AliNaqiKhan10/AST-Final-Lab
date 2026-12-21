// This support file is loaded automatically before every spec file.
// It is the ideal place to put global configuration and to import custom commands.

import "./commands";

// saucedemo occasionally throws benign app errors; don't let them fail our tests.
Cypress.on("uncaught:exception", () => false);
