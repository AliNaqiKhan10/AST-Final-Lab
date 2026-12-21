/// <reference types="cypress" />

// Part B - Task 1: Login test cases
// Each test uses cy.visit(), cy.get() and cy.should() at minimum.

describe("Login tests (saucedemo)", () => {
  beforeEach(() => {
    // Task 2 requirement: use beforeEach to avoid repeating cy.visit() in each test
    cy.visit("/");
  });

  it("Login Test 1: valid credentials land on the inventory page", () => {
    cy.get('[data-test="username"]').type("standard_user");
    cy.get('[data-test="password"]').type("secret_sauce");
    cy.get('[data-test="login-button"]').click();

    // Assert the user reached the products/dashboard page
    cy.url().should("include", "/inventory.html");
    cy.get(".title").should("be.visible").and("have.text", "Products");
  });

  it("Login Test 2: an incorrect password shows an error message", () => {
    cy.get('[data-test="username"]').type("standard_user");
    cy.get('[data-test="password"]').type("wrong_password");
    cy.get('[data-test="login-button"]').click();

    cy.get('[data-test="error"]')
      .should("be.visible")
      .and("contain.text", "Username and password do not match");
    // We must NOT have navigated away from the login page
    cy.url().should("not.include", "/inventory.html");
  });

  it("Login Test 3: empty fields show a validation message", () => {
    // Leave both fields empty and click login
    cy.get('[data-test="login-button"]').click();

    cy.get('[data-test="error"]')
      .should("be.visible")
      .and("contain.text", "Username is required");
  });
});
