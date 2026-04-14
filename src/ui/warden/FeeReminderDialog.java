package ui.warden;

import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;

public class FeeReminderDialog extends JDialog {

    public FeeReminderDialog(java.awt.Window owner, String title, String message) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setSize(460, 220);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(ModernUI.CARD);
        root.setBorder(ModernUI.cardBorder());

        JLabel text = new JLabel("<html><body style='width: 420px;'>" + escape(message) + "</body></html>");
        text.setBorder(ModernUI.padding(10, 10, 10, 10));
        root.add(text, BorderLayout.CENTER);

        JButton ok = ModernUI.primaryButton("OK");
        ok.addActionListener(e -> dispose());
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.add(ok);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br/>");
    }
}

