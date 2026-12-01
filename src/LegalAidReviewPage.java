import java.awt.Font;
import javax.swing.*;

/** Staff review of one application, including income and documents. */
public class LegalAidReviewPage extends JFrame {

    private final String reference;

    public LegalAidReviewPage(String reference) {
        this.reference = reference;
        LegalAidChrome.prepare(this, reference);
        build();
    }

    private void build() {
        LegalAidStore.Application app = LegalAidStore.findApp(reference);
        JPanel root = LegalAidChrome.root();
        root.add(LegalAidChrome.header(this, reference));
        if (app == null) {
            setContentPane(root);
            return;
        }
        JTextArea body = new JTextArea(details(app));
        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane info = new JScrollPane(body);
        info.setBounds(12, 78, 376, 220);
        root.add(info);

        JPanel actions = new JPanel(null);
        actions.setOpaque(false);
        int y = 8;
        y = action(actions, app, "Mark under review", y, () -> LegalAidStore.setStatus(app, "Under Review", "Staff is reviewing this application.",
                "Your application is under review."));
        y = action(actions, app, "Request documents", y, () -> {
            String note = ask("What document is needed?");
            if (note != null) {
                LegalAidStore.setStatus(app, "Additional Documents Required", note, "Additional documents are required: " + note);
            }
        });
        y = action(actions, app, "Approve", y, () -> {
            if (LegalAidChrome.confirm(this, "Approve this application?")) {
                LegalAidStore.setStatus(app, "Approved", "Approved after staff review.", "Your application was approved.");
            }
        });
        y = action(actions, app, "Decline", y, () -> {
            String reason = ask("Reason for declining");
            if (reason != null && LegalAidChrome.confirm(this, "Decline this application?")) {
                LegalAidStore.setStatus(app, "Declined", reason, "Your application was declined. Reason: " + reason);
            }
        });
        y = action(actions, app, "Assign provider", y, () -> {
            java.util.List<LegalAidStore.Provider> providers = LegalAidStore.allProviders();
            String[] names = providers.stream().map(p -> p.name + " (" + p.status + ")").toArray(String[]::new);
            if (names.length == 0) {
                JOptionPane.showMessageDialog(this, "Add a provider first.");
                return;
            }
            String choice = (String) JOptionPane.showInputDialog(this, "Sample provider", "Assign",
                    JOptionPane.PLAIN_MESSAGE, null, names, names[0]);
            if (choice != null) {
                LegalAidStore.assignProvider(app, choice.substring(0, choice.indexOf(" (")));
            }
        });
        y = action(actions, app, "Add remarks", y, () -> {
            String note = ask("Remarks for the applicant");
            if (note != null) {
                LegalAidStore.setStatus(app, app.status, note, "New remark: " + note);
            }
        });
        action(actions, app, "Mark completed", y, () -> {
            if (LegalAidChrome.confirm(this, "Mark this case completed?")) {
                LegalAidStore.setStatus(app, "Completed", "Case marked completed.", "Your legal aid case was marked completed.");
            }
        });
        JScrollPane scroll = LegalAidChrome.scroll(actions, 360);
        scroll.setBounds(0, 306, 400, 420);
        root.add(scroll);
        setContentPane(root);
    }

    private int action(JPanel panel, LegalAidStore.Application app, String text, int y, Runnable work) {
        JButton button = LegalAidChrome.button(text);
        button.setBounds(24, y, 330, 34);
        button.addActionListener(e -> {
            String before = app.status + "|" + app.remarks + "|" + app.provider;
            work.run();
            String after = app.status + "|" + app.remarks + "|" + app.provider;
            if (!before.equals(after)) {
                JOptionPane.showMessageDialog(this, "Saved. The applicant can see the update in My applications and Notices.");
                dispose();
            }
        });
        panel.add(button);
        return y + 42;
    }

    private String ask(String prompt) {
        String value = JOptionPane.showInputDialog(this, prompt);
        if (value == null || value.isBlank()) {
            if (value != null) {
                JOptionPane.showMessageDialog(this, "Please enter a response.");
            }
            return null;
        }
        return value.trim();
    }

    private static String details(LegalAidStore.Application app) {
        return "Reference: " + app.reference
                + "\nSubmitted: " + app.submittedAt
                + "\nStatus: " + app.status
                + "\n\nName: " + app.fullName
                + "\nAge: " + app.age
                + "\nGender: " + app.gender
                + "\nAddress: " + app.address
                + "\nContact: " + app.contact
                + "\nEmployment: " + app.employment
                + "\nMonthly income: " + app.income
                + "\nHousehold members: " + app.household
                + "\nDependents: " + app.dependents
                + "\nDocuments: " + (app.documents == null || app.documents.isBlank() ? "None" : app.documents)
                + "\n\nConcern: " + app.concern
                + "\nProblem: " + app.description
                + "\nProvider: " + (app.provider == null || app.provider.isBlank() ? "None" : app.provider)
                + "\nRemarks: " + (app.remarks == null || app.remarks.isBlank() ? "None" : app.remarks)
                + "\n\nReview income, employment, and dependents yourself. Do not decline only because a document is missing.";
    }
}

