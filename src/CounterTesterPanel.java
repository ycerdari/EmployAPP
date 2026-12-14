import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Interactive demonstration of both counter variations; no database writes. */
public final class CounterTesterPanel extends JPanel {
    private static final String[] EXAMPLES = {
            "Choose an example", "0023", "333ZZ", "ABC145DEF",
            "001ABC123XYZ", "AA33CC44EZ003", "Empty input"
    };

    public CounterTesterPanel() {
        super(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(24, 24, 20, 24));
        setBackground(Theme.CARD);
        Controls.TextField input = new Controls.TextField("Enter previous code");
        input.setColumns(24);
        input.setFont(Theme.mono(Font.PLAIN, 14));
        Controls.Combo samples = new Controls.Combo(EXAMPLES);
        Controls.Button run = new Controls.Button("Run test", Controls.Button.Kind.PRIMARY, Icons.CHECK);

        JLabel heading = new Theme.Label("Counter tester", Theme.sans(Font.BOLD, 23), () -> Theme.TEXT);
        JLabel description = new Theme.Label("Compare standard Java and regular expression output.",
                Theme.sans(Font.PLAIN, 13), () -> Theme.TEXT_MUTED);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(heading);
        top.add(Box.createVerticalStrut(4));
        top.add(description);
        top.add(Box.createVerticalStrut(20));

        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setOpaque(false);
        inputRow.add(input, BorderLayout.CENTER);
        inputRow.add(run, BorderLayout.EAST);
        JPanel inputFields = new JPanel(new GridLayout(1, 2, 14, 0));
        inputFields.setOpaque(false);
        inputFields.add(field("Previous employee code", inputRow));
        inputFields.add(field("Assignment examples", samples));
        inputFields.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(inputFields);

        Controls.TextField first = outputField();
        Controls.TextField second = outputField();
        JPanel results = new JPanel(new GridLayout(1, 2, 14, 0));
        results.setOpaque(false);
        results.add(field("V1 — Standard Java", first));
        results.add(field("V2 — Regular expressions", second));
        JPanel output = new JPanel(new BorderLayout(0, 12));
        output.setOpaque(false);
        output.add(new Theme.Divider(), BorderLayout.NORTH);
        output.add(results, BorderLayout.CENTER);

        JLabel outcome = new Theme.Label("", Theme.sans(Font.BOLD, 13), () -> Theme.TEXT);
        JLabel note = new Theme.Label("Testing does not change employee records.",
                Theme.sans(Font.PLAIN, 12), () -> Theme.TEXT_MUTED);
        JPanel status = new JPanel(new BorderLayout(12, 0));
        status.setOpaque(false);
        status.add(outcome, BorderLayout.WEST);
        status.add(note, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(output, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        Runnable test = () -> {
            String previous = input.getText();
            String v1 = SmartCounterV1.nextId(previous);
            String v2 = SmartCounterV2.nextId(previous);
            first.setText(v1);
            first.setCaretPosition(0);
            second.setText(v2);
            second.setCaretPosition(0);
            outcome.setText(v1.equals(v2) ? "Match — both counters agree" : "Different — review counter output");
        };
        run.addActionListener(e -> test.run());
        input.addActionListener(e -> test.run());
        samples.addActionListener(e -> {
            int index = samples.getSelectedIndex();
            if (index <= 0) return;
            input.setText(index == EXAMPLES.length-1 ? "" : EXAMPLES[index]);
            test.run();
        });
        input.setText("0023");
        test.run();
    }

    private static Controls.TextField outputField() {
        Controls.TextField field = new Controls.TextField("");
        field.setEditable(false);
        field.setFont(Theme.mono(Font.PLAIN, 14));
        return field;
    }

    private static JPanel field(String label, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        JLabel caption = new Theme.Label(label, Theme.sans(Font.PLAIN, 13), () -> Theme.LABEL);
        caption.setLabelFor(component);
        component.getAccessibleContext().setAccessibleName(label);
        panel.add(caption, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    public static void open(Window owner) {
        JDialog dialog = new JDialog(owner, "Counter tester — EmployAPP", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(new CounterTesterPanel());
        dialog.pack();
        dialog.setSize(Math.max(710, dialog.getWidth()), Math.max(330, dialog.getHeight()));
        dialog.setMinimumSize(new Dimension(660, 320));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
