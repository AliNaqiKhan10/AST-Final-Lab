/// <reference types="cypress" />

// Part B - Task 2: Assertions, Aliases & Custom Commands
// Uses the custom cy.login() command and a beforeEach hook so cy.visit()/login
// is not repeated inside every test.

describe("Task 2 - assertions, aliases and custom commands", () => {
  beforeEach(() => {
    // Custom command + beforeEach hook requirement
    cy.login();
    cy.url().should("include", "/inventory.html");
  });

  // ---- Assertion Practice: three different assertion types, three elements ----

  it("Assertion type 1 - be.visible (header logo)", () => {
    cy.get(".app_logo").should("be.visible");
  });

  it("Assertion type 2 - have.text (page title)", () => {
    cy.get(".title").should("have.text", "Products");
  });

  it("Assertion type 3 - have.attr (product image has a src)", () => {
    cy.get(".inventory_item_img img").first().should("have.attr", "src");
  });

  // ---- Negative Assertion ----

  it("Negative assertion - no error message exists on a successful page", () => {
    cy.get('[data-test="error"]').should("not.exist");
  });

  // ---- Alias Practice ----

  it("Alias practice - save an element and reuse it", () => {
    cy.get(".title").as("pageTitle");
    cy.get("@pageTitle").should("be.visible");
    cy.get("@pageTitle").should("have.text", "Products");
  });

  // ---- Using cy.contains() (bonus) + cy.screenshot() (bonus) ----

  it("Finds an element by its text and captures a screenshot", () => {
    cy.contains(".inventory_item_name", "Sauce Labs Backpack").should("be.visible");
    cy.screenshot("inventory-page");
  });
});
