package Utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import helper.KPIData;

import java.io.File;

import java.util.List;

public class JsonWriterUtil {
    public static void writeKPIsToJson(List<KPIData> kpis, String filePath) {
        try {
            File file = new File(filePath);
            File parentDir = file.getParentFile();

            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs(); // Create directories if they don't exist
            }

            ObjectMapper mapper = new ObjectMapper();
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, kpis);

            System.out.println("✅ JSON written to: " + filePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
