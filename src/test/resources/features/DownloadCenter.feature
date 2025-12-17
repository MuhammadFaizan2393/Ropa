@download_center @e2e
Feature: myROPA - Download Center

  Background:
    Given user launched "myropa_com" application
    When user logged in the app using username "username" and password "password"
    Then user clicks on the Login button
    Then user should be able to log in
    Then user verify the myROPA Logo is displayed on Home Page
    Then user verify the in left Menu "DownloadCenter" is displayed
    Then user clicks on Download center from Left menu
    Then user lands on Download Center page

#    """
#    In these steps, Worked on the Session maintaining for the Executions
#    """
#  @youChanges
#  Scenario: Login Modules
#    Given user launched "myropa_top" application
#    When user logged in the app using username "username" and password "password"
#    Then user clicks on the Login button yoyo
#    Then user should be able to log in

  @ts_mR_dc_01_001 @e2e @regression @smoke @download_center1
  Scenario: myRopa - Download Center screen Verifications - Tree
    Then user Verify the "PRODUCTS" is displayed
    Then user Verify the "Potato harvester" is displayed
    Then user Verify the "DOCUMENT TYPE" is displayed
    Then user Verify the "Potato harvester" is displayed
    Then user Verify the "Beet harvester" is displayed


  @ts_mR_dc_01_002 @e2e
  Scenario: myRopa - Download Center screen Verifications - Potato Technology - Tree
    Then user verify the Search bar is displayed
    Then user Verify the "PRODUCTS" is displayed
    Then user Verify the "Clear filters" is displayed
    Then user Verify the "Potato Technology" is displayed
    Then user Verify the "Potato harvester" is displayed
    Then user Verify the "Keiler 2 RK21" is displayed
    Then user Verify the "Keiler 2 RK22" is displayed

  @ts_mR_dc_01_003 @e2e
  Scenario: myRopa - Download Center screen Verifications- Sugar Beet Technology - Tree
    Then user Verify the "PRODUCTS" is displayed
    Then user Verify the "SUGAR BEET TECHNOLOGY" is displayed
    Then user Verify the "Beet harvester" is displayed
    Then user Verify the "Tiger 6" is displayed

  @ts_mR_dc_01_004 @e2e
  Scenario: myRopa - Download Center screen details Verification - Document Type - Tree
    Then user Verify the "DOCUMENT TYPE" is displayed
    Then user Verify the "Media" is displayed
    Then user Verify the "Sales" is displayed
    Then user Verify the "Service" is displayed

  @ts_mR_dc_01_005 @e2e
  Scenario: myRopa - Download Center Language Selection - Drop Down List
    Then user Verify the toggle language dropdown is visible and clickable
    Then user Verify the toggle language dropdown is clicked
#    Then user verify the "language" is displayed as "English"
    Then user verify the "Česky" is displayed
    Then user verify the "Dansk" is displayed
    Then user verify the "Deutsch" is displayed
    Then user verify the "English" is displayed
    Then user verify the "Español" is displayed
    Then user verify the "Français" is displayed
    Then user verify the "Magyar" is displayed
    Then user verify the "Nederlands" is displayed
    Then user verify the "Polski" is displayed
    Then user verify the "Português" is displayed
    Then user verify the "Русский" is displayed
    Then user verify the "العربية" is displayed
#    Then user verify the "All" is displayed

  @ts_mR_dc_01_006 @e2e
  Scenario: myRopa - Download Center Language Selection - Drop Down List
    Then user Verify the toggle language dropdown is visible and clickable
    Then user Verify the toggle language dropdown is clicked
    Then user verify the "English" is displayed
    Then user selects the language as "English"
    Then user can see the total num of documents displayed are "English_Documents_count" on "DownloadCenter" Screen

  @ts_mR_dc_01_007 @e2e @PDF
  Scenario: myRopa - Document buttons functionality check
#    Then user Verify the toggle language dropdown is visible and clickable
    Then user selects the language as "Italiano"
    Then user clicks on the first document
    Then assert user is able to see the Preview document button
    Then assert user is able to see the Download document button
    Then user verify the document is of PDF type
#    Then assert the title of the "FirstItalianDoc" is visible in "DownloadCenter"
#    Then user clicks on preview document button
#    Then user is able to see document previewer
#    Then user is able to see the document


  @ts_mR_dc_01_008 @e2e @listview @download_center1
  Scenario: myRopa - Listviewop
    Then user clicks on the List view
    Then user Verify the toggle language dropdown is clicked
    Then user is able to select "All" from dropdown
    Then user verify "TITLE" column
    Then user verify "PRODUCT" column
    Then user verify "LANGUAGE" column
    Then user verify "TYPE" column
    Then user verify "FILE SIZE" column
#    Then verify document count
    Then user verfiy the document count total pages "51"
    Then user goes to the next page
#    Then user verfiy the document count on current page
#    Then user goes to the next page
    #    Then user verify "Title" column
#    Then user verify "Product" column
#    Then user verify "Document type" column
#    Then user clears the Product filter
#    Then user clears the Document type filter
#    Then count the rows in the page 1

  @ts_mR_dc_01_009 @e2e @listview @download_center1
  Scenario: myRopa - Grid view
    Then user clicks on the grid view
    Then user scroll down untill bottom of the page reached
    Then user verify the end of the page is displayed
    Then user should not be able to scroll down
    Then user picks the "GridViewDocumentTitle" for every document on grid view
    Then user is able to connect the postgre SQL
    Then user gets data from "getDocumentsTitle" table from postgreSQL
    Then comparing the documents titles from "GridViewDocumentTitle" to "getDocumentsData"

  @ts_mR_dc_01_0010 @e2e @GridView @download_center1
  Scenario: myRopa - List View
    Then user clicks on the List view
    Then user picks the "ListViewDocumentTitle" for every document
    Then user is able to connect the postgre SQL
    Then user gets data from "getDocumentsTitle" table from postgreSQL
    Then comparing the documents titles from "ListViewDocumentTitle" to "getDocumentsTitle"

  @ts_mR_dc_01_0011 @e2e @listview @download_center1
  Scenario: myRopa - Verification and validation of results
    Then user clicks on the List view
    Then user verify the Search bar is displayed
    Then user clicks on Search bar
    Then user reads the "diffDbmyRopaTitle" file and search in List view


