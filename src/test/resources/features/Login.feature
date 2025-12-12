@login @high
Feature: myROPA - Verification of the Login Page

  Background:
    Given user launched "myropa_top" application
    When user is able to see "myROPA" logo on login page
    Then user is able to see "RConnect" logo on login page
#    Then user verify the username field is visible and editable
#    Then user verify the password field is visible and editable
    Then user verify the login btn is visible and clickable

  @TS_mR_Login_01 @TC_mR_Login_02_001 @e2e
  Scenario: Verify the Login functionality when adding invalid username and valid password
    When user logged in the app using username "invalid_username" and password "valid_password"
    Then user clicks on the Login button
    Then user Verify that error message is displayed "Invalid username and password"

  @TS_mR_Login_02 @TC_mR_Login_02_002 @e2e
  Scenario: Verify the Login functionality when adding valid username and invalid password
    When user logged in the app using username "valid_username" and password "invalid_password"
    Then user clicks on the Login button
    Then user Verify that error message is displayed "Invalid username and password"

  @TS_mR_Login_03 @TC_mR_Login_03_003 @e2e
  Scenario: Verify the Login functionality when adding invalid username and invalid password
    When user logged in the app using username "invalid_username" and password "invalid_password"
    Then user clicks on the Login button
    Then user Verify that error message is displayed "Invalid username and password"

  @TS_mR_Login_04 @TC_mR_Login_01_001 @TC_mR_Login_01_016 @e2e
  Scenario: Verify the Login functionality when adding valid username and valid password - Login Success
    When user logged in the app using username "username" and password "password"
    Then user clicks on the Login button
    Then user should be able to log in

