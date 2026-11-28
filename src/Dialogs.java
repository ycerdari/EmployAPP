import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

/** Themed replacements for JOptionPane. */
public final class Dialogs {
    private Dialogs() {}

    public static boolean confirm(Window owner, String title, String message, String confirmText, boolean danger) {
        return show(owner, title, message, confirmText, danger, true);
    }

    public static void notice(Window owner, String title, String message) {
        show(owner, title, message, "OK", false, false);
    }

    private static boolean show(Window owner, String title, String message, String confirmText,
                                boolean danger, boolean withCancel) {
        JDialog dialog = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        final boolean[] result = {false};

        JPanel root = new Theme.Surface(new BorderLayout(0, 18), () -> Theme.CARD);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.INPUT_BORDER),
                new EmptyBorder(26, 28, 22, 28)));

        JLabel heading = new Theme.Label(title, Theme.sans(Font.BOLD, 18), () -> Theme.TEXT);
        String html = message.replace("&", "&amp;").replace("<", "&lt;").replace("\n", "<br>");
        JLabel body = new Theme.Label("<html><body style='width:340px'>" + html + "</body></html>",
                Theme.sans(Font.PLAIN, 14), () -> Theme.TEXT_MUTED);

        Controls.Button ok = new Controls.Button(confirmText,
                danger ? Controls.Button.Kind.DANGER : Controls.Button.Kind.PRIMARY, null);
        ok.addActionListener(e -> { result[0] = true; dialog.dispose(); });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        if (withCancel) {
            Controls.Button cancel = new Controls.Button("Cancel", Controls.Button.Kind.OUTLINE, null);
            cancel.addActionListener(e -> dialog.dispose());
            buttons.add(cancel);
        }
        buttons.add(ok);

        root.add(heading, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.getRootPane().registerKeyboardAction((ActionEvent e) -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return result[0];
    }
}
