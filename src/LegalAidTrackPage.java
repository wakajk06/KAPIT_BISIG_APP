import java.awt.Font;
import javax.swing.*;

/** Shows every application for the logged-in user, including the latest status. */
public class LegalAidTrackPage extends JFrame {

    public LegalAidTrackPage(String username) {
        LegalAidChrome.prepare(this, "My Applications");
        JPanel root = LegalAidChrome.root();
        root.add(LegalAidChrome.header(this, "My Applications"));

        StringBuilder text = new StringBuilder();
        java.util.List<LegalAidStore.Application> apps = LegalAidStore.appsFor(username);
        if (apps.isEmpty()) {
            text.append("You have not submitted an application yet.");
        }
        for (int i = apps.size() - 1; i >= 0; i--) {
            LegalAidStore.Application app = apps.get(i);
            text.append("Reference: ").append(app.reference).append('\n');
            text.append("Date: ").append(app.submittedAt).append('\n');
            text.append("Category: ").append(app.concern).append('\n');
            text.append("Status: ").append(app.status).append('\n');
            text.append("Remarks: ").append(app.remarks == null || app.remarks.isBlank() ? "None yet" : app.remarks).append('\n');
            text.append('\n');
        }

        JTextArea body = new JTextArea(text.toString());
        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setFont(new Font("Arial", Font.PLAIN, 13));
        body.setBackground(LegalAidChrome.CREAM_BG);
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBounds(16, 86, 368, 620);
        scroll.setBorder(null);
        root.add(scroll);
        setContentPane(root);
    }
}

