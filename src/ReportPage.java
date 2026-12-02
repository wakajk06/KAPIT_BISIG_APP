import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Incident Reports menu screen. */
public class ReportPage extends JFrame {

    public ReportPage(String username, String fullName, String address) {
        LegalAidChrome.prepare(this, "Incident Reports");
        JPanel root = LegalAidChrome.root();
        root.add(LegalAidChrome.header(this, "Incident Reports"));

        JLabel intro = new JLabel(
                "<html>Report local incidents, safety concerns, or community issues and track updates.</html>");
        intro.setFont(new Font("Arial", Font.PLAIN, 13));
        intro.setForeground(LegalAidChrome.FIELD_FG);
        intro.setBounds(24, 92, 344, 48);
        root.add(intro);

        add(root, "File a report", 164,
                () -> new ReportSubmitPage(username, fullName, address).setVisible(true));
        add(root, "My reports", 220,
                () -> new ReportTrackPage(username).setVisible(true));
        add(root, "Staff dashboard", 276,
                () -> new ReportAdminPage().setVisible(true));

        setContentPane(root);
    }

    private static void add(JPanel root, String text, int y, Runnable action) {
        JButton button = LegalAidChrome.button(text);
        button.setBounds(24, y, 344, 44);
        button.addActionListener(e -> action.run());
        root.add(button);
    }
}
