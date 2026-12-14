import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Centralized format and business-rule validation for employee records. */
public final class EmployeeValidator {
    private EmployeeValidator() {}

    public static boolean email(String s) {
        return s != null && s.length() <= 80 &&
            s.matches("[A-Za-z0-9_+%-]+(?:\\.[A-Za-z0-9_+%-]+)*@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)+");
    }

    public static boolean mobile(String s) {
        return blank(s) || s.replaceAll("[ -]", "").matches("(?:09|\\+639|639)[0-9]{9}");
    }

    public static boolean governmentId(String s, int... lengths) {
        if (blank(s)) return true;
        if (!s.matches("[0-9]+(?:[ -][0-9]+)*")) return false;
        String digits = s.replaceAll("[ -]", "");
        for (int length : lengths) if (digits.length() == length) return true;
        return false;
    }

    public static boolean blank(String s) { return s == null || s.trim().isEmpty(); }

    public static BigDecimal salary(String s) {
        if (blank(s)) return BigDecimal.ZERO;
        if (!s.matches("(?:[0-9]+|[0-9]{1,3}(?:,[0-9]{3})+)(?:\\.[0-9]{1,2})?"))
            throw new IllegalArgumentException("Salary must be non-negative with at most two decimal places.");
        BigDecimal value = new BigDecimal(s.replace(",", ""));
        if (value.compareTo(new BigDecimal("99999999.99")) > 0)
            throw new IllegalArgumentException("Salary exceeds the database limit.");
        return value;
    }

    public static LocalDate date(String s) {
        if (blank(s)) return null;
        if (!s.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))
            throw new IllegalArgumentException("Use yyyy-mm-dd.");
        LocalDate d = LocalDate.parse(s);
        if (d.getYear() < 1000 || d.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Date must be valid and not in the future.");
        return d;
    }
}
