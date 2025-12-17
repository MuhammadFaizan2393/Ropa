@tools @e2e
Feature: myROPA - tools

  Background:
    Given user launched "myropa_dev_tools" application
    When user logged in the app using username "username" and password "password"
    Then user clicks on the Login button
#    Then user should be able to log in
    Then user lands on Tools page



  @mytest_1 @mytest @e2e @regression @smoke @config
  Scenario: Product Measurement Tags Saving
    When I click on "Config" tab
    When I click the filter icon of column "Product Name" under heading "Product Measurement Tags"
    And I select filter operator "Equal"
    And I enter filter value "ROPA Tiger 6S"
    And I click the Filter button
    When I click the filter icon of column "Source Tag Name" under heading "Product Measurement Tags"
    And I select filter operator "Equal"
    And I enter filter value "b053ambienttemp"
    And I click the Filter button
    And Check Last Edit Version of "ROPA Tiger 6S" having tag "b053ambienttemp"
    And I click on the View icon
    And I update JSON key "Dependents" with value "[test]"
    When user clicks on the Save button
    And Check Last Edit Version of "ROPA Tiger 6S" having tag "b053ambienttemp"


  @mytest_2 @e2e @regression @smoke @config @mytest
  Scenario: Product KPI Tags Saving
    When I click on "Config" tab
    And I select the "Product KPI Tags" tab
    When I click the filter icon of column "Product Name" under heading "Product KPI Tags"
    And I select filter operator "Equal"
    And I enter filter value "ROPA Tiger 6S"
    And I click the Filter button
    When I click the filter icon of column "Tag Name" under heading "Product KPI Tags"
    And I select filter operator "Equal"
    And I enter filter value "a001ecuversion"
    And I click the Filter button
    And Check Last Edit Version of "ROPA Tiger 6S" having tag "a001ecuversion"
    And I click on the View icon
    And I update JSON key "FunctionName" with value "Test"
    When user clicks on the Save button
    And Check Last Edit Version of "ROPA Tiger 6S" having tag "a001ecuversion"

  @mytest_3 @config @mytest @e2e
  Scenario: New Machine Tag Creation
    When I click on "Config" tab
    And I select the "Machine Tags" tab
    When user clicks on Create New Machine Tag button
    When user selects machine "6M2033"
    And user selects machine tag "autopilotfronton"
    And Add new JSON in Execute Before Product
    And Add new JSON in Execute After Product
    And I click on Create button



  @mytest_4 @config @mytest @e2e
  Scenario: Machine Tag Updation
    When I click on "Config" tab
    And I select the "Machine Tags" tab
    When I click the filter icon of column "Tag Name" under heading "Machines Tags for Data Re-Calculation"
    And I select filter operator "Equal"
    And I enter filter value "autopilotfronton"
    And I click the Filter button
    When I click the filter icon of column "Serial Number" under heading "Machines Tags for Data Re-Calculation"
    And I select filter operator "Equal"
    And I enter filter value "6M2033"
    And I click the Filter button
    And Check Last Edit Version of "6M2033" having tag "autopilotfronton"
    And I click on the View icon
    And I update JSON key "Key" with value "newtest"
    When user clicks on the Save button
    And Check Last Edit Version of "6M2033" having tag "autopilotfronton"


  @mytest_5 @config @mytest @e2e
  Scenario: Machine Tag Deletion
    When I click on "Config" tab
    And I select the "Machine Tags" tab
    When I click the filter icon of column "Serial Number" under heading "Machines Tags for Data Re-Calculation"
    And I select filter operator "Equal"
    And I enter filter value "6M2033"
    And I click the Filter button
    And Check Last Edit Version of "6M2033" having tag "autopilotfronton"
    When user clicks on delete icon of a Machine Tag
    When user clicks on confirm delete button



  @mytest_6 @config @mytest @e2e
  Scenario Outline: Apply all filter operators on a column
    When I click on "<tabName>" tab
    And I select the "<subTabName>" tab
    And I apply all filter operators under heading "<heading>" on column "<columnName>" with value "<filterValue>" for rowXpath "<rowXpath>"


    Examples:
      | tabName       | subTabName               | heading                                       | columnName           | filterValue        | rowXpath                  |
      | Service       | Load Balancers           | Load Balancers                                | Name                 | LoadBalancer       | loadBalanceRow            |
      | Service       | Calculation Services     | Calculation Services                          | Service Name         | Service            | calculationServiceRow     |
      | Service       | Receivers                | Kafka Lags                                    | Topic                | maus               | receiversRow              |
      | Machines      | Active Machines          | Active Machines                               | Serial Number        | 6M2045             | activeMachinesRow         |
      | Machines      | Configured Machines      | Configured Machines                           | Product Name         | ROPA Maus 6        | configuredMachinesRow     |
      | Recalculation | Running                  | Running Machines                              | Machine Tag          | *                  | runningRow                |
      | Recalculation | Scheduled                | Scheduled Machines                            | Machine Tag          | *                  | scheduledRow              |
      | Recalculation | Plan                     | Select Machines for Data Re-Calculation       | Serial Number        | 6M2033             | planRow                   |
      | Recalculation | History                  | Recalculation History                         | Serial Number        | s                  | recalculationHistoryRow   |
      | Config        | Machine Tags             | Machines Tags for Data Re-Calculation         | Serial Number        | 6N2102             | machineGridRow            |
      | Config        | Product Measurement Tags | Product Measurement Tags                      | Product Name         | ROPA Tiger 6S      | productMeasurementRow     |
      | Config        | Product KPI Tags         | Product KPI Tags                              | Tag Name             | a001ecuversion     | productKpiRow             |
      | Alarm         | Alarms                   | Alarms Information                            | Product Name         | 6M2021             | alarmsRow                 |
      | Alarm         | History                  | Alarms History Information                    | Product Name         | 6M2021             | alarmsHistoryRow          |



  @mytest_7 @config @mytest @e2e
  Scenario Outline: Validate application version is visible
    When I click on "<tabName>" tab
    And I select the "<subTabName>" tab
    Then user should see app version

    Examples:
      | tabName       | subTabName                       |
      | Service       | Load Balancers                   |
      | Service       | Calculation Services             |
      | Service       | Receivers                        |
      | Machines      | Active Machines                  |
      | Machines      | Configured Machines              |
      | Tags          | Active Tags                      |
      | Tags          | Configured Machine Tags          |
      | Tags          | Configured Machine KPI Tags      |
      | Recalculation | Running                          |
      | Recalculation | Scheduled                        |
      | Recalculation | Plan                             |
      | Recalculation | History                          |
      | Config        | Product KPI Tags                 |
      | Config        | Machine Tags                     |
      | Config        | Product Measurement Tags         |
      | Config        | System Configuration             |
      | Alarm         | Alarms                           |
      | Alarm         | History                          |
     # | Alarm         | Alarms Info                      |



  @mytest_8 @config @mytest @e2e
  Scenario Outline: Verify total pages and records with items per page selection
    When I click on "<tabName>" tab
    And I select the "<subTabName>" tab
    Then user should see total pages and records are displayed "<dynamicId>"
    Then Verify records with items per page selection "<dynamicId>" after selecting "<option>"

    Examples:
      | tabName        | subTabName                         | dynamicId                 | option |
      | Service        | Load Balancers                     | LoadBalancerGrid          | 15     |
      | Service        | Calculation Services               | CalculatorGrid            | 30     |
      | Service        | Receivers                          | KafkaLagsGrid             | 100    |
      | Machines       | Active Machines                    | ActiveMachinesGrid        | 200    |
      | Tags           | Active Tags                        | ActiveTagsGrid            | 400    |
      | Tags           | Configured Machine KPI Tags        | KPITagsGrid               | 15     |
      | Tags           | Configured Machine Tags            | ConfiguredTagsGrid        | 30     |
      | Recalculation  | Plan                               | PlanGrid                  | 1000   |
      | Recalculation  | History                            | HistoryTabGrid            | 300    |
      | Config         | Product KPI Tags                   | ProductKPI                | 400    |
      | Config         | Machine Tags                       | MachineGrid               | 200    |
      | Config         | Product Measurement Tags           | ProductMeasurementGrid    | 15     |
      | Alarm          | Alarms                             | AlarmsGrid                | 30     |
      | Alarm          | History                            | AlarmHistoryGrid          | 200    |

#      | Recalculation  | Running                            | RunningMachineGrid        | 30     |
#      | Recalculation  | Scheduled                          | ScheduledMachineGrid      | 100    |
#      | Alarm          | Alarms Info                        | AlarmsInfoGrid            | 100    |
#      | Machines       | Configured Machines                | ConfiguredMachinesGrid    | 300    |



  @mytest_9 @config @mytest @e2e
  Scenario Outline: Verify live UTC clock is Active
    When I click on "<tabName>" tab
    And I select the "<subTabName>" tab
    Then Check live UTC clock is active

    Examples:
      | tabName       | subTabName                       |
      | Service       | Load Balancers                   |
      | Service       | Calculation Services             |
      | Service       | Receivers                        |
      | Machines      | Active Machines                  |
      | Machines      | Configured Machines              |
      | Tags          | Active Tags                      |
      | Tags          | Configured Machine Tags          |
      | Tags          | Configured Machine KPI Tags      |
      | Recalculation | Running                          |
      | Recalculation | Scheduled                        |
      | Recalculation | Plan                             |
      | Recalculation | History                          |
      | Config        | Product KPI Tags                 |
      | Config        | Machine Tags                     |
      | Config        | Product Measurement Tags         |
      | Config        | System Configuration             |
      | Alarm         | Alarms                           |
      | Alarm         | History                          |
     # | Alarm         | Alarms Info                      |


  @ @configmytest_10 @mytest @e2e
  Scenario Outline: Verify last refresh time update on re-fresh
    When I click on "<tabName>" tab
    And I select the "<subTabName>" tab
    Then user should see last refresh time for "<lastReloadId>"
    Then user clicks the refresh button for "<refreshBtnID>"
    Then user refreshes and verifies last refresh time

    Examples:
      | tabName        | subTabName                       | lastReloadId                        | refreshBtnID                         |
      | Service        | Load Balancers                   | lastReloadTimeForLoadBalancer       | onRefreshLoadBalancer()              |
      | Service        | Calculation Services             | lastReloadTimeForCalculator         | onRefreshForCalculator()             |
      | Service        | Receivers                        | lastReloadTimeForKafkaLags          | onRefreshKafkaLags()                 |
      | Machines       | Active Machines                  | lastReloadTimeForActiveMachines     | onRefreshForActiveMachines()         |
      | Machines       | Configured Machines              | lastReloadTimeForConfigured         | onRefreshForConfigured()             |
      | Tags           | Active Tags                      | lastReloadTimeForActiveTags         | onRefreshForActiveTags()             |
      | Tags           | Configured Machine Tags          | lastReloadTimeForProductTags        | onRefreshForConfiguredTags()         |
      | Tags           | Configured Machine KPI Tags      | lastReloadTimeForKPITags            | onRefreshForConfiguredKPITags()      |
      | Recalculation  | Running                          | lastReloadTimeForCalculator         | onRefreshForRunning()                |
      | Recalculation  | Scheduled                        | lastReloadTimeForScheduled          | onRefreshForScheduled()              |
      | Recalculation  | Plan                             | lastReloadTimeForPlan               | onRefreshForPlan()                   |
      | Recalculation  | History                          | lastReloadTimeForHistory            | OnfetchGridDataForHistory()          |
      | Config         | Product KPI Tags                 | lastReloadTimeForProductKpi         | onRefreshForProductKpi()             |
      | Config         | Machine Tags                     | lastReloadTimeForMachineTab         | onRefreshForMachineTab()             |
      | Config         | Product Measurement Tags         | lastReloadTimeForProductMeasurement | onRefreshForProductMeasurement()     |
      | Alarm          | Alarms                           | lastReloadTimeForAlarms             | onRefreshForActiveTags()             |
      | Alarm          | History                          | lastReloadTimeForAlarmsHistory      | OnfetchGridDataForAlarmsHistory()    |
      #| Alarm          | Alarms Info                      | lastReloadTimeForAlarmsInfo         | onRefreshForAlarmsInfo()             |


  @mytest_11 @mytest @e2e
  Scenario Outline: Verify Machine planning For Recalculation
    When I click on "Recalculation" tab
    And I select the "Plan" tab
    And user sets recalculation planning date as "<year>" and "<month>" and "<day>"
    And user selects planning time "<time>"
    When I click the filter icon of column "Serial Number" under heading "Select Machines for Data Re-Calculation"
    And I select filter operator "<operator>"
    And I enter filter value "<value>"
    And I click the Filter button
    Then Check machine "<value>" should not exist in file
    Then user marks the checkbox to set priority
    Then user selects Machine Recalculation priority as "<priority>"
    When I click on Add in Recalculation Queue button

    Examples:
      | year | month | day | time      | operator | value   | priority |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6H1563 | 4 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8L1573 | 5 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8M1620 | 10 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7H0161 | 8 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6H1632 | 10 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7J0181 | 4 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7H0152 | 5 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6H1616 | 4 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8M1605 | 6 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8N1679 | 9 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7K0197 | 6 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7R0259 | 9 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6L1968 | 8 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6H1607 | 3 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6K1925 | 8 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7H0165 | 5 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8N1674 | 6 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7J0180 | 3 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6J1771 | 4 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8J1506 | 8 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7N0232 | 6 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8M1630 | 6 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7P0251 | 9 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8N1687 | 7 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7P0250 | 10 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7J0179 | 5 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7L0216 | 4 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7N0226 | 9 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6H1647 | 7 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6L1977 | 6 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6H1612 | 7 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6H1595 | 10 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8H1338 | 9 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8N1680 | 9 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6L1953 | 10 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6H1593 | 8 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7J0189 | 10 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7M0217 | 7 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7P0252 | 5 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7H0159 | 9 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7P0243 | 3 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6L1961 | 7 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8N1658 | 6 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 8M1618 | 10 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6L1963 | 9 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 7K0201 | 3 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6K1920 | 3 |
      | 2018 | Jan | 1 | 12:00 AM | Equal | 6J1686 | 10 |

  @mytest_12 @mytest @e2e
  Scenario Outline: Verify planned machine is available in scheduled Tab
    When I click on "Recalculation" tab
    And I select the "Scheduled" tab
    When I click the filter icon of column "Serial Number" under heading "Scheduled Machines"
    And I select filter operator "Equal"
    And I enter filter value "6R2406"
    And I click the Filter button
    When I click the filter icon of column "User" under heading "Scheduled Machines"
    And I select filter operator "Equal"
    And I enter filter value "muhammad.faizan@bedm.pk"
    And I click the Filter button
    Then I verify machine with serial number "<serialNumber>" and time "<time>" exists in table "<rowXpath>"

    Examples:
      | serialNumber | time                   | rowXpath             |
      | 6R2406       | 01.08.2018 00:00:00	  | scheduledMachinesRow |


  @mytest_13 @mytest @e2e
  Scenario: Verify Machine Deletion from scheduled queue
    When I click on "Recalculation" tab
    And I select the "Scheduled" tab
    When I click the filter icon of column "Serial Number" under heading "Scheduled Machines"
    And I select filter operator "Equal"
    And I enter filter value "6R2406"
    And I click the Filter button
    When I click on the delete icon to delete a scheduled machine
    When user clicks on confirm delete button


  @mytest_14 @mytest @e2e
  Scenario Outline: Verify planned machine is available in running tab
    When I click on "Recalculation" tab
    And I select the "Running" tab
    When I click the filter icon of column "Serial Number" under heading "Running Machines"
    And I select filter operator "Equal"
    And I enter filter value "6J1831"
    And I click the Filter button
    When I click the filter icon of column "User" under heading "Running Machines"
    And I select filter operator "Equal"
    And I enter filter value "muhammad.faizan@bedm.pk"
    And I click the Filter button
    Then I verify machine with serial number "<serialNumber>" and time "<time>" exists in table "<rowXpath>"
    #Then I verify machine with serial number "<serialNumber>" and time "<time>" exists in table "<rowXpath>"

    Examples:
      | serialNumber | time                      | rowXpath             |
      | 6J1831       | 01.09.2025 00:00:00	 	 | runningMachinesRow   |


  @mytest_15 @mytest @e2e
  Scenario Outline: Verify recalculated machine is available in history tab
    When I click on "Recalculation" tab
    And I select the "History" tab
    When user selects machine "6N2139" from dropdown
    And Choose Recalculation Start Date [UTC] with "2025" "Sep" "20" for placeholder "Select Start Date Time"
    And Choose Recalculation Start Time [UTC] as "1:00 AM" for placeholder "Select Start Date Time"
    And Choose Recalculation End Date [UTC] with "2025" "Sep" "29" for placeholder "Select end Date Time"
    And Choose Recalculation End Time [UTC] as "1:00 PM" for placeholder "Select end Date Time"
    And I click on Fetch Recalculation History button
    When I click the filter icon of column "Scheduled Date Time [UTC]" under heading "Recalculation History"
    And I select filter operator "Equal"
    And I enter filter value "03.10.2025 14:50:47"
    And I click the Filter button
    Then I verify machine with serial number "<serialNumber>" and time "<time>" exists in table "<rowXpath>"
    Examples:
      | serialNumber | time                   | rowXpath       |
      | 6N2139       | 	03.10.2025 14:50:47	  | historyTabRow  |

  @tools_1 @e2e @regression @smoke @service
  Scenario: myRopa - Tools
#    Then user Verify the "Calculation Management Console" is displayed
    Then user clicks on the Machine
    Then user clicks on the Active Machines
    Then user compares the sliding windows
  @tools_1 @e2e @regression @smoke @service @service_loadbalancer1
  Scenario: myRopa - Tools
#    Then user Verify the "Calculation Management Console" is displayed
    Then user clicks on the Machine
    Then user clicks on the Active Machines
    Then user compares the sliding windows

  @tools_1 @e2e @regression @smoke @machienes
  Scenario: myRopa - Tools
    Then user Verify the "Calculation Management Console" is displayed
    Then user clicks on the Machine
    Then user clicks on the Active Machines
    Then user compares the sliding windows





