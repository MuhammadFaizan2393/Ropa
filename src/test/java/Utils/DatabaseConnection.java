package Utils;


import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.io.InputStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DatabaseConnection {
    GenericMethods gm=new GenericMethods();
    public static void createPostgreConnection(String[] args) {
        DatabaseConnection dbConnection = new DatabaseConnection();
        Properties properties = dbConnection.loadProperties("data/db.properties");

        if (properties != null) {
            Connection connection = dbConnection.createConnection(properties);

            if (connection != null) {
//                String query = "SELECT * FROM \"Documents\".\"Documents\" d";
                System.out.println("PostgreSQL connection - Success");
//                dbConnection.executeQuery(connection, query);
//                dbConnection.closeConnection(connection);
            } else {
                System.out.println("Failed to make connection!");
            }
        }
    }
    public void QueryDatabase(String Query) {
        DatabaseConnection dbConnection = new DatabaseConnection();
        Properties properties = dbConnection.loadProperties("data/db.properties");

        if (properties != null) {
            Connection connection = dbConnection.createConnection(properties);

            if (connection != null) {
              System.out.println("PostgreSQL connection - Success");
                String query = properties.getProperty(Query);
//                String query = "SELECT * FROM \"Documents\".\"Documents\" d";
                List<String> ColData = dbConnection.executeQuery(connection, query);
                gm.writeinTxtFile("test-output/outputfiles/"+Query+".txt",ColData);
                dbConnection.closeConnection(connection);
            } else {
                System.out.println("Failed to make connection!");
            }
        }
    }

    private Properties loadProperties(String propFileName) {
        Properties properties = new Properties();
        InputStream inputStream = null;

        try {
            inputStream = getClass().getClassLoader().getResourceAsStream(propFileName);

            if (inputStream != null) {
                properties.load(inputStream);
            } else {
                throw new RuntimeException("Property file '" + propFileName + "' not found in the classpath");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeInputStream(inputStream);
        }

        return properties;
    }

    private Connection createConnection(Properties properties) {
        Connection connection = null;

        try {
            String url = properties.getProperty("url");
            String user = properties.getProperty("username");
            String password = properties.getProperty("password");
            String driver = properties.getProperty("driver");

            Class.forName(driver);
            connection = DriverManager.getConnection(url, user, password);

            if (connection != null) {
                System.out.println("Connected to the database!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return connection;
    }

//    private Properties executeQuery(Connection connection, String query) {
//        PreparedStatement preparedStatement = null;
//        ResultSet resultSet = null;
//        Properties outputProperties = new Properties();
//
//        try {
//            preparedStatement = connection.prepareStatement(query);
//            resultSet = preparedStatement.executeQuery();
//
//            // Process the results
//            int i = 1;
//            while (resultSet.next()) {
//                if(resultSet.getString("MyRopaDocumentName")!=null){
//                String name = resultSet.getString("MyRopaDocumentName");
//                outputProperties.setProperty("DocumentName" + i, name);
//                i++;}else {
//                    outputProperties.setProperty("DocumentName" + i, "Null");
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            closeResultSet(resultSet);
//            closePreparedStatement(preparedStatement);
//        }
//        return outputProperties;
//    }

    private List<String> executeQuery(Connection connection, String query) {
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        Properties outputProperties = new Properties();
        List<String> lst=new ArrayList<>();
        try {
            preparedStatement = connection.prepareStatement(query);
            resultSet = preparedStatement.executeQuery();

            // Process the results
            int i = 1;

            while (resultSet.next()) {
                if(resultSet.getString("MyRopaDocumentName")!=null) {
                    String name = resultSet.getString("MyRopaDocumentName");
                    lst.add(name);
//                outputProperties.setProperty("DocumentName" + i, name);
//                    gm.writeinTxtFile()
                }else{
                    lst.add("Null");
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeResultSet(resultSet);
            closePreparedStatement(preparedStatement);
        }
        return lst;
    }

    private void closeInputStream(InputStream inputStream) {
        try {
            if (inputStream != null) {
                inputStream.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void closeConnection(Connection connection) {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void closePreparedStatement(PreparedStatement preparedStatement) {
        try {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void closeResultSet(ResultSet resultSet) {
        try {
            if (resultSet != null) {
                resultSet.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
