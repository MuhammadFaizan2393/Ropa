Feature: myROPA - OrderRepairTools

  Background:
    Given user launched "myropa_com_OrderRepairtools" application
    When user logged in the app using username "username" and password "password"
    Then user clicks on the Login button


  @order1
  Scenario: Re-sync orders for machines
    Given I load machine list from JSON file "data/machine.json"
    When I re-sync orders for each machine from "01/07/2025" to "03/11/2025"

