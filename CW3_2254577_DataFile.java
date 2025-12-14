import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class CW3_2254577_DataFile {
    private final File file;

    public CW3_2254577_DataFile(String file) throws FileNotFoundException {
        this.file = new File(file);
        //throw file's error
        if (!this.file.exists()) {
            throw new FileNotFoundException("Unable to find input file: " + file);
        }
        if (this.file.isDirectory()) {
            throw new RuntimeException("Input file cannot be a directory: " + file);
        }
    }

    //scan data for branch rectangle
    public Map<String, Double> Category() throws FileNotFoundException {
        Map<String, Double> category = new HashMap<>();
        try {
            Scanner input = new Scanner(file);
            input.nextLine();
            input.nextLine();
            while (input.hasNextLine()) {
                String line = input.nextLine();
                //throw error of format
                if (!line.contains(" ")) {
                    throw new NumberFormatException();
                }
                String[] keyAndValue = line.split(" ");
                String item = "";
                for (int i = 0; i < keyAndValue.length - 1; i++) {
                    item += " " + keyAndValue[i];
                }
                item = item.trim();
                double value = Double.parseDouble(keyAndValue[keyAndValue.length - 1]);
                //throw error of value
                if (value <= 0) {
                    throw new NumberFormatException();
                }
                category.put(item, value);
            }
            input.close();
        } catch (FileNotFoundException e) {
            throw new FileNotFoundException("Unable to find input file: " + file);
        } catch (NumberFormatException e) {
            throw new NumberFormatException("File format is incorrect");
        }
        return category;
    }

    //scan data for main rectangle
    public Map<String, Double> Label() throws FileNotFoundException {
        Map<String, Double> label = new HashMap<>();
        Map<String, Double> category = Category();
        try {
            Scanner input = new Scanner(file);
            input.nextLine();
            String labelString = input.nextLine();
            //get the value of title
            double num = 0;
            for (double temp : category.values()) {
                num += temp;
            }
            label.put(labelString, num);
            input.close();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        return label;
    }

    //scan the title of the diagram
    public String Title() {
        String title;
        try {
            Scanner input = new Scanner(file);
            title = input.nextLine();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        return title;
    }
}