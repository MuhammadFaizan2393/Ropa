package Utils;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;



public class GenericMethods {
//    private final Page page;
//
//    public PlaywrightHelper(Page page) {
//        this.page = page;
//    }

    public String extractNumber(String input, int index) {
        // Split the input string by spaces
        String[] parts = input.split(" ");

        // Return the part at the specified index
        if (index >= 0 && index < parts.length) {
            return parts[index];
        }
        return "";
    }


    public List<String> symetricDifference(List<String> value1, List<String> value2) {

        List<String> lst1 = new ArrayList<>(value1);
        List<String> lst2 = new ArrayList<>(value2);

//        lst1.removeAll(value2);
        lst2.removeAll(lst1);

//        List<String> symmetricDifference = new ArrayList<>(lst2);
//        symmetricDifference.addAll(lst2);

        return lst2;
    }
    public List<String> readFromTextfile(String filePath,String fileName) {
        List<String> value= new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath+fileName+".txt"))) {
            String line;

            while ((line = br.readLine()) != null) {
                value.add(line);
                System.out.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return value;
    }
    public void createDirectoryIfNotExists(String dirPath) {
        Path path = Paths.get(dirPath);

        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                System.out.println("Directory created: " + dirPath);
            } else {
                System.out.println("Directory already exists: " + dirPath);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void writeinTxtFile(String fileName,List<String> value) {
        File file = new File(fileName);
        try {
                if (!file.exists()) {
                    try {
                        file.createNewFile();
                        System.out.println("File created: " + fileName);
                    } catch (IOException e) {
                        System.out.println("An error occurred while creating the file.");
                        e.printStackTrace();
                    }
                } else {
                    file.createNewFile();
                }
        }catch (IOException e) {
            System.out.println("An error occurred while clearing file.");
            e.printStackTrace();
        }
        // Write to the file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (String item : value) {
                writer.write(item.trim());
                writer.newLine();
            }
            System.out.println("Content written to file successfully.");
        } catch (IOException e) {
            System.out.println("An error occurred while writing to the file.");
            e.printStackTrace();
        }

    }
    public List<String> Duplicates(List<String> list)
    {
        Set<String> uniqueElements = new HashSet<>();
        Set<String> duplicates = new HashSet<>();

        for (String element : list) {
            if (!uniqueElements.add(element)) {
                duplicates.add(element);
            }
        }
        List<String> List = new ArrayList<>(duplicates);
        return List;
    }

    public List<String> SetsDifference(List<String> list1, List<String> list2) {

        Set<String> set1 = new HashSet<>(list1);
        Set<String> set2 = new HashSet<>(list2);
        // Get the difference between the sets (set1 - set2)
        Set<String> difference = new HashSet<>(set2);

        difference.removeAll(set1);

        List<String> differenceList = new ArrayList<>(difference);
        return differenceList                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       ;
    }

}