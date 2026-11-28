import java.math.BigInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SmartCounterV2 {

    // last run of digits, followed only by non-digits until the end
    private static final Pattern LAST_NUMBER = Pattern.compile("(\\d+)(\\D*)$");

    public static String nextId(String last) {
        if (last == null || last.isEmpty()) return "EMP-0001"; // empty table seed

        Matcher m = LAST_NUMBER.matcher(last);
        if (!m.find()) return last + "1";            // no digits at all

        String digits = m.group(1);
        String incremented = new BigInteger(digits).add(BigInteger.ONE).toString();

        // restore leading zeros: 0023 -> 24 -> 0024 (but 999 -> 1000 stays as is)
        if (incremented.length() < digits.length()) {
            incremented = "0".repeat(digits.length() - incremented.length()) + incremented;
        }

        return last.substring(0, m.start(1)) + incremented + m.group(2);
    }

    public static void main(String[] args) {
        String[] tests = {"0023", "333ZZ", "ABC145DEF", "001ABC123XYZ", "AA33CC44EZ003", "999", "ABC"};
        for (String t : tests) {
            System.out.println(t + " -> " + nextId(t));
        }
    }
}