import java.awt.Font;
import javax.swing.*;

/** Request a consultation and view the saved schedule. */
public class LegalAidConsultPage extends JFrame {

    public LegalAidConsultPage(String username) {
        LegalAidChrome.prepare(this, "Consultation");
        JPanel root = LegalAidChrome.root();
        root.add(LegalAidChrome.header(this, "Consultation"));

        LegalAidStore.Application app = LegalAidStore.openApp(username);
        JTextArea schedule = new JTextArea(scheduleText(username));
        schedule.setEditable(false);
        schedule.setLineWrap(true);
        schedule.setWrapStyleWord(true);
        schedule.setFont(new Font("Arial", Font.PLAIN, 12));
        schedule.setBackground(LegalAidChrome.CREAM_BG);
        JScrollPane list = new JScrollPane(schedule);
        list.setBounds(16, 82, 368, 160);
        list.setBorder(null);
        root.add(list);

        if (!LegalAidStore.canConsult(app)) {
            JLabel wait = new JLabel("<html>You can request a consultation after staff approves your application.</html>");
            wait.setFont(new Font("Arial", Font.PLAIN, 13));
            wait.setBounds(20, 260, 360, 50);
            root.add(wait);
            setContentPane(root);
            return;
        }

        JTextField date = labeled(root, "Preferred date (yyyy-mm-dd)", 250);
        JTextField time = labeled(root, "Preferred time (hh:mm)", 310);
        JComboBox<String> mode = new JComboBox<>(new String[] {"Face-to-face", "Online"});
        mode.setBounds(20, 390, 344, 32);
        root.add(mode);

        JButton send = LegalAidChrome.button("Request consultation");
        send.setBounds(20, 440, 344, 42);
        send.addActionListener(e -> {
            if (date.getText().trim().isEmpty() || time.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a preferred date and time.");
                return;
            }
            if (!LegalAidChrome.confirm(this, "Send this consultation request?")) {
                return;
            }
            LegalAidStore.requestConsult(app, date.getText().trim(), time.getText().trim(), String.valueOf(mode.getSelectedItem()));
            JOptionPane.showMessageDialog(this, "Request saved. Staff will confirm the schedule.");
            dispose();
        });
        root.add(send);
        setContentPane(root);
    }

    private static JTextField labeled(JPanel root, String caption, int y) {
        JLabel label = new JLabel(caption);
        label.setBounds(20, y, 300, 16);
        root.add(label);
        JTextField field = new JTextField();
        field.setBounds(20, y + 18, 344, 32);
        root.add(field);
        return field;
    }

    private static String scheduleText(String username) {
        java.util.List<LegalAidStore.Consultation> items = LegalAidStore.consultsFor(username);
        if (items.isEmpty()) {
            return "No consultation schedule yet.";
        }
        StringBuilder text = new StringBuilder();
        for (LegalAidStore.Consultation item : items) {
            LegalAidStore.Application app = LegalAidStore.findApp(item.reference);
            String status = item.status;
            String provider = item.provider;
            if (app != null && "Declined".equals(app.status)) {
                status = "Declined";
            }
            if (app != null && app.provider != null && !app.provider.isBlank()) {
                provider = app.provider;
            }
            text.append(item.reference).append("  ").append(status).append('\n');
            text.append(item.date).append(' ').append(item.time).append("  ").append(item.mode).append('\n');
            text.append("Provider: ").append(provider == null || provider.isBlank() ? "Not assigned" : provider).append("\n\n");
        }
        return text.toString();
    }
}

