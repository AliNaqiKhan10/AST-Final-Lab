package steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.Cart;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Step definitions for the Shopping Cart feature.
 *
 * All business logic lives in {@link shop.Cart}; these steps only drive the cart
 * and make assertions. The cart and any caught error are shared through the
 * injected {@link World} (Task 2G).
 */
public class CartSteps {

    private final World world;

    public CartSteps(World world) {
        this.world = world;
    }

    private Cart cart() {
        return world.cart;
    }

    // ---------------------------------------------------------------- Given / When: building the cart

    @Given("an empty cart")
    public void an_empty_cart() {
        world.cart = new Cart();
        world.lastError = null;
    }

    @When("the customer adds {int} {string}")
    public void the_customer_adds(int quantity, String item) {
        cart().add(item, quantity);
    }

    @When("the customer removes {string}")
    public void the_customer_removes(String item) {
        cart().remove(item);
    }

    @When("the customer applies the code {code}")
    public void the_customer_applies_the_code(String code) {
        cart().applyCode(code);
    }

    @When("the customer adds these items:")
    public void the_customer_adds_these_items(DataTable table) {
        List<Map<String, String>> rows = table.asMaps();
        for (Map<String, String> row : rows) {
            cart().add(row.get("item"), Integer.parseInt(row.get("quantity")));
        }
    }

    @When("the customer has {int} pens, {int} notebooks, {int} backpacks and {int} headphones")
    public void the_customer_has(int pens, int notebooks, int backpacks, int headphones) {
        if (pens > 0)       cart().add("Pen", pens);
        if (notebooks > 0)  cart().add("Notebook", notebooks);
        if (backpacks > 0)  cart().add("Backpack", backpacks);
        if (headphones > 0) cart().add("Headphones", headphones);
    }

    // ---------------------------------------------------------------- When: actions expected to fail

    @When("the customer tries to add {int} {string}")
    public void the_customer_tries_to_add(int quantity, String item) {
        try {
            cart().add(item, quantity);
        } catch (RuntimeException e) {
            world.lastError = e;
        }
    }

    @When("the customer tries to apply the code {code}")
    public void the_customer_tries_to_apply_the_code(String code) {
        try {
            cart().applyCode(code);
        } catch (RuntimeException e) {
            world.lastError = e;
        }
    }

    @When("attempts the discount code {code}")
    public void attempts_the_discount_code(String code) {
        if ("none".equalsIgnoreCase(code)) {
            return; // no code applied
        }
        try {
            cart().applyCode(code);
        } catch (RuntimeException e) {
            world.lastError = e;
        }
    }

    // ---------------------------------------------------------------- Then: cart contents

    @Then("the cart should contain {int} {string}")
    public void the_cart_should_contain(int quantity, String item) {
        assertEquals(quantity, cart().quantityOf(item),
                "Unexpected quantity of " + item);
    }

    @Then("the cart should not contain {string}")
    public void the_cart_should_not_contain(String item) {
        assertFalse(cart().contains(item), item + " should not be in the cart");
    }

    @Then("the cart should be empty")
    public void the_cart_should_be_empty() {
        assertTrue(cart().isEmpty(), "Cart was expected to be empty");
    }

    // ---------------------------------------------------------------- Then: money (uses {money})

    @Then("the subtotal should be {money}")
    public void the_subtotal_should_be(int expectedCents) {
        assertEquals(expectedCents, cart().subtotalCents(),
                "Subtotal mismatch");
    }

    @Then("the discounted subtotal should be {money}")
    public void the_discounted_subtotal_should_be(int expectedCents) {
        assertEquals(expectedCents, cart().discountedSubtotalCents(),
                "Discounted subtotal mismatch");
    }

    @Then("the shipping cost should be {money}")
    public void the_shipping_cost_should_be(int expectedCents) {
        assertEquals(expectedCents, cart().shippingCents(),
                "Shipping cost mismatch");
    }

    @Then("the cart total should be {money}")
    public void the_cart_total_should_be(int expectedCents) {
        assertEquals(expectedCents, cart().totalCents(),
                "Total mismatch");
    }

    // ---------------------------------------------------------------- Then: errors / outline outcome

    @Then("the operation should be rejected with {string}")
    public void the_operation_should_be_rejected_with(String expectedMessage) {
        assertNotNull(world.lastError, "Expected an error but none was raised");
        assertEquals(expectedMessage, world.lastError.getMessage());
    }

    @Then("the outcome should be {string}")
    public void the_outcome_should_be(String expectedOutcome) {
        if (world.lastError != null) {
            assertEquals(expectedOutcome, world.lastError.getMessage());
        } else {
            assertEquals(expectedOutcome, cart().totalFormatted());
        }
    }
}
