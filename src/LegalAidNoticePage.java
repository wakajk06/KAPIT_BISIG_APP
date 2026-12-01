import java.awt.Font;
import javax.swing.*;

/** In-app notices for the signed-in applicant. */
public class LegalAidNoticePage extends JFrame {

    public LegalAidNoticePage(String username) {
        LegalAidChrome.prepare(this, "Notices");
        JPanel root = LegalAidChrome.root();
        root.add(LegalAidChrome.header(this, "Notices"));

        StringBuilder text = new StringBuilder();
        java.util.List<LegalAidStore.Notice> notices = LegalAidStore.noticesFor(username);
        for (int i = notices.size() - 1; i >= 0; i--) {
            LegalAidStore.Notice notice = notices.get(i);
            text.append(notice.time).append('\n');
            text.append(notice.reference).append('\n');
            text.append(notice.message).append("\n\n");
        }
        if (text.length() == 0) {
            text.append("No notices yet.");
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

