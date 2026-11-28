public class SmartCounterV1 {

    public static String nextId(String last) {
        if (last == null || last.isEmpty()) return "EMP-0001"; // empty table seed

        char[] c = last.toCharArray();

        // find the end of the LAST digit run
        int end = c.length - 1;
        while (end >= 0 && !Character.isDigit(c[end])) end--;
        if (end < 0) return last + "1";          // no digits at all

        // find the start of that run
        int start = end;
        while (start > 0 && Character.isDigit(c[start - 1])) start--;

        // add 1 with carry
        int i = end;
        boolean carry = true;
        while (i >= start && carry) {
            if (c[i] == '9') { c[i] = '0'; i--; }
            else             { c[i]++; carry = false; }
        }

        String result = new String(c);
        if (carry) {                              // e.g. 999 -> 1000
            result = result.substring(0, start) + "1" + result.substring(start);
        }
        return result;
    }

    public static void main(String[] args) {
        String[] tests = {"0023", "333ZZ", "ABC145DEF", "001ABC123XYZ", "AA33CC44EZ003", "999", "ABC"};
        for (String t : tests) {
            System.out.println(t + " -> " + nextId(t));
        }
    }
}