import java.awt.*;
import javax.swing.*;

/** Shared cream-and-navy look used by the legal aid screens. */
final class LegalAidChrome {

    static final Color DARK_NAVY = new Color(26, 35, 80);
    static final Color CREAM_BG = new Color(237, 234, 225);
    static final Color BLUE_BTN = new Color(13, 110, 190);
    static final Color FIELD_FG = new Color(30, 30, 50);

    private LegalAidChrome() {
    }

    static void prepare(JFrame frame, String title) {
        frame.setTitle("KAPITBISIG - " + title);
        frame.setSize(400, 844);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        WindowChrome.makeBorderless(frame);
        frame.setLocationRelativeTo(null);
    }

    static JPanel root() {
        JPanel panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CREAM_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                EmergencyPage.paintWaves(g2, getWidth(), getHeight());
                g2.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(400, 844));
        return panel;
    }

    static JPanel header(JFrame frame, String title) {
        JPanel header = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(DARK_NAVY);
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
                frame.dispose();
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

    static JButton button(String text) {
        JButton button = new JButton(text);
        button.setBackground(BLUE_BTN);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    static JScrollPane scroll(JPanel content, int height) {
        content.setBackground(CREAM_BG);
        content.setPreferredSize(new Dimension(380, height));
        JScrollPane scroll = new JScrollPane(content,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CREAM_BG);
        WindowChrome.hideScrollbar(scroll);
        return scroll;
    }

    static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Legal Aid", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}

