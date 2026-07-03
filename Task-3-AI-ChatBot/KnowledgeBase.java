import java.io.*;
import java.util.HashMap;

public class KnowledgeBase {

    public HashMap<String, String> loadResponses() {

        HashMap<String, String> data = new HashMap<>();

        try {

            BufferedReader br = new BufferedReader(new FileReader("responses.txt"));

            String line;

            while ((line = br.readLine()) != null) {

                String[] parts = line.split("=");

                if (parts.length == 2) {

                    data.put(parts[0].trim(), parts[1].trim());

                }
            }

            br.close();

        } catch (Exception e) {

            System.out.println("File not found.");

        }

        return data;

    }

}