@RConnect @RConnect @e2e @browser
Feature: myROPA - Machine List

  Background: Login Modules
    Given user launched "myropa_com" application
    When user logged in the app using username "username" and password "password"
    Then user clicks on the Login button
    Then user should be able to log in
    Then user verify the myROPA Logo is displayed on Home Page
    Then user is able to see Profile Image on rconnect page
    Then user clicks on the "R-Connect" button
    Then user lands on Rconnect page

#    Then user is able to see Account Screen
#    Then user Selects Customer
#    Then user verifies the "Clear" is visible
#    Then user clicks "Clear" button
#    Then user verifies the "ALL" is visible
#    Then user clicks "ALL" button
#    Then user clicks on the icon select
#    Then user is able to see the dropdown
#    Then user is able to select "July 1" from dropdown
#    Then user verifies the "Please select the season start and the units" is visible
#    Then user verifies the "Save" is visible
#    Then user clicks Save button