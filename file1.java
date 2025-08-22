import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.math.BigInteger;
import java.util.*;

public class SecretSharing {

    // Function to decode base encoded value into BigInteger
    public static BigInteger decodeValue(String value, int base) {
        return new BigInteger(value, base);
    }

    // Function to apply Lagrange Interpolation and find f(0)
    public static BigInteger lagrangeInterpolation(List<int[]> points, int k) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger xi = BigInteger.valueOf(points.get(i)[0]);
            BigInteger yi = BigInteger.valueOf(points.get(i)[1]);

            BigInteger term = yi;
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger xj = BigInteger.valueOf(points.get(j)[0]);
                    BigInteger numerator = xj.negate(); // (0 - xj)
                    BigInteger denominator = xi.subtract(xj);
                    term = term.multiply(numerator).divide(denominator);
                }
            }
            result = result.add(term);
        }
        return result;
    }

    public static void main(String[] args) {
        try {
            // Read JSON file (change file path accordingly)
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new File("input.json"));

            int n = root.get("keys").get("n").asInt();
            int k = root.get("keys").get("k").asInt();

            // Store decoded points
            List<int[]> points = new ArrayList<>();

            Iterator<String> fields = root.fieldNames();
            while (fields.hasNext()) {
                String field = fields.next();
                if (field.equals("keys")) continue;

                int x = Integer.parseInt(field);
                int base = root.get(field).get("base").asInt();
                String value = root.get(field).get("value").asText();

                BigInteger yDecoded = decodeValue(value, base);
                // Store as int[], but can store BigInteger if values are huge
                points.add(new int[]{x, yDecoded.intValue()});
            }

            // Sort points by x
            points.sort(Comparator.comparingInt(a -> a[0]));

            // Take first k points
            List<int[]> selectedPoints = points.subList(0, k);

            // Compute secret
            BigInteger secret = lagrangeInterpolation(selectedPoints, k);
            System.out.println("Secret (C) = " + secret);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}