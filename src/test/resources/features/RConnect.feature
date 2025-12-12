@RConnect @e2e @browser
Feature: myROPA - RConnect Screen

  Background: Login Modules
    Given user launched "myropa_com" application
#    When user logged in the app using username "username" and password "password"
#    Then user clicks on the Login button
#    Then user should be able to log in
#    Then user verify the myROPA Logo is displayed on Home Page
#    Then user verify the in left Menu "R-Connect" is displayed
#    Then user clicks on the "R-Connect" button
#    Then user lands on Rconnect page

  @orders
  Scenario Outline: RConnect - Screen's basic Functionality is working fine
    Then the orders
    Examples:
      | machine |
      | 2S1115 |

  @RConnect @ts_KPI @ts_KPI_01 @e2e @smoke @web_kpi
  Scenario Outline: RConnect - Screen's basic Functionality is working fine
    Then user verifies the "DASHBOARD" is visible
    Then user verifies the "MAP" is visible
    Then user verifies the "ANALYSIS" is visible
    Then user verifies the "ACCOUNT" is visible
#   Then user verifies "ROPA Fahrzeug- und Maschinenbau GmbH" is visible
    Then user verify the Search bar is present and writable
    Then user verifies the Machine selection is visible
    Then Click "Machine selection" link
    Then Click "Clear" link
    Then Click on the "Search" textbox
    Then Fill "Search" textbox with "<machine>"
    Then user clicks on machine item "<machine>"
    And user clicks on the back link
    And user clicks on machine heading "<machine>"
    And the user verifies the date is "<month>"
    And user clicks on the date "<day>"
    And user extracts KPI data for "<machine>" date "<completeDate>" and writes KPIs data to JSON file
    Examples:
      | machine | completeDate | day | month      |
      | 6H1589  | 20250716     | 16  | July 2025  |
      | 7R0264  | 20250716     | 16  | July 2025  |
      | 6N2122  | 20250716     | 16  | July 2025  |
      | 6H1570  | 20250716     | 16  | July 2025  |
      | 6R2404  | 20250716     | 16  | July 2025  |
      | 6J1812  | 20250716     | 16  | July 2025  |

#  Background: Login Modules
#    Given user launched "myropa_top" application
#    When user logged in the app using username "username" and password "password"
#    Then user clicks on the Login button
#    Then user should be able to log in
#    Then user verify the myROPA Logo is displayed on Home Page
#    Then user verify the in left Menu "R-Connect" is displayed
#    Then user clicks on the "R-Connect" button
#    Then user lands on Rconnect page


#  @RConnect @ts_KPI @ts_KPI_01 @e2e @smoke @web_kpi
#  Scenario Outline: RConnect - Screen's basic Functionality is working fine
#    Then user verifies the "DASHBOARD" is visible
#    Then user verifies the "MAP" is visible
#    Then user verifies the "ANALYSIS" is visible
#    Then user verifies the "ACCOUNT" is visible
##  Then user verifies "ROPA Fahrzeug- und Maschinenbau GmbH" is visible
#    Then user verify the Search bar is present and writable
#    Then user verifies the Machine selection is visible
#    Then Click "Machine selection" link
#    Then Click "Clear" link
#    Then Click on the "Search" textbox
#    Then Fill "Search" textbox with "<machine>"
#    Then user clicks on machine item "<machine>"
#    And user clicks on the back link
#    And user clicks on machine heading "<machine>"
#    And the user verifies the date is "<month>"
#    And user clicks on the date "<day>"
#    And user extracts KPI data for "<machine>" date "<completeDate>" and writes KPIs data to JSON file
#    Examples:
#      | machine | completeDate | day | month      |
#      | 6H1589  | 20250716     | 16  | July 2025  |
#      | 7R0264  | 20250716     | 16  | July 2025  |
##      | 6N2122  | 20250716     | 16  | July 2025  |
##      | 6H1570  | 20250716     | 16  | July 2025  |
##      | 6R2404  | 20250716     | 16  | July 2025  |
#      | 6J1812  | 20250716     | 16  | July 2025  |

  @ts_KPI @ts_KPI_02 @e2e @smoke @stag_kpi @test2
  Scenario Outline: Generate KPI report for Tiger 6 - From Staging
    Given the machine "<machine>" has telemetry data for date "<date>"
    Then I generate the KPI report with offset "<offset>" for "<MachineType>" "<environment>"
    Then the KPI report should be saved to the expected file path
    And the report should contain non-empty KPI values
    Examples:
      | machine   | date       | offset | MachineType | environment    |
      | SN6H1589  | 2025-07-16 | 2      |  Tiger6     | prod_stag      |

  @ts_KPI @kpi_comparison @ts_KPI_03 @compare_results
  Scenario Outline: Validate KPI values from staging against website data
    Given I load KPI data from "<stagingFile>" and "<websiteFile>"
    When I compare the KPI values
    Then I should see a report with passed and failed KPI comparisons
    Examples:
      | stagingFile      | websiteFile    |
      | SN6H158920250716 | 6H157020250716 |

  @ts_KPI @ts_KPI_01 @e2e @smoke @web_kpi @test_kpi_tiger6
  Scenario Outline: RConnect - Screen's basic Functionality is working fine
#    Then user verifies the "DASHBOARD" is visible
#    Then user verifies the "MAP" is visible
#    Then user verifies the "ANALYSIS" is visible
#    Then user verifies the "ACCOUNT" is visible
##  Then user verifies "ROPA Fahrzeug- und Maschinenbau GmbH" is visible
#    Then user verify the Search bar is present and writable
#    Then user verifies the Machine selection is visible
#    Then Click "Machine selection" link
#    Then Click "Clear" link
##    Then I click on all important UI elements if they are visible
#    Then Click on the "Search" textbox
#    Then Fill "Search" textbox with "<machine>"
#    Then user clicks on machine item "<machine>"
#    And user clicks on the back link
#    And user clicks on machine heading "<machine>"
#    When I select the date "<full_date>"
#    And I get the text from statistics season heading
#    And user extracts KPI data for "<machine>" date "<completeDate>" and writes KPIs data to JSON file
    Given the machine "<machine_sn>" has telemetry data for date "<date>"
    Then I generate the KPI report with offset "<offset>" for "<MachineType>" "<environment>"
    When I execute the harvesting calculations report with offset "<offset>" for "<MachineType>" "<environment>"
    Then user calculates the error
#    When I execute the harvesting half hour calculations report with offset "<offset>" for "<MachineType>" "<environment>"
    Then the KPI report should be saved to the expected file path
    And the report should contain non-empty KPI values
#    Given I load KPI data from "<stagingFile>" and "<websiteFile>"
#    When I compare the KPI values
#    Then I should see a report with passed and failed KPI comparisons
    Examples:
      | machine | completeDate | full_date                | machine_sn   | date       | offset | MachineType | environment    | stagingFile      | websiteFile    |
      | 6H1568  | 20250921     | Thursday, November 13, 2025 | SN6J1831    | 2025-09-21 | 2      | tiger6      | prod_stag      | SN6J183120250921 | 6J183120250921 |
#      | 6J1831  | 20250921     | Sunday, September 21, 2025 | SN6J1831    | 2025-09-21 | 2      | tiger6      | prod_stag      | SN6J183120250921 | 6J183120250921 |
#      | 6H1589  | 20250724     | Thursday, July 24, 2025  | SN6H1589     | 2025-07-24 | 2      | Tiger6      |prod_stag       | SN6H158920250724 | 6H158920250724 |
#      | 6J1806  | 20250730     | Wednesday, July 30, 2025 | SN6J1806     | 2025-07-30 | 2      | Tiger6      |prod_stag       | SN6J180620250730 | 6J180620250730 |
#      | 6H1609  | 20250730     | Wednesday, July 30, 2025 | SN6H1609     | 2025-07-30 | 2      | Tiger6      |prod_stag       | SN6H160920250730 | 6H160920250730 |
#      | 6K1855  | 20250804     | Monday, August 4, 2025   | SN6K1855     | 2025-08-04 | 3      | Tiger6      |prod_stag       | SN6K185520250804 | 6K185520250804 |



  @ts_KPI @ts_KPI_01 @e2e @smoke @web_kpi @test_kpi @test_kpi_tiger6s
  Scenario Outline: RConnect - Screen's basic Functionality is working fine
    Then user verifies the "DASHBOARD" is visible
    Then user verifies the "MAP" is visible
    Then user verifies the "ANALYSIS" is visible
    Then user verifies the "ACCOUNT" is visible
#  Then user verifies "ROPA Fahrzeug- und Maschinenbau GmbH" is visible
    Then user verify the Search bar is present and writable
    Then user verifies the Machine selection is visible
    Then Click "Machine selection" link
    Then Click "Clear" link
    Then Click on the "Search" textbox
    Then Fill "Search" textbox with "<machine>"
    Then user clicks on machine item "<machine>"
    And user clicks on the back link
    And user clicks on machine heading "<machine>"
    When I select the date "<full_date>"
    And I get the text from statistics season heading
    And user extracts KPI data for "<machine>" date "<completeDate>" and writes KPIs data to JSON file
    Given the machine "<machine_sn>" has telemetry data for date "<date>"
    Then I generate the KPI report with offset "<offset>" for "<MachineType>" "<environment>"
    When I execute the harvesting calculations report with offset "<offset>" for "<MachineType>" "<environment>"
#    When I execute the harvesting half hour calculations report with offset "<offset>" for "<MachineType>" "<environment>"
    Then the KPI report should be saved to the expected file path
    And the report should contain non-empty KPI values
    Given I load KPI data from "<stagingFile>" and "<websiteFile>"
    When I compare the KPI values
    Then I should see a report with passed and failed KPI comparisons
    Examples:
      | machine | completeDate | full_date                | machine_sn   | date       | offset | MachineType | environment  | stagingFile      | websiteFile    |
      | 6L1987   | 20251005   | Sunday, October 5, 2025    | SN6L1987    | 2025-10-05 | 2      | Tiger6S    | prod_stag   | SN6L198720251005 | 6L198720251005 |
#      | 6P2200   | 20250902   | Tuesday, September 2, 2025 | SN6P2200    | 2025-09-02 | 3      | tiger6S    | prod_stag   | SN6P220020250902 | 6P220020250902 |
#      | 6L1990  | 20250724     | Thursday, July 24, 2025  | SN6L1990     | 2025-07-24 | 2      | tiger6S     |  prod_stag   | SN6L199020250724 | 6L199020250724 |
#      | 6N2121  | 20250724     | Thursday, July 24, 2025  | SN6N2121     | 2025-07-24 | 3      | tiger6S     |  prod_stag   | SN6N212120250724 | 6N212120250724 |
#      | 6K1920  | 20250731     | Thursday, July 31, 2025  | SN6K1920     | 2025-07-31 | 2      | tiger6S     |  prod_stag   | SN6K192020250731 | 6K192020250731 |
#      | 6P2184  | 20250802     | Saturday, August 2, 2025 | SN6P2184     | 2025-08-02 | 3      | tiger6S     |  prod_stag   | SN6P218420250802 | 6P218420250802 |

  @ts_KPI @ts_KPI_01 @e2e @smoke @web_kpi @test_maus_kpi
  Scenario Outline: RConnect - Screen's basic Functionality is working fine
#    Then user verifies the "DASHBOARD" is visible
#    Then user verifies the "MAP" is visible
#    Then user verifies the "ANALYSIS" is visible
#    Then user verifies the "ACCOUNT" is visible
##  Then user verifies "ROPA Fahrzeug- und Maschinenbau GmbH" is visible
#    Then user verify the Search bar is present and writable
#    Then user verifies the Machine selection is visible
#    Then Click "Machine selection" link
#    Then Click "Clear" link
#    Then Click on the "Search" textbox
#    Then Fill "Search" textbox with "<machine>"
#    Then user clicks on machine item "<machine>"
#    And user clicks on the back link
#    And user clicks on machine heading "<machine>"
#    When I select the date "<full_date>"
#    And I get the text from statistics season heading
    And user extracts KPI data for "<machine>" date "<completeDate>" and writes KPIs data to JSON file
    Given the machine "<machine_sn>" has telemetry data for date "<date>"
    Then I generate the KPI report with offset "<offset>" for "<MachineType>" "<environment>"
#    When I execute the harvesting calculations report with offset "<offset>" for "<MachineType>" "<environment>"
#    Then the KPI report should be saved to the expected file path
#    And the report should contain non-empty KPI values
#    Given I load KPI data from "<stagingFile>" and "<websiteFile>"
#    When I compare the KPI values
#    Then I should see a report with passed and failed KPI comparisons
    Examples:
      | machine | completeDate | full_date                | machine_sn   | date       | offset | MachineType | environment  | stagingFile      | websiteFile    |
      | 8P1759  | 20250724     | Tuesday, August 5, 2025  | SN6L1990     | 2025-07-24 | 2      | maus6       |  prod_stag   | SN6L199020250724 | 6L199020250724 |

  @TestHarvestingTimepy1
  Scenario Outline: Calculat
    Given the machine "<machine_sn>" has telemetry data for date "<date>"
#    Then I generate the KPI report with offset "<offset>" for "<MachineType>" "<environment>"
    When I execute the harvesting calculations report with offset "<offset>" for tiger6 "<environment>"
    Then the report should contain valid harvesting metrics
    And the report should be saved to "harvest_report.html"
    Given I load KPI data from "<stagingFile>" and "<websiteFile>"
    When I compare the KPI values
    Then I should see a report with passed and failed KPI comparisons
    Examples:startDate, endDate, machineId, outputFile
      | machine_sn   | date       | offset  | environment    | stagingFile      | websiteFile    |
      | SN6H12     | 2025-07-16 | 3       | prod_stag      | SN6H158920250724 | 6H158920250724 |

  @RConnect_01 @ts_mR_RC_01_001 @e2e @smoke
  Scenario: RConnect - Screen's basic Functionality is working fine
    Then user verifies the "DASHBOARD" is visible
    Then user verifies the "MAP" is visible
    Then user verifies the "ANALYSIS" is visible
    Then user verifies the "ACCOUNT" is visible
    Then user verifies "ROPA Fahrzeug- und Maschinenbau GmbH" is visible
    Then user verify the Search bar is present and writable
    Then user verifies the Machine selection is visible
    Then user is able to see Refresh btn
    Then user is able to see Profile Image on rconnect page
    Then user is able to see myROPA Logo on rconnect page
    Then user is able to see logout btn on rconnect page

  @RConnect_02 @ts_mR_RC_01_002 @e2e
  Scenario: RConnect - Refresh button present and working as expected
    Then user verify the myROPA Logo is displayed on Home Page
    Then user is able to see Refresh btn
    Then user is able to click Refresh btn

  @RConnect_03 @ts_mR_RC_01_003 @e2e
  Scenario: RConnect - Search Bar is present and working as expected
    Then user verify the myROPA Logo is displayed on Home Page
    Then user verify the Search bar is present and writable
    Then user write "West" in search bar
    Then user verifies "West" block is visible
    Then user write "Cuma" in search bar
    Then user verifies "Cuma" block is visible

  @RConnect_04 @ts_mR_RC_01_004 @e2e
  Scenario: RConnect - Verify that auto zoom icon is clickable in map on single view page
    Then user verify the myROPA Logo is displayed on Home Page
    Then Click on any machine available on dashboard page
    Then See the map available on single view page
    Then See the auto zoom icon in map
    Then Zoom in the map by clicking on zoom-in icon
    Then Verify that auto zoom icon is clickable in map on single view page

  @RConnect_05 @ts_mR_RC_01_005 @e2e
  Scenario: RConnect - Verify that auto zoom icon is clickable in map on single view page.
    Then Click on any machine available on dashboard page
    Then See the map available on single view page
    Then See the toggle view icon (available in right corner of map) in map
    Then Verify that toggle full screen view icon is clickable in map on single view page
    Then Now again click on toggle full screen view icon

  @e2e @RConnect_1
  Scenario: RConnect - UI
    Then Select the machine from the machine selection
    Then Click on machine to open single view
    Then Uncheck all the map legends one by one

  @e2e @RConnect_2
  Scenario: RConnect - Verify the machine map flags
    Then Click on machine to open single view
    Then Verify that the machine map flags are appearing properly

  @e2e @RConnect_3
  Scenario: RConnect - UI
    Then Select the machine from the machine selection
    Then Click on machine to open single view
    Then Verify that the machine icons on map aligned and appears correctly

  @e2e @RConnect_4
  Scenario: RConnect - KPI's Data
    Then Select the machine from the machine selection
    Then Click on machine to open single view
    Then Select the date 10-04-23 from calendar
    Then Note the machine data kpi values
    Then Navigate to debug page and select the same date
    Then Compare the KPI values

  @Machine_selection_secenerio
  Scenario: RConnect - Verify the Machine selection button
    Then Click on Machine selection button
    Then Click on "Clear" button
    Then Search machine "6M2038" in search bar
    Then Select the searched machine "6M2038"
    Then Click on save button

  @e2e @RConnect_5
  Scenario: Rconnect - UI
    Then Go to Machine selection
    Then Now click on the "machine" available on r-connect homepage
    Then Select "date" from the calendar
    Then Click on the camera icon available in map
    Then Click on the camera icon displaying inside the center of map
    Then Click on these cameras icon one by one

  @e2e @RConnect_6
  Scenario: Rconnect - machines data tab
    Then Select the machine from the machine selection
    Then Click on machine to open single view
    Then Ensure that machine data and machine versions tab are available on single view page
    Then Click on the machines versions tab
    Then Click on the machines data tab

  @e2e @RConnect_7
  Scenario: RConnect - single view page
    Then Select the machine from the machine selection
    Then Click on machine to open single view
    Then Verify that live transmission section is available on single view page
    Then Verify that playback section is available on single view page
    Then Verify that orders section is available on single view page

  @e2e @RConnect_8
  Scenario: RConnect - Dashboard page
    Then Click on Machine selection button
    Then Click on clear button
    Then Select any machine which is online
    Then Click on save icon
    Then Verify that online machine is visible with green machine icon on dashboard page

  @e2e @RConnect_9
  Scenario: RConnect - single view page
    Then Click on Machine selection button
    Then Click on clear button
    Then Select any machine which is online
    Then Click on save icon
    Then Ensure the online machine is visible with green machine icon on dashboard page
    Then Click on the active machine
    Then Verify that live transmission section is clickable for active machine

  @e2e @RConnect_10
  Scenario: RConnect - single view page
    Then Click on Machine selection button
    Then Click on clear button
    Then Select any machine
    Then Click on save icon
    Then Ensure that selected machine is available dashboard page
    Then Click on the machine
    Then Verify that playback section is clickable on single view page

  @e2e @RConnect_11
  Scenario: RConnect - single view page
    Then Click on Machine selection button
    Then Click on clear button
    Then Select any machine
    Then Click on save icon
    Then Ensure that selected machine is available dashboard page
    Then Click on the machine
    Then Verify that orders section is clickable on single view page

  @e2e @RConnect_17
  Scenario: RConnect
    Then Click on any machine available on dashboard page
    Then See the map available on single view page
    Then See the toggle view icon (available in right corner of map) in map
    Then Verify that toggle full screen view icon is clickable in map on single view page
    Then Now again click on toggle full screen view icon

  @e2e @RConnect_18
  Scenario: RConnect - Verify that auto zoom icon
    Then Click on any machine available on dashboard page
    Then See the map available on single view page
    Then See the auto zoom icon in map
    Then Zoom in the map by clicking on zoom-in icon
    Then Verify that auto zoom icon is clickable in map on single view page

  @tools_2 @e2e @regression @smoke
  Scenario: myRopa - RConnect screen Verifications
#    Then user Verify the "Calculation Management Console" is displayed
    Then user clicks on the Machine
    Then user clicks on the Active Machines
    Then user compares the sliding windows

  @RConnect @ts_KPI @ts_KPI_01 @e2e @smoke @web_kpi
  Scenario Outline: RConnect - Screen's basic Functionality is working fine
    Then user verifies the "DASHBOARD" is visible
    Then user verifies the "MAP" is visible
    Then user verifies the "ANALYSIS" is visible
    Then user verifies the "ACCOUNT" is visible
#  Then user verifies "ROPA Fahrzeug- und Maschinenbau GmbH" is visible
    Then user verify the Search bar is present and writable
    Then user verifies the Machine selection is visible
    Then Click "Machine selection" link
    Then Click "Clear" link


    Examples:
      | machine | completeDate | day | month      |
      | 6H1589  | 20250716     | 16  | July 2025  |
      | 7R0264  | 20250716     | 16  | July 2025  |


  @ts_KPI @ts_KPI_01 @e2e @smoke @web_kpi @test_kpi @test_kpi_tiger6s
  Scenario Outline: RConnect - Screen's basic Functionality is working fine
    Then user verifies the "DASHBOARD" is visible
    Then user verifies the "MAP" is visible
    Then user verifies the "ANALYSIS" is visible
    Then user verifies the "ACCOUNT" is visible
#  Then user verifies "ROPA Fahrzeug- und Maschinenbau GmbH" is visible
    Then user verify the Search bar is present and writable
    Then user verifies the Machine selection is visible
    Then Click "Machine selection" link
    Then Click "Clear" link
    Then Click on the "Search" textbox
    Then Fill "Search" textbox with "<machine>"
    Then user clicks on machine item "<machine>"
    And user clicks on the back link
    Examples:
      | machine | completeDate | full_date                | machine_sn   | date       | offset | MachineType | environment  | stagingFile      | websiteFile    |
      | 6L1987  | 20251005     | Sunday, October 5, 2025  | SN6L1987     | 2025-10-05 | 2      | Tiger6S     | prod_stag    | SN6L198720251005 | 6L198720251005 |