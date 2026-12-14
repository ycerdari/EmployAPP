/** Generates the next employee code from the last assigned code. */
@FunctionalInterface
public interface IdGenerator {
    String nextId(String lastId);
}
