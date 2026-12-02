import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** Staff dashboard. There is no separate admin area in the original app, so it opens from Legal Aid. */
public class LegalAidAdminPage extends JFrame {

    private static final String[] CATEGORIES = {
            "All", "Family Law", "Labor and Employment", "Property and Land Disputes",
            "Criminal and Civil Cases", "Legal Documentation", "Other Legal Concerns"
    };
    private static final String[] STATUSES = {
            "All", "Submitted", "Under Review", "Additional Documents Required", "Approved",
            "Declined", "Lawyer Assigned", "Consultation Scheduled", "Completed"
    };

    public LegalAidAdminPage() {
        LegalAidChrome.prepare(this, "Legal Aid Management");
        showLogin();
    }

    private void showLogin() {
        JPanel root = LegalAidChrome.root();
        root.add(LegalAidChrome.header(this, "Staff Login"));
        JLabel note = new JLabel("<html>Only staff can review applications. Use the demo account.</html>");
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
        root.add(header("Legal Aid Management", this::dispose));
        root.add(card("Total", String.valueOf(LegalAidStore.allApps().size()), 24, 86));
        root.add(card("Pending", String.valueOf(LegalAidStore.pendingCount()), 196, 86));
        root.add(card("Approved", String.valueOf(LegalAidStore.approvedCount()), 24, 168));
        root.add(card("Declined", String.valueOf(LegalAidStore.countStatus("Declined")), 196, 168));
        root.add(card("Consultations", String.valueOf(LegalAidStore.scheduledCount()), 24, 250));
        menu(root, "Manage applications", 340, this::showApplications);
        menu(root, "Manage consultations", 394, this::showConsultations);
        menu(root, "Manage providers", 448, this::showProviders);
        show(root);
    }

    private void showApplications() {
        JPanel root = LegalAidChrome.root();
        root.add(header("Applications", this::showDashboard));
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
        Runnable fill = () -> fillApps(list, search.getText(), String.valueOf(category.getSelectedItem()), String.valueOf(status.getSelectedItem()));
        filter.addActionListener(e -> fill.run());
        fill.run();
        JScrollPane scroll = LegalAidChrome.scroll(list, Math.max(list.getPreferredSize().height, 400));
        scroll.setBounds(0, 152, 400, 680);
        root.add(scroll);
        show(root);
    }

    private void fillApps(JPanel list, String query, String category, String status) {
        list.removeAll();
        String q = query == null ? "" : query.trim().toLowerCase();
        int y = 8;
        List<LegalAidStore.Application> apps = new ArrayList<>(LegalAidStore.allApps());
        if (apps.isEmpty()) {
            JLabel empty = new JLabel("No applications yet.");
            empty.setBounds(16, y, 300, 24);
            list.add(empty);
        }
        for (int i = apps.size() - 1; i >= 0; i--) {
            LegalAidStore.Application app = apps.get(i);
            boolean nameMatch = q.isEmpty() || app.fullName.toLowerCase().contains(q) || app.reference.toLowerCase().contains(q);
            boolean categoryMatch = "All".equals(category) || category.equals(app.concern);
            boolean statusMatch = "All".equals(status) || status.equals(app.status);
            if (!nameMatch || !categoryMatch || !statusMatch) {
                continue;
            }
            JButton open = LegalAidChrome.button(app.reference + "  " + app.fullName);
            open.setBounds(12, y, 258, 36);
            open.addActionListener(e -> new LegalAidReviewPage(app.reference).setVisible(true));
            JButton delete = LegalAidChrome.button("Delete");
            delete.setBounds(276, y, 86, 36);
            delete.addActionListener(e -> {
                if (LegalAidChrome.confirm(this, "Delete application " + app.reference + "?")) {
                    LegalAidStore.deleteApplication(app);
                    fillApps(list, query, category, status);
                }
            });
            JLabel line = new JLabel(app.status + "  |  " + app.concern);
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

    private void showConsultations() {
        JPanel root = LegalAidChrome.root();
        root.add(header("Consultations", this::showDashboard));
        JPanel list = new JPanel(null);
        list.setOpaque(false);
        int y = 8;
        List<LegalAidStore.Consultation> items = LegalAidStore.allConsults();
        if (items.isEmpty()) {
            JLabel empty = new JLabel("No consultation requests yet.");
            empty.setBounds(12, y, 340, 24);
            list.add(empty);
            y += 30;
        }
        for (int i = items.size() - 1; i >= 0; i--) {
            LegalAidStore.Consultation item = items.get(i);
            LegalAidStore.Application linked = LegalAidStore.findApp(item.reference);
            String shownStatus = item.status;
            String shownProvider = item.provider;
            if (linked != null && "Declined".equals(linked.status)) {
                shownStatus = "Declined";
            }
            if (linked != null && linked.provider != null && !linked.provider.isBlank()) {
                shownProvider = linked.provider;
            }
            JLabel line = new JLabel("<html>" + item.reference + " — " + shownStatus + "<br>"
                    + item.date + " " + item.time + " " + item.mode
                    + "<br>Provider: " + (shownProvider == null || shownProvider.isBlank() ? "Not assigned" : shownProvider) + "</html>");
            line.setBounds(12, y, 350, 52);
            list.add(line);
            y += 56;
            JButton confirm = LegalAidChrome.button("Confirm");
            confirm.setBounds(12, y, 110, 30);
            JButton change = LegalAidChrome.button("Reschedule");
            change.setBounds(128, y, 120, 30);
            JButton cancel = LegalAidChrome.button("Cancel");
            cancel.setBounds(254, y, 100, 30);
            boolean declined = "Declined".equals(shownStatus);
            confirm.setEnabled(!declined);
            change.setEnabled(!declined);
            cancel.setEnabled(!declined);
            confirm.addActionListener(e -> {
                if (LegalAidChrome.confirm(this, "Confirm this consultation?")) {
                    LegalAidStore.updateConsult(item, "Confirmed", null, null, null);
                    showConsultations();
                }
            });
            change.addActionListener(e -> {
                String date = JOptionPane.showInputDialog(this, "New date (yyyy-mm-dd)", item.date);
                String time = date == null ? null : JOptionPane.showInputDialog(this, "New time", item.time);
                if (date != null && time != null && !date.isBlank() && !time.isBlank()) {
                    LegalAidStore.updateConsult(item, "Rescheduled", date, time, null);
                    showConsultations();
                }
            });
            cancel.addActionListener(e -> {
                if (LegalAidChrome.confirm(this, "Cancel this consultation?")) {
                    LegalAidStore.updateConsult(item, "Cancelled", null, null, null);
                    showConsultations();
                }
            });
            list.add(confirm);
            list.add(change);
            list.add(cancel);
            y += 46;
        }
        JScrollPane scroll = LegalAidChrome.scroll(list, Math.max(y + 20, 500));
        scroll.setBounds(0, 78, 400, 754);
        root.add(scroll);
        show(root);
    }

    private void showProviders() {
        JPanel root = LegalAidChrome.root();
        root.add(header("Providers", this::showDashboard));
        JButton add = LegalAidChrome.button("Add provider");
        add.setBounds(16, 80, 352, 36);
        add.addActionListener(e -> editProvider(null));
        root.add(add);
        JPanel list = new JPanel(null);
        list.setOpaque(false);
        int y = 8;
        for (LegalAidStore.Provider provider : LegalAidStore.allProviders()) {
            JLabel line = new JLabel("<html><b>" + provider.name + "</b> (" + provider.status + ")<br>"
                    + provider.specialization + " | " + provider.contact + "<br>" + provider.availability + "</html>");
            line.setBounds(12, y, 350, 52);
            list.add(line);
            y += 54;
            JButton edit = LegalAidChrome.button("Edit");
            edit.setBounds(12, y, 160, 30);
            JButton delete = LegalAidChrome.button("Delete");
            delete.setBounds(180, y, 160, 30);
            edit.addActionListener(e -> editProvider(provider));
            delete.addActionListener(e -> {
                if (LegalAidChrome.confirm(this, "Delete " + provider.name + "?")) {
                    LegalAidStore.deleteProvider(provider);
                    showProviders();
                }
            });
            list.add(edit);
            list.add(delete);
            y += 42;
        }
        JScrollPane scroll = LegalAidChrome.scroll(list, Math.max(y + 20, 500));
        scroll.setBounds(0, 126, 400, 706);
        root.add(scroll);
        show(root);
    }

    private void editProvider(LegalAidStore.Provider existing) {
        JTextField name = new JTextField(existing == null ? "" : existing.name);
        JTextField spec = new JTextField(existing == null ? "" : existing.specialization);
        JTextField contact = new JTextField(existing == null ? "" : existing.contact);
        JTextField availability = new JTextField(existing == null ? "" : existing.availability);
        JComboBox<String> status = new JComboBox<>(new String[] {"Available", "Unavailable"});
        if (existing != null) {
            status.setSelectedItem(existing.status);
        }
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Provider name"));
        form.add(name);
        form.add(new JLabel("Specialization"));
        form.add(spec);
        form.add(new JLabel("Contact"));
        form.add(contact);
        form.add(new JLabel("Availability"));
        form.add(availability);
        form.add(new JLabel("Status"));
        form.add(status);
        int result = JOptionPane.showConfirmDialog(this, form, existing == null ? "Add provider" : "Edit provider", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        if (name.getText().isBlank() || spec.getText().isBlank() || contact.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Name, specialization, and contact are required.");
            return;
        }
        LegalAidStore.Provider provider = existing == null ? new LegalAidStore.Provider() : existing;
        provider.name = name.getText().trim();
        provider.specialization = spec.getText().trim();
        provider.contact = contact.getText().trim();
        provider.availability = availability.getText().trim();
        provider.status = String.valueOf(status.getSelectedItem());
        LegalAidStore.saveProvider(provider, existing == null);
        showProviders();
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

    private void menu(JPanel root, String text, int y, Runnable action) {
        JButton button = LegalAidChrome.button(text);
        button.setBounds(24, y, 336, 42);
        button.addActionListener(e -> action.run());
        root.add(button);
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

