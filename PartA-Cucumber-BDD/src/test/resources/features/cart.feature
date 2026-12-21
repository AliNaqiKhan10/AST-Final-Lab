@regression
Feature: Shopping Cart
  As an online shopper
  I want to add, remove and price items in my cart
  So that I can see an accurate total with discounts and shipping before I pay

  # Catalogue: Pen $2, Notebook $5, Backpack $40, Headphones $60 (max 10 of any one item)
  # SAVE10 = 10% off any subtotal; SAVE20 = 20% off when the subtotal is $100 or more
  # Shipping is $5, but free when the discounted subtotal is $50 or more

  Background:
    Given an empty cart

  # -------------------------------------------------------------------------
  # Task 1B - happy-path behaviours (one behaviour per scenario)
  # -------------------------------------------------------------------------

  @smoke
  Scenario: Add one item to the cart
    When the customer adds 1 "Pen"
    Then the cart should contain 1 "Pen"
    And the subtotal should be $2.00

  @smoke
  Scenario: Adding the same item twice increases its quantity
    When the customer adds 3 "Notebook"
    And the customer adds 2 "Notebook"
    Then the cart should contain 5 "Notebook"
    And the subtotal should be $25.00

  Scenario: Remove an item from the cart
    Given the customer adds 1 "Backpack"
    And the customer adds 1 "Pen"
    When the customer removes "Pen"
    Then the cart should contain 1 "Backpack"
    But the cart should not contain "Pen"
    And the subtotal should be $40.00

  @smoke
  Scenario: An empty cart totals zero
    Then the cart should be empty
    And the cart total should be $0.00

  Scenario: Subtotal of mixed items
    When the customer adds 2 "Pen"
    And the customer adds 3 "Notebook"
    And the customer adds 1 "Backpack"
    Then the subtotal should be $59.00

  Scenario: Shipping is charged on a small order
    When the customer adds 8 "Notebook"
    Then the subtotal should be $40.00
    And the shipping cost should be $5.00
    And the cart total should be $45.00

  Scenario: Shipping is free on a larger order
    When the customer adds 2 "Backpack"
    Then the discounted subtotal should be $80.00
    And the shipping cost should be $0.00
    And the cart total should be $80.00

  Scenario: SAVE10 takes ten percent off any subtotal
    Given the customer adds 1 "Headphones"
    When the customer applies the code SAVE10
    Then the discounted subtotal should be $54.00
    And the cart total should be $54.00

  # -------------------------------------------------------------------------
  # Task 2B - Data Table step (asMaps). Also demonstrates the SAVE20 boundary.
  # -------------------------------------------------------------------------

  Scenario: SAVE20 is refused when the subtotal is just under $100
    When the customer adds these items:
      | item     | quantity |
      | Pen      | 2        |
      | Notebook | 3        |
      | Backpack | 2        |
    Then the subtotal should be $99.00
    When the customer tries to apply the code SAVE20
    Then the operation should be rejected with "SAVE20 requires a subtotal of $100 or more"

  Scenario: SAVE20 applies once the subtotal reaches $100
    When the customer adds these items:
      | item       | quantity |
      | Backpack   | 1        |
      | Headphones | 1        |
    And the customer applies the code SAVE20
    Then the discounted subtotal should be $80.00
    And the cart total should be $80.00

  # -------------------------------------------------------------------------
  # Task 2A - Scenario Outline with an Examples table (discounts + shipping)
  # -------------------------------------------------------------------------

  Scenario Outline: Discount codes and the shipping boundary
    When the customer has <pens> pens, <notebooks> notebooks, <backpacks> backpacks and <headphones> headphones
    And attempts the discount code <code>
    Then the outcome should be "<outcome>"

    Examples:
      | pens | notebooks | backpacks | headphones | code   | outcome                                     |
      | 5    | 4         | 0         | 0          | SAVE10 | $32.00                                      |
      | 0    | 2         | 1         | 0          | none   | $50.00                                      |
      | 0    | 8         | 0         | 0          | none   | $45.00                                      |
      | 0    | 0         | 1         | 1          | SAVE20 | $80.00                                      |
      | 2    | 3         | 2         | 0          | SAVE20 | SAVE20 requires a subtotal of $100 or more  |
      | 0    | 0         | 1         | 0          | FREE50 | Invalid code                                |
      | 0    | 0         | 0         | 1          | SAVE10 | $54.00                                      |

  # -------------------------------------------------------------------------
  # Task 1E / 2G - negative scenarios and expected errors (all three error rules)
  # -------------------------------------------------------------------------

  @negative
  Scenario: A quantity of zero is refused
    When the customer tries to add 0 "Pen"
    Then the operation should be rejected with "Quantity must be at least 1"
    And the cart should be empty

  @negative
  Scenario: Adding an eleventh unit of an item is refused
    Given the customer adds 10 "Pen"
    When the customer tries to add 1 "Pen"
    Then the operation should be rejected with "Cannot have more than 10 of an item"
    But the cart should contain 10 "Pen"

  @negative
  Scenario: A removed item must not appear in the cart
    Given the customer adds 1 "Backpack"
    And the customer adds 2 "Notebook"
    When the customer removes "Backpack"
    Then the cart should contain 2 "Notebook"
    But the cart should not contain "Backpack"

  @negative
  Scenario: An unknown discount code is refused
    Given the customer adds 1 "Headphones"
    When the customer tries to apply the code FREESHIP
    Then the operation should be rejected with "Invalid code"
