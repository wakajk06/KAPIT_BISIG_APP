import java.awt.Component;
import java.awt.Font;
import java.io.File;
import javax.swing.*;

/** Application form. Documents are optional and do not block submission. */
public class LegalAidApplyPage extends JFrame {

    private static final String[] CONCERNS = {
            "Family Law",
            "Labor and Employment",
            "Property and Land Disputes",
            "Criminal and Civil Cases",
            "Legal Documentation",
            "Other Legal Concerns"
    };
    private static final String[] HELP = {
            "Child custody, child support, and family-related concerns.",
            "Unpaid salaries, illegal dismissal, and employee rights.",
            "Land ownership and inheritance concerns.",
            "Legal complaints and disputes.",
            "Affidavits, contracts, and other documents.",
            "Problems not included in the listed categories."
    };

    private final String username;

    public LegalAidApplyPage(String username, String fullName, String address, String contact) {
        this.username = username == null ? "" : username;
        LegalAidChrome.prepare(this, "Apply");
        build(fullName, address, contact);
    }

    private void build(String fullName, String address, String contact) {
        JPanel form = new JPanel(null);
        form.setOpaque(false);
        int y = 8;

        JLabel note = new JLabel("<html>This application is free. Your details stay in this demo and are used only to review the request. Missing documents will not automatically reject you.</html>");
        note.setFont(new Font("Arial", Font.PLAIN, 12));
        note.setBounds(12, y, 350, 58);
        form.add(note);
        y += 66;

        JTextField name = field(form, "Full Name", fullName, y);
        y += 58;
        JTextField age = field(form, "Age", "", y);
        y += 58;
        JComboBox<String> gender = combo(form, "Gender", new String[] {"Female", "Male", "Prefer not to say"}, y);
        y += 58;
        JTextField addr = field(form, "Complete Address", address, y);
        y += 58;
        JTextField phone = field(form, "Contact Number", contact, y);
        y += 58;
        JComboBox<String> job = combo(form, "Employment Status",
                new String[] {"Employed", "Self-employed", "Unemployed", "Informal work", "Student", "Other"}, y);
        y += 58;
        JTextField income = field(form, "Monthly Household Income", "", y);
        y += 58;
        JTextField household = field(form, "Number of Household Members", "", y);
        y += 58;
        JTextField dependents = field(form, "Number of Dependents", "", y);
        y += 58;
        JComboBox<String> concern = combo(form, "Type of Legal Concern", CONCERNS, y);
        y += 56;
        JLabel help = new JLabel("<html>" + HELP[0] + "</html>");
        help.setFont(new Font("Arial", Font.PLAIN, 11));
        help.setBounds(12, y, 350, 28);
        form.add(help);
        concern.addActionListener(e -> help.setText("<html>" + HELP[concern.getSelectedIndex()] + "</html>"));
        y += 32;
        JTextArea problem = area(form, "Description of Legal Problem", y);
        y += 100;

        JLabel docsLabel = caption("Supporting Documents (optional)");
        docsLabel.setBounds(12, y, 350, 16);
        form.add(docsLabel);
        y += 18;
        JTextField docs = new JTextField("No file selected");
        docs.setEditable(false);
        docs.setBounds(12, y, 220, 30);
        form.add(docs);
        JButton attach = LegalAidChrome.button("Attach");
        attach.setBounds(240, y, 120, 30);
        form.add(attach);
        attach.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                docs.setText(file.getAbsolutePath());
            }
        });
        y += 24;

        JScrollPane scroll = LegalAidChrome.scroll(form, y + 40);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        enableWheel(scroll, form);

        JButton send = LegalAidChrome.button("Submit Application");
        send.addActionListener(e -> submit(name, age, gender, addr, phone, job, income, household, dependents, concern, problem, docs));
        JPanel bottom = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 10));
        bottom.setBackground(LegalAidChrome.CREAM_BG);
        bottom.setPreferredSize(new java.awt.Dimension(400, 64));
        send.setPreferredSize(new java.awt.Dimension(340, 42));
        bottom.add(send);

        JPanel header = LegalAidChrome.header(this, "Apply for Legal Aid");
        header.setPreferredSize(new java.awt.Dimension(400, 70));

        JPanel page = new JPanel(new java.awt.BorderLayout());
        page.setBackground(LegalAidChrome.CREAM_BG);
        page.add(header, java.awt.BorderLayout.NORTH);
        page.add(scroll, java.awt.BorderLayout.CENTER);
        page.add(bottom, java.awt.BorderLayout.SOUTH);
        setContentPane(page);
    }

    private static void enableWheel(JScrollPane scroll, Component component) {
        component.addMouseWheelListener(e -> {
            JScrollBar bar = scroll.getVerticalScrollBar();
            bar.setValue(bar.getValue() + e.getUnitsToScroll() * 12);
        });
        if (component instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                enableWheel(scroll, child);
            }
        }
    }

    private void submit(JTextField name, JTextField age, JComboBox<String> gender, JTextField address,
                        JTextField phone, JComboBox<String> job, JTextField income, JTextField household,
                        JTextField dependents, JComboBox<String> concern, JTextArea problem, JTextField docs) {
        StringBuilder missing = new StringBuilder();
        require(missing, name, "Full Name");
        require(missing, age, "Age");
        require(missing, address, "Complete Address");
        require(missing, phone, "Contact Number");
        require(missing, income, "Monthly Household Income");
        require(missing, household, "Number of Household Members");
        require(missing, dependents, "Number of Dependents");
        if (problem.getText().trim().isEmpty()) {
            missing.append("Description of Legal Problem\n");
        }
        if (!age.getText().trim().isEmpty() && !age.getText().trim().matches("\\d+")) {
            missing.append("Age must be a number\n");
        }
        if (!income.getText().trim().isEmpty() && !income.getText().trim().matches("\\d+")) {
            missing.append("Monthly income must be a number\n");
        }
        if (!household.getText().trim().matches("\\d*") || !dependents.getText().trim().matches("\\d*")) {
            missing.append("Household and dependents must be numbers\n");
        }
        if (!missing.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please correct the form:\n" + missing, "Legal Aid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!LegalAidChrome.confirm(this, "Submit this free legal aid application?")) {
            return;
        }
        LegalAidStore.Application app = new LegalAidStore.Application();
        app.username = username;
        app.fullName = name.getText().trim();
        app.age = age.getText().trim();
        app.gender = String.valueOf(gender.getSelectedItem());
        app.address = address.getText().trim();
        app.contact = phone.getText().trim();
        app.employment = String.valueOf(job.getSelectedItem());
        app.income = income.getText().trim();
        app.household = household.getText().trim();
        app.dependents = dependents.getText().trim();
        app.concern = String.valueOf(concern.getSelectedItem());
        app.description = problem.getText().trim();
        app.documents = "No file selected".equals(docs.getText()) ? "" : docs.getText().trim();
        LegalAidStore.submit(app);
        JOptionPane.showMessageDialog(this,
                "Application submitted.\nReference number: " + app.reference + "\nDate: " + app.submittedAt,
                "Legal Aid", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    private static void require(StringBuilder missing, JTextField field, String label) {
        if (field.getText().trim().isEmpty()) {
            missing.append(label).append('\n');
        }
    }

    private static JLabel caption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        return label;
    }

    private static JTextField field(JPanel form, String title, String value, int y) {
        JLabel label = caption(title);
        label.setBounds(12, y, 350, 16);
        form.add(label);
        JTextField field = new JTextField(value == null ? "" : value);
        field.setBounds(12, y + 18, 350, 30);
        form.add(field);
        return field;
    }

    private static JComboBox<String> combo(JPanel form, String title, String[] items, int y) {
        JLabel label = caption(title);
        label.setBounds(12, y, 350, 16);
        form.add(label);
        JComboBox<String> box = new JComboBox<>(items);
        box.setBounds(12, y + 18, 350, 30);
        form.add(box);
        return box;
    }

    private static JTextArea area(JPanel form, String title, int y) {
        JLabel label = caption(title);
        label.setBounds(12, y, 350, 16);
        form.add(label);
        JTextArea area = new JTextArea();
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBounds(12, y + 18, 350, 72);
        form.add(area);
        return area;
    }
}

