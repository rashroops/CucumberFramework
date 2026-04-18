Scenario: Complete booking lifecycle - Create, Update, Verify, Delete
  @CompleteFlow
  Scenario: Complete booking lifecycle - Create, Update, Verify, Delete
    # Setup
    Given I generate authentication token

    # Create
    When I create a new booking with following details:
      | firstname | lastname | totalprice | depositpaid | checkin    | checkout   | additionalneeds |
      | E2ETest   | User     | 5000       | true        | 2024-03-01 | 2024-03-10 | Breakfast       |
    Then the booking should be created successfully
    And I save the booking ID for later use

    # Read
    When I fetch the created booking by ID
    Then the booking details should match the created data

    # Update
    When I update the booking with new price 7500
    Then the booking price should be updated to 7500

    # Partial Update
    When I partially update firstname to "Updated"
    Then the firstname should be "Updated"

    # Delete
    When I delete the booking
    Then the booking should not exist anymore
