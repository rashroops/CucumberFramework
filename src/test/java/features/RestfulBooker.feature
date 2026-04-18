@RestfulBooker
Feature: Restful Booker API Testing
  As a user of the Restful Booker API
  I want to test the booking endpoints
  So that I can ensure the API works correctly

  Background:
    Given the base URL is set to Restful Booker

  @Smoke @Auth
  Scenario: Create authentication token
    Given I have valid credentials
    When I send a POST request to create auth token
    Then the response status code should be 200
    And the auth token should not be null

  @Smoke @CreateBooking
  Scenario: Create a new booking successfully
    Given I have booking details for "John" "Doe" with price 1000
    When I send POST request to create booking
    Then the response status code should be 200
    And the booking should be created with ID
    And the firstname should be "John"
    And the lastname should be "Doe"

  @Regression @GetBooking
  Scenario: Get booking by ID
    Given I have an existing booking
    When I send GET request to fetch the booking
    Then the response status code should be 200
    And the booking details should be returned

  @Smoke @DataDriven
  Scenario Outline: Create bookings for multiple users
    Given I have booking details for "<firstname>" "<lastname>" with price <price>
    When I send POST request to create booking
    Then the response status code should be 200
    And the firstname in response should be "<firstname>"
    And the lastname in response should be "<lastname>"

    Examples:
      | firstname | lastname | price |
      | Rashmi    | One      | 1000  |
      | Test      | Two      | 2000  |
      | Demo      | Three    | 3000  |