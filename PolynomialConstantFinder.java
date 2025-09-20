import com.google.gson.*;
import java.io.*;
import java.math.BigInteger;
import java.util.*;

public class PolynomialConstantFinder {

    public static void main(String[] args) throws Exception {
        Gson gson = new Gson();
        JsonObject case1 = gson.fromJson(new FileReader("testcase1.json"), JsonObject.class);
        JsonObject case2 = gson.fromJson(new FileReader("testcase2.json"), JsonObject.class);
        System.out.println(findConstant(case1));
        System.out.println(findConstant(case2));
    }

    private static BigInteger findConstant(JsonObject input) {
        int k = input.getAsJsonObject("keys").get("k").getAsInt();
        List<BigInteger> xVals = new ArrayList<>();
        List<BigInteger> yVals = new ArrayList<>();

        for (Map.Entry<String, JsonElement> entry : input.entrySet()) {
            if (entry.getKey().equals("keys")) continue;
            JsonObject rootObj = entry.getValue().getAsJsonObject();
            int base = Integer.parseInt(rootObj.get("base").getAsString());
            String rawValue = rootObj.get("value").getAsString();
            xVals.add(new BigInteger(entry.getKey()));
            yVals.add(new BigInteger(rawValue, base));
        }

        return interpolateAtZero(xVals, yVals, k);
    }

    private static BigInteger interpolateAtZero(List<BigInteger> xVals, List<BigInteger> yVals, int k) {
        BigInteger constant = BigInteger.ZERO;
        for (int i = 0; i < k; i++) {
            BigInteger xi = xVals.get(i);
            BigInteger yi = yVals.get(i);
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                BigInteger xj = xVals.get(j);
                numerator = numerator.multiply(xj.negate());
                denominator = denominator.multiply(xi.subtract(xj));
            }
            constant = constant.add(yi.multiply(numerator).divide(denominator));
        }
        return constant;
    }
}
