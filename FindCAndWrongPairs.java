import java.io.FileReader;
import java.util.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class FindCAndWrongPairs {

    // Convert "value" string from given base into decimal
    static long convertToDecimal(String value, int base) {
        return Long.parseLong(value, base);
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java -cp .;json-simple-1.1.1.jar FindCAndWrongPairs <testcases.json>");
            return;
        }

        String filePath = args[0];
        JSONParser parser = new JSONParser();

        try (FileReader reader = new FileReader(filePath)) {
            JSONObject all = (JSONObject) parser.parse(reader);

            // Loop over all testcases in JSON
            for (Object tname : all.keySet()) {
                String testName = (String) tname;
                JSONObject testcase = (JSONObject) all.get(testName);
                JSONObject keys = (JSONObject) testcase.get("keys");

                long n = Long.parseLong(keys.get("n").toString());
                long k = Long.parseLong(keys.get("k").toString());

                System.out.println("==== " + testName + " ====");

                // Store converted values
                Map<String, Long> decimalMap = new LinkedHashMap<>();

                for (Object kid : testcase.keySet()) {
                    String key = (String) kid;
                    if (key.equals("keys")) continue;

                    JSONObject obj = (JSONObject) testcase.get(key);
                    int base = Integer.parseInt(obj.get("base").toString());
                    String valStr = obj.get("value").toString();
                    long dec = convertToDecimal(valStr, base);

                    decimalMap.put(key, dec);
                }

                // Wrong (x,y) pairs check
                List<String> wrongPairs = new ArrayList<>();
                List<Long> values = new ArrayList<>(decimalMap.values());
                for (int i = 0; i < values.size(); i++) {
                    for (int j = i + 1; j < values.size(); j++) {
                        if (Objects.equals(values.get(i), values.get(j))) {
                            wrongPairs.add("(" + i + "," + j + ")");
                        }
                    }
                }

                if (wrongPairs.isEmpty()) {
                    System.out.println("No wrong (x,y) pairs.");
                } else {
                    System.out.println("Wrong pairs: " + wrongPairs);
                }

                // Frequency of c values
                Map<Long, Integer> freq = new HashMap<>();
                for (long v : values) {
                    freq.put(v, freq.getOrDefault(v, 0) + 1);
                }

                List<Long> commonC = new ArrayList<>();
                for (Map.Entry<Long, Integer> e : freq.entrySet()) {
                    if (e.getValue() >= k) {
                        commonC.add(e.getKey());
                    }
                }

                if (commonC.isEmpty()) {
                    System.out.println("No common value of c found with frequency >= " + k);
                } else {
                    System.out.println("Common c values with frequency >= " + k + ": " + commonC);
                }

                System.out.println();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
