import java.awt.*;
import javax.swing.*;

/** Shared Apple-inspired clean look used by the Legal Aid and Reports screens. */
final class LegalAidChrome {

    static final Color DARK_NAVY = new Color(26, 35, 80);
    static final Color CREAM_BG = new Color(245, 245, 247);
    static final Color BLUE_BTN = new Color(0, 122, 255);
    static final Color BLUE_HOVER = new Color(0, 106, 224);
    static final Color BLUE_PRESS = new Color(0, 88, 190);
    static final Color FIELD_FG = new Color(28, 28, 30);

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
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(DARK_NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 24));
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
                g2.dispose();
            }
        };
        header.setBounds(0, 0, 400, 70);
        header.setOpaque(false);

        JLabel back = new JLabel("\u2039");
        back.setForeground(new Color(255, 255, 255, 235));
        back.setFont(new Font(WindowChrome.FONT_FAMILY, Font.PLAIN, 30));
        back.setBounds(14, 16, 32, 34);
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
        label.setFont(new Font(WindowChrome.FONT_FAMILY, Font.BOLD, 17));
        label.setBounds(50, 20, 304, 30);
        header.add(label);
        return header;
    }

    static JButton button(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = !isEnabled() ? new Color(180, 184, 192)
                        : getModel().isPressed() ? BLUE_PRESS
                        : getModel().isRollover() ? BLUE_HOVER : BLUE_BTN;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setForeground(Color.WHITE);
        button.setFont(new Font(WindowChrome.FONT_FAMILY, Font.BOLD, 13));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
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
        return JOptionPane.showConfirmDialog(parent, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
