//package helper;
//
//import Utils.DatabaseConnection;
//import Utils.GenericMethods;
//import Utils.PropertiesOperations;
//import com.microsoft.playwright.Page;
//
//import java.sql.Connection;
//import java.sql.PreparedStatement;
//import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.util.*;
//import com.influxdb.client.InfluxDBClient;
//import com.influxdb.client.InfluxDBClientFactory;
//import com.influxdb.client.QueryApi;
//import com.influxdb.query.FluxTable;
//
//
//import java.util.List;
////public  class Testqwe1 {
////
////
////}
//
//
//public class Testqwe {
//    public static void main(String[] args) {
//        // Create an object to handle the communication with InfluxDB.
//// (best practice tip: reuse the 'influxDB' instance when possible)
//        final String serverURL = "http://172.31.20.23:8086", username = "", password = "";
//        final InfluxDB influxDB = InfluxDBFactory.connect(serverURL, username, password);
//
//// Create a database...
//// https://docs.influxdata.com/influxdb/v1.7/query_language/database_management/
//        String databaseName = "NOAA_water_database";
//        influxDB.query(new Query("CREATE DATABASE " + databaseName));
//        influxDB.setDatabase(databaseName);
//
//// ... and a retention policy, if necessary.
//// https://docs.influxdata.com/influxdb/v1.7/query_language/database_management/
//        String retentionPolicyName = "one_day_only";
//        influxDB.query(new Query("CREATE RETENTION POLICY " + retentionPolicyName
//                + " ON " + databaseName + " DURATION 1d REPLICATION 1 DEFAULT"));
//        influxDB.setRetentionPolicy(retentionPolicyName);
//    }
//    }
//
//
////    static Testqwe tq = new Testqwe();
////
////
////    public static void main(String[] args) {
////        DatabaseConnection dbConnection = new DatabaseConnection();
////        Properties properties = dbConnection.loadProperties("data/db.properties");
//////        String sql_query = "SELECT * FROM \"Documents\".\"Documents\" d";
////        String queryKey = "ContactPersons1";  // This should be the key for your query in the properties file
//////        DatabaseConnection dbConnection = new DatabaseConnection();
//////        Properties properties = dbConnection.loadProperties("data/db.properties");
//////        String queryKey = "QueryKeyForDocuments";  // This should be the key for your query in the properties file
////
////        if (properties != null) {
////            Connection connection = dbConnection.createConnection(properties);
////
////            if (connection != null) {
////                System.out.println("PostgreSQL connection - Success");
////                List<String> lst = new ArrayList<>();
////
////                // Retrieve the query from the properties file using the key
////                String sql_query = properties.getProperty(queryKey);
////
////                if (sql_query != null && !sql_query.isEmpty()) {
////                    // Use try-with-resources to automatically close resources after processing
////                    try (
////                            PreparedStatement statement = connection.prepareStatement(sql_query);
////                            ResultSet colData = statement.executeQuery();
////                    ) {
////                        // Iterate through the ResultSet to process data
////                        while (colData.next()) {
////                            String tableName = colData.getMetaData().getTableName(1);  // Get the table name from the metadata
////                            if (tableName.equals("ContactPersons")) {
////                                // Call the method to process contact persons
////                                lst = DatabaseConnection.GetContactPersons(colData);
////                            } else if (tableName.equals("Documents")) {
////                                // Call the method to process document titles
////                                lst = DatabaseConnection.GetDocumentTitle(colData);
////                            }
////                        }
////                    } catch (SQLException e) {
////                        e.printStackTrace();
////                    }
////                } else {
////                    System.out.println("SQL query not found or empty.");
////                }
////
////                // Close the connection
////                dbConnection.closeConnection(connection);
////            } else {
////                System.out.println("Failed to make connection!");
////            }
////        }
////        else {
////                System.out.println("Failed to make connection!");
////            }
////        }
////
//////    public  void maiasdasd(){
//////        GenericMethods gm = new GenericMethods();
//////        String fileName="test-output/outputfiles/";
//////
////////        List<String> list1 = gm.readFromTextfile(fileName,"GridViewDocumentTitle");
//////        List<String> list1 = gm.readFromTextfile(fileName,"ListViewDocumentTitle");
//////        List<String> list2 = gm.readFromTextfile(fileName,"getDocumentsTitle");
//////        Testqwe tq=new Testqwe();
//////
//////        List<String> differenceList = tq.compareLists(list1,list2);
//////        System.out.println(differenceList);
//////        gm.writeinTxtFile(fileName+"TestqweGrid.txt",differenceList);
//////    }
//////        public static List<String> compareLists (List < String > list1, List < String > list2){
//////            List<String> list3 = new ArrayList<>();
//////
//////            for (String value : list1) {
//////                if (value.length() > 0) {
//////                    int a = value.length();
//////                    String str = value.trim();
//////                    if (!list2.contains(str)) {
//////                        list3.add(str);
//////                    }
//////                } else {
//////                    System.out.println("This is Null :" + value);
//////                }
//////            }
////////        for (String value : list2) {
////////            if (!list1.contains(value.trim())) {
////////                list3.add(value);
////////            }
////////        }
//////
//////
//////            return list3;
//////        }
//////        static List<String> compareSetsIgnoreSpaces (List < String > list)
//////        {
//////            Set<String> set1 = new HashSet<>(list);
//////            ;
//////            Set<String> trimmedSet = new HashSet<>();
//////            for (String s : set1) {
//////                trimmedSet.add(s.trim());
//////            }
//////            List<String> List = new ArrayList<>(trimmedSet);
//////            return List;
//////        }
//////        static List<String> Duplicates (List < String > list)
//////        {
//////            Set<String> uniqueElements = new HashSet<>();
//////            Set<String> duplicates = new HashSet<>();
//////
//////            for (String element : list) {
//////                if (!uniqueElements.add(element)) {
//////                    duplicates.add(element);
//////                }
//////            }
//////            List<String> List = new ArrayList<>(duplicates);
//////            return List;
//////        }
//////
//////        List<String> SetsDifference (List < String > list1, List < String > list2){
//////
//////            Set<String> set1 = new HashSet<>(list1);
//////            Set<String> set2 = new HashSet<>(list2);
//////            list1 = tq.compareSetsIgnoreSpaces(list1);
//////            list2 = tq.compareSetsIgnoreSpaces(list2);
//////            // Get the difference between the sets (set1 - set2)
//////            Set<String> difference = new HashSet<>(set2);
//////
//////            difference.removeAll(set1);
//////
//////            List<String> differenceList = new ArrayList<>(difference);
//////            return differenceList;
//////        }
//////    }
////}
