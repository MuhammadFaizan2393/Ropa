package Utils;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ResultWriter {
    private static final List<String[]> errors = new ArrayList<>();

    public static void clearErrors() {
        errors.clear();
    }

    public static void writeError(String machine, String message) {
        errors.add(new String[]{machine, message});
    }

    public static void saveToFile(String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.append("Machine,Error\n");
            for (String[] error : errors) {
                writer.append(error[0]).append(",").append(error[1]).append("\n");
            }
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
