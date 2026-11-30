import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import javax.swing.*;
import javax.swing.border.AbstractBorder;

/**
 * ProfilePage - KAPITBISIG Peace and Justice App
 * Frame size: 400 x 844 (fixed)
 *
 * Shows personal information of the logged-in user.
 * Opened when user clicks the profile avatar on HomePage.
 *
 * @author kristine cassandra
 */
public class ProfilePage extends javax.swing.JFrame {

    // ── Colours ───────────────────────────────────────────────────────────────
    private static final Color DARK_NAVY  = new Color(26, 35, 80);
    private static final Color CREAM_BG   = new Color(237, 234, 225);
    private static final Color BLUE_BTN   = new Color(13, 110, 190);
    private static final Color FIELD_BG   = new Color(255, 255, 255);
    private static final Color LABEL_FG   = new Color(60, 60, 80);
    private static final Color FIELD_FG   = new Color(30, 30, 50);
    private static final Color WHITE      = Color.WHITE;

    // ── Icon directory ────────────────────────────────────────────────────────
    private static final String ICON_DIR;
    static {
        String base = System.getProperty("user.dir");
        String candidate = base + "/src/icons/";
        if (new File(candidate).exists()) {
            ICON_DIR = candidate;
        } else {
            ICON_DIR = "C:/Users/kristine cassandra/OneDrive/Pictures/Documents/"
                     + "NetBeansProjects/PeaceAndJustice/src/icons/";
        }
    }

    // ── User data ─────────────────────────────────────────────────────────────
    private final String fullName;
    private final String username;
    private final String email;
    private final String mobile;
    private final String street;
    private final String barangay;
    private final String city;

    // ── Constructors ──────────────────────────────────────────────────────────
    public ProfilePage(String fullName, String username, String email,
                       String mobile, String street, String barangay, String city) {
        this.fullName = nvl(fullName);
        this.username = nvl(username);
        this.email    = nvl(email);
        this.mobile   = nvl(mobile);
        this.street   = nvl(street);
        this.barangay = nvl(barangay);
        this.city     = nvl(city);
        initComponents();
        setTitle("KAPITBISIG - Profile");
        setSize(400, 844);
        setResizable(false);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    /** Fallback: called from LoginPage which only knows the username */
    public ProfilePage(String username) {
        this("", username, "", "", "", "", "");
    }

    private static String nvl(String s) {
        return (s == null || s.isBlank()) ? "" : s.trim();
    }

    // ── Rounded border for read-only fields ───────────────────────────────────
    static class RoundedBorder extends AbstractBorder {
        private final int r;
        private final Color c;
        RoundedBorder(int r, Color c) { this.r = r; this.c = c; }

        @Override
        public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c);
            g2.draw(new RoundRectangle2D.Double(x + 1, y + 1, w - 2, h - 2, r, r));
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component comp) { return new Insets(4, 10, 4, 10); }
    }

    // ── Build a read-only display field ───────────────────────────────────────
    private JTextField infoField(String value) {
        JTextField f = new JTextField(value);
        f.setEditable(false);
        f.setBackground(FIELD_BG);
        f.setForeground(FIELD_FG);
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        f.setBorder(new RoundedBorder(10, new Color(200, 200, 215)));
        f.setOpaque(true);
        return f;
    }

    // ── Build a small label ───────────────────────────────────────────────────
    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(LABEL_FG);
        l.setFont(new Font("Arial", Font.BOLD, 12));
        return l;
    }

    // ── Build the UI ──────────────────────────────────────────────────────────
    private void initComponents() {

        // ── Root panel (cream background + wave footer) ───────────────────────
        JPanel root = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(CREAM_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Wave footer (same style as HomePage)
                int W = getWidth(), H = getHeight();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Back wave (lighter)
                g2.setColor(new Color(32, 60, 130, 160));
                int[] xb = new int[W + 2], yb = new int[W + 2];
                for (int i = 0; i < W; i++) {
                    xb[i] = i;
                    yb[i] = H - 55 + (int)(18 * Math.sin((i / (double) W) * 2 * Math.PI + 0.6));
                }
                xb[W] = W; yb[W] = H; xb[W+1-1] = W; yb[W+1-1] = H;
                // Simple fill with polygon
                int[] px = new int[W + 2], py = new int[W + 2];
                for (int i = 0; i < W; i++) {
                    px[i] = i;
                    py[i] = H - 55 + (int)(18 * Math.sin((i / (double) W) * 2 * Math.PI + 0.6));
                }
                px[W] = W; py[W] = H; px[W] = W;
                // Front wave
                int[] xf = new int[W + 2], yf = new int[W + 2];
                for (int i = 0; i < W; i++) {
                    xf[i] = i;
                    yf[i] = H - 38 + (int)(14 * Math.sin((i / (double) W) * 2 * Math.PI));
                }
                xf[W] = W; yf[W] = H;
                g2.setColor(new Color(26, 35, 80, 200));
                g2.fillPolygon(xf, yf, W + 1);
                // Middle wave
                int[] xm = new int[W + 2], ym = new int[W + 2];
                for (int i = 0; i < W; i++) {
                    xm[i] = i;
                    ym[i] = H - 48 + (int)(16 * Math.sin((i / (double) W) * 2 * Math.PI + 1.0));
                }
                xm[W] = W; ym[W] = H;
                g2.setColor(new Color(13, 110, 190, 130));
                g2.fillPolygon(xm, ym, W + 1);
                g2.dispose();
            }
        };
        root.setPreferredSize(new Dimension(400, 844));

        // ── HEADER (navy, 70px) ───────────────────────────────────────────────
        JPanel header = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(DARK_NAVY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setBounds(0, 0, 400, 70);
        header.setOpaque(false);

        // Back arrow button
        JLabel backArrow = new JLabel("←");
        backArrow.setForeground(WHITE);
        backArrow.setFont(new Font("Arial", Font.BOLD, 22));
        backArrow.setBounds(14, 20, 36, 30);
        backArrow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backArrow.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose(); // close profile page, return to home
            }
        });
        header.add(backArrow);

        // "Personal Information" title
        JLabel title = new JLabel("Personal Information");
        title.setForeground(WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 17));
        title.setBounds(54, 20, 300, 30);
        header.add(title);

        root.add(header);

        // ── Scrollable content ────────────────────────────────────────────────
        JPanel content = new JPanel(null);
        content.setBackground(CREAM_BG);
        content.setOpaque(true);

        int y = 20;

        // ── Avatar circle ─────────────────────────────────────────────────────
        final Image avatarImg;
        {
            String[] avatarPaths = {
                ICON_DIR + "avatar.png",
                "C:/Users/kristine cassandra/OneDrive/Pictures/Documents/NetBeansProjects/PeaceAndJustice/src/icons/avatar.png"
            };
            Image tmp = null;
            for (String p : avatarPaths) {
                File f = new File(p);
                if (f.exists()) { tmp = new ImageIcon(f.getAbsolutePath()).getImage(); break; }
            }
            avatarImg = tmp;
        }

        int avatarSize = 90;
        int avatarX = (380 - avatarSize) / 2;   // centred in 380px content
        JPanel avatarPanel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, w, h));
                if (avatarImg != null) {
                    g2.drawImage(avatarImg, 0, 0, w, h, null);
                } else {
                    g2.setColor(new Color(150, 150, 160));
                    g2.fillOval(0, 0, w, h);
                }
                g2.setClip(null);
                g2.setColor(new Color(200, 200, 215));
                g2.setStroke(new java.awt.BasicStroke(2f));
                g2.drawOval(1, 1, w - 2, h - 2);
                g2.dispose();
            }
        };
        avatarPanel.setBounds(avatarX, y, avatarSize, avatarSize);
        avatarPanel.setOpaque(false);
        content.add(avatarPanel);
        y += avatarSize + 12;

        // Full name below avatar
        String displayName = fullName.isEmpty() ? username : fullName;
        JLabel nameDisplay = new JLabel(displayName, SwingConstants.CENTER);
        nameDisplay.setForeground(FIELD_FG);
        nameDisplay.setFont(new Font("Arial", Font.BOLD, 18));
        nameDisplay.setBounds(20, y, 360, 26);
        content.add(nameDisplay);
        y += 26 + 20;

        // ── Info fields ───────────────────────────────────────────────────────
        int LX = 24, FX = 24, FW = 352, FH = 38, GAP = 4, SGAP = 14;

        // Full Name
        content.add(lbl("Full Name")).setBounds(LX, y, 300, 16);
        y += 16 + GAP;
        JTextField fnField = infoField(fullName);
        fnField.setBounds(FX, y, FW, FH);
        content.add(fnField);
        y += FH + SGAP;

        // Username
        content.add(lbl("Username")).setBounds(LX, y, 300, 16);
        y += 16 + GAP;
        JTextField unField = infoField(username);
        unField.setBounds(FX, y, FW, FH);
        content.add(unField);
        y += FH + SGAP;

        // Email
        content.add(lbl("Email")).setBounds(LX, y, 300, 16);
        y += 16 + GAP;
        JTextField emField = infoField(email);
        emField.setBounds(FX, y, FW, FH);
        content.add(emField);
        y += FH + SGAP;

        // Mobile Number
        content.add(lbl("Mobile Number")).setBounds(LX, y, 300, 16);
        y += 16 + GAP;
        JTextField mbField = infoField(mobile);
        mbField.setBounds(FX, y, FW, FH);
        content.add(mbField);
        y += FH + SGAP;

        // House No./St.
        content.add(lbl("House No./St.")).setBounds(LX, y, 300, 16);
        y += 16 + GAP;
        JTextField stField = infoField(street);
        stField.setBounds(FX, y, FW, FH);
        content.add(stField);
        y += FH + SGAP;

        // Barangay
        content.add(lbl("Barangay")).setBounds(LX, y, 300, 16);
        y += 16 + GAP;
        JTextField brField = infoField(barangay);
        brField.setBounds(FX, y, FW, FH);
        content.add(brField);
        y += FH + SGAP;

        // City/Municipality
        content.add(lbl("City/Municipality")).setBounds(LX, y, 300, 16);
        y += 16 + GAP;
        JTextField ctField = infoField(city);
        ctField.setBounds(FX, y, FW, FH);
        content.add(ctField);
        y += FH + 24;

        // ── Log out button ────────────────────────────────────────────────────
        JPanel logoutBtn = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BLUE_BTN);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.dispose();
            }
        };
        logoutBtn.setOpaque(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        int btnW = 180, btnH = 42;
        int btnX = (400 - btnW) / 2;
        logoutBtn.setBounds(btnX, y, btnW, btnH);

        JLabel logoutLbl = new JLabel("Log out", SwingConstants.CENTER);
        logoutLbl.setForeground(WHITE);
        logoutLbl.setFont(new Font("Arial", Font.BOLD, 14));
        logoutLbl.setBounds(0, 0, btnW, btnH);
        logoutBtn.add(logoutLbl);

        logoutBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                // Log out: close all windows and return to WelcomePage
                dispose();
                // Find and dispose the HomePage behind us
                for (java.awt.Window w : java.awt.Window.getWindows()) {
                    w.dispose();
                }
                new WelcomePage().setVisible(true);
            }
        });
        content.add(logoutBtn);
        y += btnH + 80;  // extra space before wave footer

        // Set total content panel height
        content.setPreferredSize(new Dimension(400, y));

        // ── Scroll pane ───────────────────────────────────────────────────────
        JScrollPane scroll = new JScrollPane(content,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBounds(0, 70, 400, 844 - 70);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CREAM_BG);
        scroll.addMouseWheelListener(evt -> {
            int notches = evt.getWheelRotation();
            JScrollBar sb = scroll.getVerticalScrollBar();
            sb.setValue(sb.getValue() + notches * 16);
        });
        content.addMouseWheelListener(evt -> {
            int notches = evt.getWheelRotation();
            JScrollBar sb = scroll.getVerticalScrollBar();
            sb.setValue(sb.getValue() + notches * 16);
        });

        root.add(scroll);

        setContentPane(root);
    }
}
