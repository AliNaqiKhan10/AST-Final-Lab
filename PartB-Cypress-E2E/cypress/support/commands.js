// ***********************************************
// Custom Cypress commands (Part B - Task 2)
// ***********************************************

/**
 * login - fills the username and password fields and submits the login form.
 * Used instead of repeating these three steps in every test.
 *
 * @example cy.login()                              // standard valid user
 * @example cy.login('locked_out_user', 'secret_sauce')
 */
Cypress.Commands.add("login", (username = "standard_user", password = "secret_sauce") => {
  cy.visit("/");
  cy.get('[data-test="username"]').clear().type(username);
  cy.get('[data-test="password"]').clear().type(password);
  cy.get('[data-test="login-button"]').click();
});

/**
 * addFirstItemToCart - from the inventory page, adds the first product to the cart.
 */
Cypress.Commands.add("addFirstItemToCart", () => {
  cy.get(".inventory_item").first().find("button").click();
});
