import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Interactive, database-independent tester for both counter variations. */
public final class CounterTesterPanel extends JPanel {
    public CounterTesterPanel() {
        super(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        Controls.TextField input = new Controls.TextField("Enter a previous code");
        Controls.Button run = new Controls.Button("Test counters", Controls.Button.Kind.PRIMARY, Icons.CHECK);
        JTextArea output = new JTextArea(9, 42);
        output.setEditable(false);
        output.setFont(Theme.mono(Font.PLAIN, 14));
        output.setBackground(Theme.WELL);
        output.setForeground(Theme.TEXT);
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.add(input, BorderLayout.CENTER);
        top.add(run, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);
        setBackground(Theme.CARD);
        Runnable test = () -> {
            String last = input.getText();
            String v1 = ((IdGenerator) SmartCounterV1::nextId).nextId(last);
            String v2 = ((IdGenerator) SmartCounterV2::nextId).nextId(last);
            output.setText("Input: " + (last.isEmpty() ? "(empty)" : last)
                    + "\nV1 (plain Java): " + v1
                    + "\nV2 (regex):      " + v2
                    + "\nResult: " + (v1.equals(v2) ? "MATCH" : "DIFFERENT"));
        };
        run.addActionListener(e -> test.run());
        input.addActionListener(e -> test.run());
        test.run();
    }

    public static void open(Window owner) {
        JDialog dialog = new JDialog(owner, "Employee ID Counter Tester", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(new CounterTesterPanel());
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
