/// <reference types="cypress" />

// Part B - Task 1: Form test case
// Fills the checkout "Your Information" form and asserts the confirmation.

describe("Form test (saucedemo checkout)", () => {
  beforeEach(() => {
    cy.login();
  });

  it("Form Test 1: completing the checkout form confirms the order", () => {
    // Add an item and go to the cart
    cy.addFirstItemToCart();
    cy.get(".shopping_cart_link").click();
    cy.url().should("include", "/cart.html");

    // Start checkout -> fill the form
    cy.get('[data-test="checkout"]').click();
    cy.url().should("include", "/checkout-step-one.html");

    cy.get('[data-test="firstName"]').type("Ali");
    cy.get('[data-test="lastName"]').type("Khan");
    cy.get('[data-test="postalCode"]').type("54000");
    cy.get('[data-test="continue"]').click();

    // Overview page, then finish
    cy.url().should("include", "/checkout-step-two.html");
    cy.get(".title").should("have.text", "Checkout: Overview");
    cy.get('[data-test="finish"]').click();

    // Assert the success confirmation
    cy.url().should("include", "/checkout-complete.html");
    cy.get(".complete-header")
      .should("be.visible")
      .and("have.text", "Thank you for your order!");
  });
});
