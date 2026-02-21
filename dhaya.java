import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

public class dhaya {

    public static void main(String[] args) throws Exception {

        String json = new String(Files.readAllBytes(Paths.get("input1.json")));

        // Extract k
        Matcher km = Pattern.compile("\"k\"\\s*:\\s*(\\d+)").matcher(json);
        km.find();
        int k = Integer.parseInt(km.group(1));

        // Extract points
        Pattern p = Pattern.compile(
            "\"(\\d+)\"\\s*:\\s*\\{\\s*\"base\"\\s*:\\s*\"(\\d+)\"\\s*,\\s*\"value\"\\s*:\\s*\"([^\"]+)\"\\s*\\}"
        );

        Matcher m = p.matcher(json);

        List<Integer> x = new ArrayList<>();
        List<BigInteger> y = new ArrayList<>();

        while (m.find()) {
            x.add(Integer.parseInt(m.group(1)));
            y.add(new BigInteger(m.group(3), Integer.parseInt(m.group(2))));
        }

        // Sort by x
        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < x.size(); i++) idx.add(i);
        idx.sort(Comparator.comparingInt(x::get));

        BigInteger c = BigInteger.ZERO;

        // Lagrange at x = 0
        for (int i = 0; i < k; i++) {
            BigInteger term = y.get(idx.get(i));
            int xi = x.get(idx.get(i));

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    int xj = x.get(idx.get(j));
                    term = term.multiply(BigInteger.valueOf(-xj))
                               .divide(BigInteger.valueOf(xi - xj));
                }
            }
            c = c.add(term);
        }

        System.out.println("Constant c = " + c);
    }
}
