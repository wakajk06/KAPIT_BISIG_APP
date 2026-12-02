import java.awt.Font;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Displays incident reports submitted by the logged-in user. */
public class ReportTrackPage extends JFrame {

    public ReportTrackPage(String username) {
        LegalAidChrome.prepare(this, "My Reports");
        JPanel root = LegalAidChrome.root();
        root.add(LegalAidChrome.header(this, "My Reports"));

        StringBuilder text = new StringBuilder();
        List<ReportStore.Report> list = ReportStore.reportsFor(username);
        if (list.isEmpty()) {
            text.append("You have not submitted any reports yet.");
        }
        for (int i = list.size() - 1; i >= 0; i--) {
            ReportStore.Report r = list.get(i);
            text.append("Reference: ").append(r.reference).append('\n');
            text.append("Submitted: ").append(r.submittedAt).append('\n');
            text.append("Category: ").append(r.category).append('\n');
            text.append("Location: ").append(r.location).append('\n');
            text.append("Incident Time: ").append(r.incidentWhen).append('\n');
            text.append("Status: ").append(r.status).append('\n');
            text.append("Remarks: ").append(r.remarks == null || r.remarks.isBlank() ? "None yet" : r.remarks).append('\n');
            text.append("Details: ").append(r.description).append('\n');
            text.append('\n');
        }

        JTextArea body = new JTextArea(text.toString());
        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setFont(new Font("Arial", Font.PLAIN, 13));
        body.setBackground(LegalAidChrome.CREAM_BG);
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBounds(16, 86, 368, 740);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(LegalAidChrome.CREAM_BG);
        WindowChrome.hideScrollbar(scroll);
        root.add(scroll);
        setContentPane(root);
    }
}
