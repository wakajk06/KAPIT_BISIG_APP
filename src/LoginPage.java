import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.AbstractBorder;

/**
 * LoginPage - KAPITBISIG Peace and Justice App
 * Frame size: 400 x 844 (fixed)
 *
 * @author kristine cassandra
 */
public class LoginPage extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(LoginPage.class.getName());

    private static final Color DARK_NAVY = new Color(26, 35, 80);
    private static final Color CREAM_BG = new Color(237, 234, 225);
    private static final Color BLUE_BTN = new Color(13, 110, 190);
    private static final Color PLACEHOLDER = new Color(170, 170, 170);
    private static final Color FIELD_BG = new Color(255, 255, 255);

    public LoginPage() {
        initComponents();
        setTitle("KAPITBISIG - Log In");
        setSize(400, 844);
        setResizable(false);
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        WindowChrome.makeBorderless(this);
        setLocationRelativeTo(null);
    }

    // ── Rounded border ────────────────────────────────────────────────────────
    static class RoundedBorder extends AbstractBorder {
        private final int r;
        private final Color c;

        RoundedBorder(int r, Color c) {
            this.r = r;
            this.c = c;
        }

        @Override
        public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c);
            g2.draw(new RoundRectangle2D.Double(x + 1, y + 1, w - 2, h - 2, r, r));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component comp) {
            return new Insets(4, 10, 4, 10);
        }
    }

    // ── Rounded blue button ───────────────────────────────────────────────────
    static class RoundButton extends JButton {
        private final Color bg;

        RoundButton(String text, Color bg) {
            super(text);
            this.bg = bg;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Arial", Font.BOLD, 15));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? bg.darker() : bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ── Text field with placeholder ───────────────────────────────────────────
    static class PlaceholderField extends JTextField {
        private final String ph;

        PlaceholderField(String ph) {
            this.ph = ph;
            setFont(new Font("Arial", Font.PLAIN, 13));
            setForeground(Color.DARK_GRAY);
            setBackground(FIELD_BG);
            setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(10, new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(PLACEHOLDER);
                g2.setFont(getFont().deriveFont(Font.PLAIN));
                FontMetrics fm = g2.getFontMetrics();
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(ph, getInsets().left, ty);
                g2.dispose();
            }
        }
    }

    // ── Password field with placeholder ──────────────────────────────────────
    static class PlaceholderPasswordField extends JPasswordField {
        private final String ph;

        PlaceholderPasswordField(String ph) {
            this.ph = ph;
            setFont(new Font("Arial", Font.PLAIN, 13));
            setForeground(Color.DARK_GRAY);
            setBackground(FIELD_BG);
            setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(10, new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getPassword().length == 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(PLACEHOLDER);
                g2.setFont(new Font("Arial", Font.PLAIN, 13));
                FontMetrics fm = g2.getFontMetrics();
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(ph, getInsets().left, ty);
                g2.dispose();
            }
        }
    }

    private void initComponents() {

        // ── Root panel — fills the full 400x844, cream background ─────────────
        JPanel root = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(CREAM_BG);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setPreferredSize(new Dimension(400, 844));

        // ── HEADER (navy, 115px tall) ─────────────────────────────────────────
        JPanel header = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(DARK_NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setBounds(0, 0, 400, 115);
        header.setOpaque(false);

        // Logo — load from file; if missing, show nothing (no white box)
        ImageIcon logoIcon = loadLogo(60);
        if (logoIcon != null) {
            JLabel logoLabel = new JLabel(logoIcon);
            logoLabel.setBounds(10, 22, 60, 60);
            header.add(logoLabel);
        }

        // KAPITBISIG brand — single HTML label, wide enough to never clip
        JLabel brand = new JLabel(
                "<html><span style='color:white;font-family:Arial Black;font-size:20pt;font-weight:bold'>KAPIT</span>"
                        + "<span style='color:#DCAA32;font-family:Arial Black;font-size:20pt;font-weight:bold'>BISIG</span></html>");
        brand.setBounds(logoIcon != null ? 76 : 20, 28, 280, 44);
        header.add(brand);

        // Gold underline
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(180, 130, 40, 150));
        sep.setBounds(logoIcon != null ? 76 : 20, 76, 230, 2);
        header.add(sep);

        root.add(header);

        // ── "LOG IN" title ────────────────────────────────────────────────────
        JLabel title = new JLabel("LOG IN", SwingConstants.CENTER);
        title.setForeground(DARK_NAVY);
        title.setFont(new Font("Arial Black", Font.BOLD, 28));
        title.setBounds(0, 140, 400, 40);
        root.add(title);

        // ── Username row ──────────────────────────────────────────────────────
        JLabel userLbl = new JLabel("Username");
        userLbl.setForeground(Color.DARK_GRAY);
        userLbl.setFont(new Font("Arial", Font.PLAIN, 14));
        userLbl.setBounds(55, 220, 100, 24);
        root.add(userLbl);

        PlaceholderField usernameField = new PlaceholderField("Enter username");
        usernameField.setBounds(165, 215, 180, 34);
        root.add(usernameField);

        // ── Password row ──────────────────────────────────────────────────────
        JLabel passLbl = new JLabel("Password");
        passLbl.setForeground(Color.DARK_GRAY);
        passLbl.setFont(new Font("Arial", Font.PLAIN, 14));
        passLbl.setBounds(55, 285, 100, 24);
        root.add(passLbl);

        PlaceholderPasswordField passwordField = new PlaceholderPasswordField("Enter password");
        passwordField.setBounds(165, 280, 180, 34);
        root.add(passwordField);

        // ── Forgot password ───────────────────────────────────────────────────
        JLabel forgot = new JLabel("<html><u>Forgot Password?</u></html>");
        forgot.setForeground(BLUE_BTN);
        forgot.setFont(new Font("Arial", Font.PLAIN, 12));
        forgot.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgot.setBounds(55, 326, 160, 20);
        root.add(forgot);

        // ── LOG IN button ─────────────────────────────────────────────────────
        RoundButton loginBtn = new RoundButton("LOG IN", BLUE_BTN);
        loginBtn.setBounds(100, 390, 200, 46);
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Enter your username and password.",
                        "Log In",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            AccountStore.Account account = AccountStore.login(username, password);
            if (account == null) {
                JOptionPane.showMessageDialog(this,
                        "No account matches that username and password.\nCreate an account first.",
                        "Log In",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            dispose();
            new HomePage(
                    account.fullName,
                    account.username,
                    account.email,
                    account.mobile,
                    account.street,
                    account.barangay,
                    account.city
            ).setVisible(true);
        });
        root.add(loginBtn);

        // ── "Don't have an account?" ──────────────────────────────────────────
        JLabel noAcct = new JLabel("Don't have an account?", SwingConstants.CENTER);
        noAcct.setForeground(Color.GRAY);
        noAcct.setFont(new Font("Arial", Font.PLAIN, 12));
        noAcct.setBounds(0, 460, 400, 20);
        root.add(noAcct);

        JLabel createLink = new JLabel("<html><u>Create Account</u></html>", SwingConstants.CENTER);
        createLink.setForeground(BLUE_BTN);
        createLink.setFont(new Font("Arial", Font.BOLD, 12));
        createLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createLink.setBounds(0, 482, 400, 20);
        createLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose();
                new CreateAccountPage().setVisible(true);
            }
        });
        root.add(createLink);

        setContentPane(root);
    }

    /** Try to load the KAPITBISIG logo; returns null if file not found. */
    private static ImageIcon loadLogo(int size) {
        String[] paths = {
                "C:/Users/kristine cassandra/Downloads/logo.png",
                "C:/Users/kristine cassandra/Downloads/Logo.png",
                "C:/Users/kristine cassandra/Downloads/KAPITBISIG_logo.png"
        };
        for (String p : paths) {
            java.io.File f = new java.io.File(p);
            if (f.exists()) {
                return new ImageIcon(
                        new ImageIcon(p).getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH));
            }
        }
        return null;
    }

    public static void main(String[] args) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new LoginPage().setVisible(true));
    }
}
