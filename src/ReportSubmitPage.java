import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.io.File;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Incident report submission form. */
public class ReportSubmitPage extends JFrame {

    private static final String[] CATEGORIES = {
            "Neighborhood Dispute", "Public Disturbance", "Theft / Property",
            "Harassment / Abuse", "Traffic / Accident", "Other"
    };

    private final String username;
    private final String fullName;

    public ReportSubmitPage(String username, String fullName, String address) {
        this.username = username == null ? "" : username;
        this.fullName = fullName == null || fullName.isBlank() ? this.username : fullName;
        LegalAidChrome.prepare(this, "File a Report");

        JPanel form = new JPanel(null);
        form.setOpaque(false);

        int y = 14;
        JComboBox<String> category = combo(form, "Incident category", CATEGORIES, y);
        y += 58;
        JTextField location = field(form, "Location / Barangay", address == null ? "" : address, y);
        y += 58;
        JTextField when = field(form, "Date & time of incident", LegalAidStore.now(), y);
        y += 58;

        JLabel descLabel = new JLabel("Description");
        descLabel.setBounds(12, y, 320, 16);
        form.add(descLabel);
        y += 20;
        JTextArea description = new JTextArea();
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(new Font("Arial", Font.PLAIN, 13));
        description.setBounds(12, y, 348, 100);
        form.add(description);
        y += 110;

        JLabel evLabel = new JLabel("Evidence / Photo (optional)");
        evLabel.setBounds(12, y, 320, 16);
        form.add(evLabel);
        y += 20;
        JTextField evidence = new JTextField();
        evidence.setEditable(false);
        evidence.setBounds(12, y, 220, 32);
        form.add(evidence);
        JButton attach = LegalAidChrome.button("Attach");
        attach.setBounds(240, y, 120, 32);
        attach.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                evidence.setText(file.getAbsolutePath());
            }
        });
        form.add(attach);
        y += 42;

        JCheckBox anonymous = new JCheckBox("Submit anonymously");
        anonymous.setOpaque(false);
        anonymous.setFont(new Font("Arial", Font.PLAIN, 13));
        anonymous.setBounds(12, y, 240, 26);
        form.add(anonymous);
        y += 40;

        JButton send = LegalAidChrome.button("Submit Report");
        send.setBounds(12, y, 348, 42);
        send.addActionListener(e -> submit(category, location, when, description, evidence, anonymous));
        form.add(send);
        y += 180;

        JScrollPane scroll = LegalAidChrome.scroll(form, y);

        JPanel header = LegalAidChrome.header(this, "File a Report");
        header.setPreferredSize(new Dimension(400, 70));

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(LegalAidChrome.CREAM_BG);
        page.add(header, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        setContentPane(page);
    }

    private void submit(JComboBox<String> category, JTextField location, JTextField when,
            JTextArea description, JTextField evidence, JCheckBox anonymous) {
        if (location.getText().isBlank() || when.getText().isBlank() || description.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Location, date/time, and description are required.");
            return;
        }
        if (!LegalAidChrome.confirm(this, "Submit this incident report?")) {
            return;
        }
        ReportStore.Report report = new ReportStore.Report();
        report.username = username;
        report.reporterName = anonymous.isSelected() ? "Anonymous" : fullName;
        report.category = String.valueOf(category.getSelectedItem());
        report.location = location.getText().trim();
        report.incidentWhen = when.getText().trim();
        report.description = description.getText().trim();
        report.evidence = evidence.getText().trim();
        ReportStore.submit(report);
        JOptionPane.showMessageDialog(this, "Report submitted.\nReference: " + report.reference);
        dispose();
    }

    private static JTextField field(JPanel form, String caption, String initial, int y) {
        JLabel label = new JLabel(caption);
        label.setBounds(12, y, 320, 16);
        form.add(label);
        JTextField box = new JTextField(initial);
        box.setBounds(12, y + 20, 348, 30);
        form.add(box);
        return box;
    }

    private static JComboBox<String> combo(JPanel form, String caption, String[] options, int y) {
        JLabel label = new JLabel(caption);
        label.setBounds(12, y, 320, 16);
        form.add(label);
        JComboBox<String> box = new JComboBox<>(options);
        box.setBounds(12, y + 20, 348, 30);
        form.add(box);
        return box;
    }
}
