import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/** Staff dashboard for reviewing and managing incident reports. */
public class ReportAdminPage extends JFrame {

    private static final String[] CATEGORIES = {
            "All", "Neighborhood Dispute", "Public Disturbance", "Theft / Property",
            "Harassment / Abuse", "Traffic / Accident", "Other"
    };
    private static final String[] STATUSES = {
            "All", "Submitted", "Under Review", "Action Taken", "Resolved", "Dismissed"
    };
    private static final String[] UPDATE_STATUSES = {
            "Submitted", "Under Review", "Action Taken", "Resolved", "Dismissed"
    };

    public ReportAdminPage() {
        LegalAidChrome.prepare(this, "Report Management");
        showLogin();
    }

    private void showLogin() {
        JPanel root = LegalAidChrome.root();
        root.add(LegalAidChrome.header(this, "Staff Login"));
        JLabel note = new JLabel("<html>Only staff can manage incident reports. Use the demo account.</html>");
        note.setBounds(24, 100, 340, 36);
        root.add(note);
        JTextField user = new JTextField();
        user.setBounds(24, 170, 336, 34);
        root.add(user);
        JPasswordField pass = new JPasswordField();
        pass.setBounds(24, 230, 336, 34);
        root.add(pass);
        JButton enter = LegalAidChrome.button("Log in");
        enter.setBounds(24, 290, 336, 42);
        enter.addActionListener(e -> {
            if (LegalAidStore.isAdmin(user.getText(), new String(pass.getPassword()))) {
                showDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Staff username or password is incorrect.");
            }
        });
        root.add(enter);
        show(root);
    }

    private void showDashboard() {
        JPanel root = LegalAidChrome.root();
        root.add(header("Report Management", this::dispose));
        root.add(card("Total", String.valueOf(ReportStore.allReports().size()), 24, 86));
        root.add(card("Pending", String.valueOf(ReportStore.pendingCount()), 196, 86));
        root.add(card("Action Taken", String.valueOf(ReportStore.countStatus("Action Taken")), 24, 168));
        root.add(card("Resolved", String.valueOf(ReportStore.countStatus("Resolved")), 196, 168));

        JButton manage = LegalAidChrome.button("Manage reports");
        manage.setBounds(24, 270, 336, 42);
        manage.addActionListener(e -> showReports());
        root.add(manage);
        show(root);
    }

    private void showReports() {
        JPanel root = LegalAidChrome.root();
        root.add(header("Incident Reports", this::showDashboard));
        JTextField search = new JTextField();
        search.setBounds(16, 80, 150, 28);
        root.add(search);
        JComboBox<String> category = new JComboBox<>(CATEGORIES);
        category.setBounds(172, 80, 200, 28);
        root.add(category);
        JComboBox<String> status = new JComboBox<>(STATUSES);
        status.setBounds(16, 114, 200, 28);
        root.add(status);
        JButton filter = LegalAidChrome.button("Search");
        filter.setBounds(224, 114, 148, 28);
        root.add(filter);

        JPanel list = new JPanel(null);
        list.setOpaque(false);
        Runnable fill = () -> fillReports(list, search.getText(),
                String.valueOf(category.getSelectedItem()), String.valueOf(status.getSelectedItem()));
        filter.addActionListener(e -> fill.run());
        fill.run();
        JScrollPane scroll = LegalAidChrome.scroll(list, Math.max(list.getPreferredSize().height, 400));
        scroll.setBounds(0, 152, 400, 680);
        root.add(scroll);
        show(root);
    }

    private void fillReports(JPanel list, String query, String category, String status) {
        list.removeAll();
        String q = query == null ? "" : query.trim().toLowerCase();
        int y = 8;
        List<ReportStore.Report> all = ReportStore.allReports();
        if (all.isEmpty()) {
            JLabel empty = new JLabel("No incident reports yet.");
            empty.setBounds(16, y, 300, 24);
            list.add(empty);
        }
        for (int i = all.size() - 1; i >= 0; i--) {
            ReportStore.Report r = all.get(i);
            boolean textMatch = q.isEmpty() || r.reference.toLowerCase().contains(q)
                    || r.location.toLowerCase().contains(q) || r.reporterName.toLowerCase().contains(q);
            boolean catMatch = "All".equals(category) || category.equals(r.category);
            boolean statusMatch = "All".equals(status) || status.equals(r.status);
            if (!textMatch || !catMatch || !statusMatch) {
                continue;
            }
            JButton open = LegalAidChrome.button(r.reference + "  " + r.category);
            open.setBounds(12, y, 258, 36);
            open.addActionListener(e -> reviewReport(r, list, query, category, status));
            JButton delete = LegalAidChrome.button("Delete");
            delete.setBounds(276, y, 86, 36);
            delete.addActionListener(e -> {
                if (LegalAidChrome.confirm(this, "Delete report " + r.reference + "?")) {
                    ReportStore.deleteReport(r);
                    fillReports(list, query, category, status);
                }
            });
            JLabel line = new JLabel(r.status + "  |  " + r.location + "  (" + r.reporterName + ")");
            line.setFont(new Font("Arial", Font.PLAIN, 11));
            line.setBounds(12, y + 38, 350, 16);
            list.add(open);
            list.add(delete);
            list.add(line);
            y += 60;
        }
        list.setPreferredSize(new Dimension(380, Math.max(y + 20, 400)));
        list.revalidate();
        list.repaint();
    }

    private void reviewReport(ReportStore.Report r, JPanel list, String query, String category, String status) {
        JComboBox<String> nextStatus = new JComboBox<>(UPDATE_STATUSES);
        nextStatus.setSelectedItem(r.status);
        JTextField remarks = new JTextField(r.remarks == null ? "" : r.remarks);

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("<html><b>" + r.reference + "</b> — " + r.category + "</html>"));
        form.add(new JLabel("Reporter: " + r.reporterName));
        form.add(new JLabel("Location: " + r.location));
        form.add(new JLabel("Incident: " + r.incidentWhen));
        form.add(new JLabel("<html><body style='width:240px'>" + r.description + "</body></html>"));
        form.add(new JLabel("Update status"));
        form.add(nextStatus);
        form.add(new JLabel("Staff remarks"));
        form.add(remarks);

        int res = JOptionPane.showConfirmDialog(this, form, "Review " + r.reference, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            ReportStore.updateStatus(r, String.valueOf(nextStatus.getSelectedItem()), remarks.getText());
            fillReports(list, query, category, status);
        }
    }

    private JPanel card(String title, String value, int x, int y) {
        JPanel card = new JPanel(null);
        card.setBackground(Color.WHITE);
        card.setBounds(x, y, 168, 70);
        JLabel label = new JLabel(title);
        label.setBounds(10, 8, 148, 18);
        JLabel number = new JLabel(value);
        number.setFont(new Font("Arial", Font.BOLD, 22));
        number.setForeground(LegalAidChrome.DARK_NAVY);
        number.setBounds(10, 30, 148, 28);
        card.add(label);
        card.add(number);
        return card;
    }

    private JPanel header(String title, Runnable backAction) {
        JPanel header = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(LegalAidChrome.DARK_NAVY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setBounds(0, 0, 400, 70);
        header.setOpaque(false);
        JLabel back = new JLabel("\u2190");
        back.setForeground(Color.WHITE);
        back.setFont(new Font("Arial", Font.BOLD, 22));
        back.setBounds(14, 20, 36, 30);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                backAction.run();
            }
        });
        header.add(back);
        JLabel label = new JLabel(title);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setBounds(54, 20, 320, 30);
        header.add(label);
        return header;
    }

    private void show(JPanel root) {
        setContentPane(root);
        revalidate();
        repaint();
    }
}
