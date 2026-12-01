import java.awt.Font;
import javax.swing.*;

/** Legal Aid dashboard opened from the home screen button. */
public class LegalAidPage extends JFrame {

    private final String username;
    private final String fullName;
    private final String address;
    private final String contact;

    public LegalAidPage(String username, String fullName, String address, String contact) {
        this.username = username == null ? "" : username;
        this.fullName = fullName == null ? "" : fullName;
        this.address = address == null ? "" : address;
        this.contact = contact == null ? "" : contact;
        LegalAidChrome.prepare(this, "Legal Aid");
        build();
    }

    private void build() {
        JPanel root = LegalAidChrome.root();
        root.add(LegalAidChrome.header(this, "Justice for Everyone"));

        JLabel intro = new JLabel("<html><b>Legal Aid</b><br>A free school demo for people who need help applying for legal assistance. Approval is reviewed by staff. It is not automatic, and this is not a real law office.</html>");
        intro.setForeground(LegalAidChrome.FIELD_FG);
        intro.setFont(new Font("Arial", Font.PLAIN, 12));
        intro.setBounds(20, 84, 360, 78);
        root.add(intro);

        add(root, "Apply for legal aid", 176, () -> new LegalAidApplyPage(username, fullName, address, contact).setVisible(true));
        add(root, "My applications", 230, () -> new LegalAidTrackPage(username).setVisible(true));
        add(root, "Request consultation", 284, () -> new LegalAidConsultPage(username).setVisible(true));
        add(root, "Know Your Rights", 338, () -> new LegalAidInfoPage().setVisible(true));
        add(root, "Notices (" + LegalAidStore.noticesFor(username).size() + ")", 392, () -> new LegalAidNoticePage(username).setVisible(true));
        add(root, "Staff dashboard", 446, () -> new LegalAidAdminPage().setVisible(true));
        setContentPane(root);
    }

    private void add(JPanel root, String text, int y, Runnable action) {
        JButton button = LegalAidChrome.button(text);
        button.setBounds(28, y, 344, 44);
        button.addActionListener(e -> action.run());
        root.add(button);
    }
}

