import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

public class dhaya {

    public static void main(String[] args) throws Exception {

        // Read JSON file
        String json = new String(Files.readAllBytes(Paths.get("input.json")));

        // ---------- STEP 1: extract k ----------
        Pattern kPattern = Pattern.compile("\"k\"\\s*:\\s*(\\d+)");
        Matcher kMatcher = kPattern.matcher(json);

        if (!kMatcher.find()) {
            throw new RuntimeException("k not found in JSON");
        }
        int k = Integer.parseInt(kMatcher.group(1));

        // ---------- STEP 2: extract roots ----------
        Pattern rootPattern = Pattern.compile(
            "\"(\\d+)\"\\s*:\\s*\\{\\s*\"base\"\\s*:\\s*\"(\\d+)\"\\s*,\\s*\"value\"\\s*:\\s*\"([^\"]+)\"\\s*\\}"
        );

        Matcher rootMatcher = rootPattern.matcher(json);

        List<Integer> xList = new ArrayList<>();
        List<BigInteger> yList = new ArrayList<>();

        while (rootMatcher.find()) {
            int x = Integer.parseInt(rootMatcher.group(1));
            int base = Integer.parseInt(rootMatcher.group(2));
            String value = rootMatcher.group(3);

            xList.add(x);
            yList.add(new BigInteger(value, base));
        }

        // ---------- STEP 3: sort by x ----------
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < xList.size(); i++) order.add(i);

        order.sort(Comparator.comparingInt(xList::get));

        // ---------- STEP 4: Lagrange interpolation at x = 0 ----------
        BigInteger c = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            int xi = xList.get(order.get(i));
            BigInteger yi = yList.get(order.get(i));

            BigInteger term = yi;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    int xj = xList.get(order.get(j));
                    term = term.multiply(BigInteger.valueOf(-xj))
                               .divide(BigInteger.valueOf(xi - xj));
                }
            }
            c = c.add(term);
        }

        System.out.println("Constant c = " + c);
    }
}