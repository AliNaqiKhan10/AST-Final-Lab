package steps;

import io.cucumber.java.ParameterType;

/**
 * Custom Cucumber parameter types (Task 2C).
 *
 *  - {money} parses a value like "$12.50" or "$0.00" into an amount in cents.
 *  - {code}  parses a discount-code token (e.g. SAVE10, FREE50, none).
 *
 * Both are used in more than two step definitions (see CartSteps).
 */
public class ParameterTypes {

    /** Matches "$12.50" and returns the amount in integer cents (1250). */
    @ParameterType("\\$\\d+\\.\\d{2}")
    public Integer money(String amount) {
        String[] parts = amount.substring(1).split("\\.");
        return Integer.parseInt(parts[0]) * 100 + Integer.parseInt(parts[1]);
    }

    /** Matches a discount-code token such as SAVE10, FREE50 or none. */
    @ParameterType("[A-Za-z0-9]+")
    public String code(String value) {
        return value;
    }
}
