import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.AbstractBorder;

/**
 * CreateAccountPage - KAPITBISIG Peace and Justice App
 * Frame size: 400 x 844 (fixed, mouse-wheel scrollable content inside)
 *
 * @author kristine cassandra
 */
public class CreateAccountPage extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(CreateAccountPage.class.getName());

    private static final Color DARK_NAVY = new Color(26, 35, 80);
    private static final Color CREAM_BG = new Color(237, 234, 225);
    private static final Color BLUE_BTN = new Color(13, 110, 190);
    private static final Color FIELD_BG = new Color(255, 255, 255);
    private static final Color PLACEHOLDER = new Color(170, 170, 170);
    private static final Color GOLD = new Color(220, 170, 50);
    private static final Color SECTION_HDR = new Color(26, 35, 80);
    private static final Color DIVIDER = new Color(180, 175, 165);

    public CreateAccountPage() {
        initComponents();
        setTitle("KAPITBISIG - Create Account");
        setSize(400, 844);
        setResizable(false);
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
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

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.DARK_GRAY);
        l.setFont(new Font("Arial", Font.PLAIN, 13));
        return l;
    }

    private JLabel sectionHdr(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(SECTION_HDR);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        return l;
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

    private void initComponents() {

        // ════════════════════════════════════════════════════════════════
        // CONTENT PANEL (wider than frame height so it scrolls)
        // The header is 160px tall:
        // 0-60 = logo row
        // 60-110 = "Create an Account" title
        // 110-130 = subtitle
        // 130-160 = gold divider + breathing room
        // ════════════════════════════════════════════════════════════════
        final int HEADER_H = 160;

        JPanel content = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                // cream below the header
                g.setColor(CREAM_BG);
                g.fillRect(0, HEADER_H, getWidth(), getHeight() - HEADER_H);
            }
        };
        content.setPreferredSize(new Dimension(400, 1020));
        content.setOpaque(false); // let the scroll pane background show through

        // ── HEADER ───────────────────────────────────────────────────────────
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
        header.setBounds(0, 0, 400, HEADER_H);
        header.setOpaque(false);

        // Logo (optional — only shown if file exists)
        ImageIcon logoIcon = loadLogo(55);
        if (logoIcon != null) {
            JLabel logoLbl = new JLabel(logoIcon);
            logoLbl.setBounds(10, 14, 55, 55);
            header.add(logoLbl);
        }

        // KAPITBISIG brand name
        int brandX = logoIcon != null ? 72 : 20;
        JLabel brand = new JLabel(
                "<html><span style='color:white;font-family:Arial Black;font-size:19pt;font-weight:bold'>KAPIT</span>"
                        + "<span style='color:#DCAA32;font-family:Arial Black;font-size:19pt;font-weight:bold'>BISIG</span></html>");
        brand.setBounds(brandX, 18, 280, 42);
        header.add(brand);

        // Gold separator below brand row
        JSeparator lineBrand = new JSeparator();
        lineBrand.setForeground(new Color(180, 130, 40, 150));
        lineBrand.setBounds(brandX, 64, 230, 2);
        header.add(lineBrand);

        // "Create an Account" title — in the header, below the brand
        JLabel titleLbl = new JLabel("Create an Account");
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("Arial Black", Font.BOLD, 18));
        titleLbl.setBounds(16, 72, 350, 30);
        header.add(titleLbl);

        // Subtitle
        JLabel subLbl = new JLabel("Join the Peace and Justice Community");
        subLbl.setForeground(new Color(190, 195, 220));
        subLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        subLbl.setBounds(16, 104, 340, 18);
        header.add(subLbl);

        content.add(header);

        // ════════════════════════════════════════════════════════════════
        // FORM — starts at y = HEADER_H + padding
        // ════════════════════════════════════════════════════════════════
        int y = HEADER_H + 16;
        int LX = 20;
        int FX = 20;
        int FW = 360;
        int FH = 36;
        int GAP = 6;
        int SGAP = 16;

        // ── PERSONAL INFORMATION ──────────────────────────────────────────────
        JLabel persHdr = sectionHdr("PERSONAL INFORMATION");
        persHdr.setBounds(LX, y, 300, 20);
        content.add(persHdr);
        y += 26;

        content.add(lbl("Full Name")).setBounds(LX, y, 200, 18);
        y += 18 + GAP;
        PlaceholderField fullName = new PlaceholderField("Enter your full name");
        fullName.setBounds(FX, y, FW, FH);
        content.add(fullName);
        y += FH + SGAP;

        content.add(lbl("Email Address")).setBounds(LX, y, 200, 18);
        y += 18 + GAP;
        PlaceholderField email = new PlaceholderField("Enter your Email");
        email.setBounds(FX, y, FW, FH);
        content.add(email);
        y += FH + SGAP;

        content.add(lbl("Username")).setBounds(LX, y, 200, 18);
        y += 18 + GAP;
        PlaceholderField username = new PlaceholderField("Enter your Username");
        username.setBounds(FX, y, FW, FH);
        content.add(username);
        y += FH + SGAP;

        content.add(lbl("Mobile Number")).setBounds(LX, y, 200, 18);
        y += 18 + GAP;
        PlaceholderField mobile = new PlaceholderField("Enter your mobile number");
        mobile.setBounds(FX, y, FW, FH);
        content.add(mobile);
        y += FH + SGAP;

        content.add(lbl("Password")).setBounds(LX, y, 200, 18);
        y += 18 + GAP;
        PlaceholderPasswordField password = new PlaceholderPasswordField("Create a Password");
        password.setBounds(FX, y, FW, FH);
        content.add(password);
        y += FH + 22;

        // Divider
        JSeparator divider = new JSeparator();
        divider.setForeground(DIVIDER);
        divider.setBounds(LX, y, FW, 1);
        content.add(divider);
        y += 16;

        // ── ADDRESS INFORMATION ───────────────────────────────────────────────
        JLabel addrHdr = sectionHdr("ADDRESS INFORMATION");
        addrHdr.setBounds(LX, y, 300, 20);
        content.add(addrHdr);
        y += 26;

        content.add(lbl("House No. / Street")).setBounds(LX, y, 200, 18);
        y += 18 + GAP;
        PlaceholderField street = new PlaceholderField("Enter your street address");
        street.setBounds(FX, y, FW, FH);
        content.add(street);
        y += FH + SGAP;

        content.add(lbl("Barangay")).setBounds(LX, y, 200, 18);
        y += 18 + GAP;
        PlaceholderField barangay = new PlaceholderField("Enter your Barangay");
        barangay.setBounds(FX, y, FW, FH);
        content.add(barangay);
        y += FH + SGAP;

        content.add(lbl("City / Municipality")).setBounds(LX, y, 200, 18);
        y += 18 + GAP;
        PlaceholderField city = new PlaceholderField("Enter your city or municipality");
        city.setBounds(FX, y, FW, FH);
        content.add(city);
        y += FH + SGAP;

        content.add(lbl("Emergency Contact Number (Optional)")).setBounds(LX, y, 300, 18);
        y += 18 + GAP;
        PlaceholderField emergency = new PlaceholderField("Enter a trusted contact number");
        emergency.setBounds(FX, y, FW, FH);
        content.add(emergency);
        y += FH + 28;

        // ── CREATE ACCOUNT button ─────────────────────────────────────────────
        RoundButton createBtn = new RoundButton("CREATE ACCOUNT", BLUE_BTN);
        createBtn.setBounds(50, y, 300, 46);
        createBtn.addActionListener(e -> {
            String name = fullName.getText().trim();
            String mail = email.getText().trim();
            String user = username.getText().trim();
            String phone = mobile.getText().trim();
            String pass = new String(password.getPassword());
            String house = street.getText().trim();
            String brgy = barangay.getText().trim();
            String place = city.getText().trim();

            java.util.List<String> missing = new java.util.ArrayList<>();
            if (name.isEmpty()) missing.add("Full Name");
            if (mail.isEmpty()) missing.add("Email Address");
            if (user.isEmpty()) missing.add("Username");
            if (phone.isEmpty()) missing.add("Mobile Number");
            if (pass.isEmpty()) missing.add("Password");
            if (house.isEmpty()) missing.add("House No. / Street");
            if (brgy.isEmpty()) missing.add("Barangay");
            if (place.isEmpty()) missing.add("City / Municipality");

            if (!missing.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please complete all required information:\n- " + String.join("\n- ", missing),
                        "Create Account",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (AccountStore.usernameExists(user)) {
                JOptionPane.showMessageDialog(this,
                        "That username is already used. Choose another one.",
                        "Create Account",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            AccountStore.add(new AccountStore.Account(
                    name, user, mail, phone, pass, house, brgy, place));
            dispose();
            new HomePage(name, user, mail, phone, house, brgy, place).setVisible(true);
        });
        content.add(createBtn);
        y += 46 + 18;

        // ── Back to login link ────────────────────────────────────────────────
        JLabel backLbl = new JLabel("<html>Already have an account? <u>Log In</u></html>",
                SwingConstants.CENTER);
        backLbl.setForeground(BLUE_BTN);
        backLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        backLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLbl.setBounds(0, y, 400, 20);
        backLbl.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose();
                new LoginPage().setVisible(true);
            }
        });
        content.add(backLbl);
        y += 36;

        // Update the preferred height so scroll reaches the bottom
        content.setPreferredSize(new Dimension(400, y));

        // ════════════════════════════════════════════════════════════════
        // SCROLL PANE — no visible scrollbar (mouse wheel scrolls)
        // ════════════════════════════════════════════════════════════════
        JScrollPane scroll = new JScrollPane(content,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CREAM_BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Enable mouse-wheel scrolling even without a visible scrollbar
        content.addMouseWheelListener(e -> {
            JScrollBar bar = scroll.getVerticalScrollBar();
            bar.setValue(bar.getValue() + e.getUnitsToScroll() * 16);
        });

        setContentPane(scroll);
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
        java.awt.EventQueue.invokeLater(() -> new CreateAccountPage().setVisible(true));
    }
}
