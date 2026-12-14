/** Standalone regression tests; no database or external test library required. */
public final class CounterTest {
    public static void main(String[] args) {
        String[][] cases = {
            {null, "EMP-0001"}, {"", "EMP-0001"},
            {"EMP-0001", "EMP-0002"}, {"0023", "0024"},
            {"333ZZ", "334ZZ"}, {"ABC145DEF", "ABC146DEF"},
            {"001ABC123XYZ", "001ABC124XYZ"},
            {"AA33CC44EZ003", "AA33CC44EZ004"},
            {"999", "1000"}, {"ABC", "ABC1"},
            {"EMP-0099", "EMP-0100"}, {"A999Z", "A1000Z"},
            {"0000", "0001"}, {"9", "10"},
            {"999999999999999999999999999999", "1000000000000000000000000000000"}
        };
        IdGenerator[] generators = {SmartCounterV1::nextId, SmartCounterV2::nextId};
        int passed = 0;
        for (int v = 0; v < generators.length; v++) {
            for (String[] c : cases) {
                String actual = generators[v].nextId(c[0]);
                if (!c[1].equals(actual))
                    throw new AssertionError("V" + (v + 1) + " input=" + c[0]
                            + " expected=" + c[1] + " actual=" + actual);
                passed++;
            }
        }
        System.out.println("PASS: " + passed + " counter assertions.");
    }
}
