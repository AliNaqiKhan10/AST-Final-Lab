package steps;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import shop.Cart;

/**
 * Lifecycle hooks (Task 2D). The World is injected by PicoContainer.
 */
public class Hooks {

    private final World world;

    public Hooks(World world) {
        this.world = world;
    }

    /** Give every scenario a fresh, empty cart. */
    @Before
    public void createFreshCart() {
        world.cart = new Cart();
        world.lastError = null;
    }

    /** Clean up after each scenario. */
    @After
    public void cleanUp() {
        world.cart = null;
        world.lastError = null;
    }

    /** When a step fails, attach diagnostic information using the Scenario object. */
    @AfterStep
    public void reportOnFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.log("A step failed in scenario: " + scenario.getName());
            if (world.lastError != null) {
                scenario.log("Last captured error was: " + world.lastError.getMessage());
            }
        }
    }
}
