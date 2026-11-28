import javax.swing.SwingUtilities;

/** Variation 1: the next code is made with plain Java code (loops and char checks). */
public class EmployeeFormV1 extends EmployeeForm {

    public EmployeeFormV1() {
        super("Variation 1: standard code counter");
    }

    @Override
    protected String generateNextId(String lastId) {
        return SmartCounterV1.nextId(lastId);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EmployeeFormV1().setVisible(true));
    }
}