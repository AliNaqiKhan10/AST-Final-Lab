package shop;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shopping Cart - System Under Test for the Cucumber BDD lab (Part A).
 *
 * Business rules:
 *  - Catalogue: Pen $2, Notebook $5, Backpack $40, Headphones $60.
 *  - Maximum 10 of any one item in the cart.
 *  - Adding items: quantity must be >= 1; adding an item already present increases its quantity.
 *  - Discount codes: SAVE10 = 10% off any subtotal; SAVE20 = 20% off only when subtotal >= $100.
 *  - Shipping: $5, but free when the discounted subtotal is $50 or more.
 *
 * All money is handled internally in integer cents to avoid floating point rounding errors.
 * Business logic lives here only - step definitions must stay thin.
 */
public class Cart {

    /** Error messages are exposed as constants so tests can assert exact text. */
    public static final String ERR_QTY_TOO_LOW   = "Quantity must be at least 1";
    public static final String ERR_TOO_MANY      = "Cannot have more than 10 of an item";
    public static final String ERR_INVALID_CODE  = "Invalid code";
    public static final String ERR_SAVE20_MIN    = "SAVE20 requires a subtotal of $100 or more";

    private static final int MAX_PER_ITEM = 10;
    private static final int SHIPPING_CENTS = 500;        // $5.00
    private static final int FREE_SHIPPING_THRESHOLD = 5000; // $50.00
    private static final int SAVE20_MIN_SUBTOTAL = 10000;    // $100.00

    /** Catalogue: item name -> unit price in cents. */
    private static final Map<String, Integer> CATALOGUE = new LinkedHashMap<>();
    static {
        CATALOGUE.put("Pen", 200);
        CATALOGUE.put("Notebook", 500);
        CATALOGUE.put("Backpack", 4000);
        CATALOGUE.put("Headphones", 6000);
    }

    /** Item name -> quantity. LinkedHashMap keeps insertion order for predictable output. */
    private final Map<String, Integer> lines = new LinkedHashMap<>();

    /** Currently applied discount code (null when none). */
    private String appliedCode;

    // ---------------------------------------------------------------- catalogue

    public static boolean isInCatalogue(String item) {
        return CATALOGUE.containsKey(item);
    }

    public static int unitPriceCents(String item) {
        requireKnownItem(item);
        return CATALOGUE.get(item);
    }

    private static void requireKnownItem(String item) {
        if (!CATALOGUE.containsKey(item)) {
            throw new IllegalArgumentException("Unknown item: " + item);
        }
    }

    // ---------------------------------------------------------------- adding / removing

    /**
     * Add {@code quantity} of {@code item} to the cart.
     * Increases quantity if the item is already present.
     *
     * @throws IllegalArgumentException if quantity < 1 or the item is unknown
     * @throws IllegalStateException    if the resulting quantity would exceed 10
     */
    public void add(String item, int quantity) {
        requireKnownItem(item);
        if (quantity < 1) {
            throw new IllegalArgumentException(ERR_QTY_TOO_LOW);
        }
        int current = lines.getOrDefault(item, 0);
        if (current + quantity > MAX_PER_ITEM) {
            throw new IllegalStateException(ERR_TOO_MANY);
        }
        lines.put(item, current + quantity);
    }

    /** Remove an item line entirely from the cart. No error if it is not present. */
    public void remove(String item) {
        lines.remove(item);
    }

    public boolean contains(String item) {
        return lines.containsKey(item);
    }

    public int quantityOf(String item) {
        return lines.getOrDefault(item, 0);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public int distinctItemCount() {
        return lines.size();
    }

    // ---------------------------------------------------------------- discount codes

    /**
     * Apply a discount code. Validated immediately.
     *
     * @throws IllegalArgumentException for an unknown code ("Invalid code")
     * @throws IllegalStateException    for SAVE20 when the subtotal is below $100
     */
    public void applyCode(String code) {
        if (!"SAVE10".equals(code) && !"SAVE20".equals(code)) {
            throw new IllegalArgumentException(ERR_INVALID_CODE);
        }
        if ("SAVE20".equals(code) && subtotalCents() < SAVE20_MIN_SUBTOTAL) {
            throw new IllegalStateException(ERR_SAVE20_MIN);
        }
        this.appliedCode = code;
    }

    public String appliedCode() {
        return appliedCode;
    }

    // ---------------------------------------------------------------- money (cents)

    public int subtotalCents() {
        int total = 0;
        for (Map.Entry<String, Integer> line : lines.entrySet()) {
            total += CATALOGUE.get(line.getKey()) * line.getValue();
        }
        return total;
    }

    public int discountedSubtotalCents() {
        int subtotal = subtotalCents();
        if ("SAVE10".equals(appliedCode)) {
            return subtotal * 90 / 100;
        }
        if ("SAVE20".equals(appliedCode)) {
            return subtotal * 80 / 100;
        }
        return subtotal;
    }

    public int shippingCents() {
        if (lines.isEmpty()) {
            return 0; // nothing to ship, so no shipping charge
        }
        return discountedSubtotalCents() >= FREE_SHIPPING_THRESHOLD ? 0 : SHIPPING_CENTS;
    }

    public int totalCents() {
        return discountedSubtotalCents() + shippingCents();
    }

    // ---------------------------------------------------------------- money (dollars, for steps)

    public double subtotal()           { return subtotalCents() / 100.0; }
    public double discountedSubtotal() { return discountedSubtotalCents() / 100.0; }
    public double shipping()           { return shippingCents() / 100.0; }
    public double total()              { return totalCents() / 100.0; }

    /** Format cents as a "$12.50" style string. */
    public static String money(int cents) {
        return String.format("$%d.%02d", cents / 100, Math.abs(cents % 100));
    }

    public String totalFormatted() {
        return money(totalCents());
    }
}
