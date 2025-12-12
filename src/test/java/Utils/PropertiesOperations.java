package Utils;

import org.apache.commons.lang.StringUtils;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

public class PropertiesOperations {

    static Properties prop = new Properties();

    public static String getPropertyValueByKey(String key) throws Exception {
        String PropFilePath = System.getProperty("user.dir") + "/src/test/resources/data/config.properties";
        FileInputStream fis = new FileInputStream(PropFilePath);
        prop.load(fis);
        String value = prop.get(key).toString();

        if (StringUtils.isEmpty(value)) {
            throw new Exception("Value is not Specified For Key" + key + "in properties file");
        }
        return value;
    }

    public static String getPropertyValueByKey(String fileName, String key) {

        String value = null;
        try {
            String PropFilePath = System.getProperty("user.dir") + "/src/test/resources/data/" + fileName + ".properties";
            FileInputStream fis = new FileInputStream(PropFilePath);
            prop.load(fis);
            value = prop.get(key).toString();
        } catch (Exception e) {
            throw new RuntimeException("Error: " + e);
        }
        if (StringUtils.isEmpty(value)) {
            throw new RuntimeException("Value is not Specified For Key" + key + "in properties file");
        }
        return value;
    }


    public static void setPropertyValueByKey(String fileName, String key, String value) {
        String PropFilePath = System.getProperty("user.dir") + "/src/test/resources/data/" + fileName + ".properties";
        try (FileOutputStream fos = new FileOutputStream(PropFilePath)) {
            prop.setProperty(key, value);
            prop.store(fos, "Updated property value for key: " + key);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public static List<String> ReadDocumentTitlesFromPropertiesFile(String filename) {
        List<String> lst=new ArrayList<>();
        String value = null;
        try {
            String PropFilePath = System.getProperty("user.dir") + "/src/test/resources/data/" + filename + ".properties";
            FileInputStream fis = new FileInputStream(PropFilePath);
            prop.load(fis);
            for (int i = 0; i < prop.size(); i++) {
                String lstGridView = prop.getProperty("DocumentName" + (i + 1));
                lst.add(lstGridView);
            }

//            value = prop.get().toString();
        } catch (Exception e) {
            throw new RuntimeException("Error: " + e);
        }
//        if (StringUtils.isEmpty(value)) {
//            throw new RuntimeException("Value is not Specified For Keyin properties file");
//        }
        return lst;

    }
    private void writePropertiesToFile(Properties properties, String fileName) {
        try (FileOutputStream fileOut = new FileOutputStream(fileName)) {
            properties.store(fileOut, "Database Query Output");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static Map<String, String> loadPropertiesAsMap(String filePath) {
        Properties props = new Properties();
        Map<String, String> map = new HashMap<>();
        try (FileInputStream fis = new FileInputStream(filePath)) {
            props.load(fis);
            for (String name : props.stringPropertyNames()) {
                map.put(name, props.getProperty(name));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return map;
    }
}

