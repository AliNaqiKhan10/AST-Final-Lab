package steps;

import shop.Cart;

/**
 * Shared state for a single scenario (Task 2G).
 *
 * PicoContainer creates one fresh World per scenario and injects the SAME instance
 * into every step/hook class that declares it as a constructor parameter, so the
 * step classes can share the cart and the last caught error without static fields.
 */
public class World {

    /** The cart under test for the current scenario. */
    public Cart cart = new Cart();

    /** The most recent exception caught by a "tries to ..." / "attempts ..." step. */
    public RuntimeException lastError;
}
