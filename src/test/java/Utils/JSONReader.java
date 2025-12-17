package Utils;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;

public class JSONReader {

    public static List<String> readMachineNamesFromResource(String resourcePath) {
        try (InputStream is = JSONReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new RuntimeException("Resource not found: " + resourcePath);
            }
            ObjectMapper mapper = new ObjectMapper();
            // Assuming JSON is an array of strings (machine names)
            return mapper.readValue(is, List.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read machine names from JSON: " + e.getMessage());
        }
    }
}
