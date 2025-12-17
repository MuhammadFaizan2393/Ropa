package Utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UserData {
    public static List<String[]> getUsers(String filePath) throws IOException {
        List<String[]> users = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(filePath));
        String line;
        while ((line = br.readLine()) != null) {
            String[] user = line.split(",");
            users.add(user);
        }
        br.close();
        return users;
    }
}
