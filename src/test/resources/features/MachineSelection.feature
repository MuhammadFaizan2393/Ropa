@MachineList @e2e @browser
Feature: myROPA - Machine List

  Background: Login Modules
    Given user launched "myropa_top" application
    When user logged in the app using username "username" and password "password"
    Then user clicks on the Login button
    Then user should be able to log in
    Then user verify the myROPA Logo is displayed on Home Page

  @TC_mR_MS_01_001 @e2e @smoke
  Scenario: Machine List - list View verifications
    Then user clicks logo so that user lands on the myROPA Home page
    Then user verify the "ProfileIMG" is displayed on Home
    Then user verify the three dot drop down is displayed
    Then user verify the "ThreeDots_dropdown"
    Then user clicks the "ThreeDots_dropdown"
    Then user verify the R Connect option is displayed
    Then user is able to see "List" view button
    Then user clicks on the "List" view button
    And user verifies the list view is displayed
    And user is able to see "Grid" view button
    And user clicks on the "Grid" view button
    And user verifies the grid view is displayed
    And user is able to see the footer "Version" on the Machine List Page
    And user is able to see the footer "Copyright" on the Machine List Page
#    And user is able to see the footer "Imprint Privacy Statement T&C" on the Machine List Page
    And user clicks on the Imprint button to see if the Imprint page gets displayed
    And user clicks on the Imprint button to see if the Privacy Statement page gets displayed
    And user clicks on the Imprint button to see if the T&C page gets displayed


  @TC_mR_MS_01_002 @e2e @smoke
  Scenario: Machine List - Grid View verifications
    Then user clicks logo so that user lands on the myROPA Home page
    Then user verify the "ProfileIMG" is displayed on Home
    Then user verify the three dot drop down is displayed
    Then user verify the "ThreeDots_dropdown"
    Then user clicks the "ThreeDots_dropdown"
    Then user verify the R Connect option is displayed
    Then user is able to see "Grid" view button
    Then user clicks on the "Grid" view button

  @TC_mR_MS_01_003 @e2e @smoke
  Scenario: Machine List - Data verifications
    Then user clicks logo so that user lands on the myROPA Home page
    Then user verify the "ProfileIMG" is displayed on Home
    Then user verify the three dot drop down is displayed
    Then user verify the "ThreeDots_dropdown"
    Then user clicks the "ThreeDots_dropdown"
    Then user verify the R Connect option is displayed
    Then user is able to see "Grid" view button
    Then user clicks on the "Grid" view button
    And user verifies the grid view is displayed
    And user clicks on first ticket
    And user verify details page open with same ticket details

#    Then user verify the List view is displayed
#    Then user clicks on the "GridView" button

  @TC_mR_MS_01_004 @e2e @smoke
  Scenario: Machine List - Footer gets displayed
    Then user clicks logo so that user lands on the myROPA Home page
    Then user verify the "ProfileIMG" is displayed on Home
    Then user verify the three dot drop down is displayed
    Then user verify the "ThreeDots_dropdown"
    Then user clicks the "ThreeDots_dropdown"
    Then user verify the R Connect option is displayed
    Then user is able to see "Grid" view button
    Then user clicks on the "Grid" view button
    And user verifies the grid view is displayed
#    Then user verify the List view is displayed
#    Then user clicks on the "GridView" button


  @TC_mR_MS_01_003 @e2e @smoke
  Scenario: Machine List - Home page verifications
    Then user verify the "ProfileIMG" is displayed on Home
    Then user verify the three dot drop down is displayed
    Then user verify the "ThreeDots_dropdown"
    Then user clicks the "ThreeDots_dropdown"
    Then user verify the R Connect option is displayed
    Then user verify the "ProfileIMG" is clicked
    Then user verifies the "CUSTOMER NO." text displayed
    Then user verifies the "COMPANY NAME" text displayed
    Then user clicks on "Search" bar
    Then user fills "500000" in "Search" bar
    Then user selects "ROPA" as company
    Then user verify the load spinner is displayed
    Then user verify the img is displayed with Ropa
#    Then user verify the pop up "THE SETTINGS HAVE BEEN" is displayed


  @TC_mR_MS_01_006 @e2e @smoke
  Scenario: Machine List - Data Validation Compairing database and front end
    Then user verify the "ProfileIMG" is displayed on Home
    Then user verify the three dot drop down is displayed
    Then user verify the "ThreeDots_dropdown"
    Then user clicks the "ThreeDots_dropdown"
    Then user verify the R Connect option is displayed
    Then user verify the "ProfileIMG" is clicked
    Then user verifies the "CUSTOMER NO." text displayed
    Then user verifies the "COMPANY NAME" text displayed
    Then user clicks on "Search" bar
    Then user fills "China" in "Search" bar
    Then user selects "ROPA" as company
    Then user verify the load spinner is displayed
    Then user verify the img is displayed with Ropa
    Then user is able to connect the postgre SQL
    Then user gets data from table from postgreSQL
    Then user verifies the number of count is of Machine