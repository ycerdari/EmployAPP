import javax.swing.SwingUtilities;

/** Variation 2: the next code is made with a regular expression (Pattern and Matcher). */
public class EmployeeFormV2 extends EmployeeForm {

    public EmployeeFormV2() {
        super("Variation 2: regex code counter");
    }

    @Override
    protected String generateNextId(String lastId) {
        return SmartCounterV2.nextId(lastId);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EmployeeFormV2().setVisible(true));
    }
}




