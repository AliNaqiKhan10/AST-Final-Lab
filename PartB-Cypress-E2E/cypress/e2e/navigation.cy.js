/// <reference types="cypress" />

// Part B - Task 1: Navigation test cases

describe("Navigation tests (saucedemo)", () => {
  beforeEach(() => {
    // Log in before each navigation test using the custom command
    cy.login();
    cy.url().should("include", "/inventory.html");
  });

  it("Navigation Test 1: opening a product shows its detail page", () => {
    // Click a product name (a navigation link within the app)
    cy.get(".inventory_item_name").first().click();

    cy.url().should("include", "/inventory-item.html");
    cy.get(".inventory_details_name").should("be.visible");
    cy.get('[data-test="back-to-products"]').should("be.visible");
  });

  it("Navigation Test 2: visiting cart then back to products shows the right heading on each", () => {
    // Page 1: the cart
    cy.get(".shopping_cart_link").click();
    cy.url().should("include", "/cart.html");
    cy.get(".title").should("have.text", "Your Cart");

    // Page 2: back to the inventory
    cy.get('[data-test="continue-shopping"]').click();
    cy.url().should("include", "/inventory.html");
    cy.get(".title").should("have.text", "Products");
  });
});
