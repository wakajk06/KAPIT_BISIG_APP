import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import javax.swing.*;
import javax.swing.border.AbstractBorder;

/**
 * HomePage - KAPITBISIG Peace and Justice App
 * Frame size: 400 x 844 (fixed)
 *
 * Shows after Login or Create Account.
 * Displays: Header (logo + brand + tagline), 5 service buttons, wave footer.
 *
 * @author kristine cassandra
 */
public class HomePage extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(HomePage.class.getName());

    // ── Colours ───────────────────────────────────────────────────────────────
    private static final Color DARK_NAVY = new Color(26, 35, 80);
    private static final Color MID_NAVY = new Color(32, 60, 130);
    private static final Color CREAM_BG = new Color(237, 234, 225);
    private static final Color BTN_COLOR = new Color(28, 68, 140); // button bg
    private static final Color BTN_HOVER = new Color(20, 50, 110);
    private static final Color GOLD = new Color(220, 170, 50);
    private static final Color WHITE = Color.WHITE;

    // ── Icon directory (relative to project src/icons/) ───────────────────────
    private static final String ICON_DIR;
    static {
        // Try to resolve the icon directory relative to this class's location
        String base = System.getProperty("user.dir");
        // NetBeans runs from project root; icons are in src/icons
        String candidate = base + "/src/icons/";
        if (new File(candidate).exists()) {
            ICON_DIR = candidate;
        } else {
            // Fallback: absolute path
            ICON_DIR = "C:/Users/kristine cassandra/OneDrive/Pictures/Documents/"
                    + "NetBeansProjects/PeaceAndJustice/src/icons/";
        }
    }

    // ── User data passed from login/create account ────────────────────────────
    private String userName    = "User";
    private String userUsername = "";
    private String userEmail    = "";
    private String userMobile   = "";
    private String userStreet   = "";
    private String userBarangay = "";
    private String userCity     = "";

    /** No-arg fallback */
    public HomePage() {
        this("User", "", "", "", "", "", "");
    }

    /** Called from LoginPage – only username known */
    public HomePage(String userName) {
        this(userName, userName, "", "", "", "", "");
    }

    /** Full constructor – called from CreateAccountPage */
    public HomePage(String userName, String username, String email,
                    String mobile, String street, String barangay, String city) {
        this.userName    = (userName == null || userName.isBlank()) ? "User" : userName.trim();
        this.userUsername = username  == null ? "" : username.trim();
        this.userEmail    = email     == null ? "" : email.trim();
        this.userMobile   = mobile    == null ? "" : mobile.trim();
        this.userStreet   = street    == null ? "" : street.trim();
        this.userBarangay = barangay  == null ? "" : barangay.trim();
        this.userCity     = city      == null ? "" : city.trim();
        initComponents();
        setTitle("KAPITBISIG - Home");
        setSize(400, 844);
        setResizable(false);
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        WindowChrome.makeBorderless(this);
        setLocationRelativeTo(null);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Utility: load an icon, scale it, return ImageIcon (or null if missing)
    // ─────────────────────────────────────────────────────────────────────────
    private static ImageIcon loadIcon(String filename, int w, int h) {
        File f = new File(ICON_DIR + filename);
        if (!f.exists())
            return null;
        Image img = new ImageIcon(f.getAbsolutePath()).getImage()
                .getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Rounded border for buttons
    // ─────────────────────────────────────────────────────────────────────────
    static class RoundedBorder extends AbstractBorder {
        private final int r;
        private final Color c;

        RoundedBorder(int r, Color c) {
            this.r = r;
            this.c = c;
        }

        @Override
        public void paintBorder(Component comp, Graphics g,
                int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c);
            g2.draw(new RoundRectangle2D.Double(x + 1, y + 1, w - 2, h - 2, r, r));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component comp) {
            return new Insets(0, 0, 0, 0);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Service button — dark navy rounded rectangle with icon + label
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel makeServiceButton(String iconFile, String label,
            Runnable onClick) {
        JPanel btn = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BTN_COLOR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Icon area (left square block, slightly lighter)
        JPanel iconArea = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(MID_NAVY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        iconArea.setOpaque(false);
        iconArea.setBounds(8, 6, 50, 52);

        ImageIcon icon = loadIcon(iconFile, 32, 32);
        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setBounds(0, 0, 52, 52);
        iconArea.add(iconLbl);

        // Vertical divider line
        JPanel divLine = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(255, 255, 255, 60));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        divLine.setBounds(60, 10, 2, 44);
        divLine.setOpaque(false);

        // Label
        JLabel textLbl = new JLabel(label, SwingConstants.CENTER);
        textLbl.setForeground(WHITE);
        textLbl.setFont(new Font("Arial", Font.BOLD, 17));
        textLbl.setBounds(66, 0, 278, 64);

        btn.add(iconArea);
        btn.add(divLine);
        btn.add(textLbl);

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.putClientProperty("hovered", true);
                btn.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.putClientProperty("hovered", false);
                btn.repaint();
            }

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (onClick != null)
                    onClick.run();
            }
        });

        return btn;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Build the UI
    // ─────────────────────────────────────────────────────────────────────────
    private void initComponents() {

        // ── Root panel (cream background) ─────────────────────────────────────
        JPanel root = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                // Cream body
                g2.setColor(CREAM_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setPreferredSize(new Dimension(400, 844));

        // ── HEADER (navy, 130px) ──────────────────────────────────────────────
        JPanel header = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                // Navy fill
                g2.setColor(DARK_NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Faint decorative icon silhouettes (top right area)
                g2.setColor(new Color(255, 255, 255, 18));
                g2.setFont(new Font("Arial", Font.BOLD, 56));
                g2.drawString("\u2696", 300, 90); // scales
                g2.setFont(new Font("Arial", Font.BOLD, 44));
                g2.drawString("\u260E", 240, 70); // phone
                g2.dispose();
            }
        };
        header.setBounds(0, 0, 400, 130);
        header.setOpaque(false);

        // Logo
        ImageIcon logo = loadIcon("../icons/home_bg.png", 65, 65);
        // Try the actual KAPITBISIG logo first
        ImageIcon logoActual = null;
        for (String p : new String[] {
                "C:/Users/kristine cassandra/Downloads/logo.png",
                "C:/Users/kristine cassandra/Downloads/Logo.png" }) {
            if (new File(p).exists()) {
                logoActual = new ImageIcon(
                        new ImageIcon(p).getImage().getScaledInstance(65, 65, Image.SCALE_SMOOTH));
                break;
            }
        }
        if (logoActual != null) {
            JLabel logoLbl = new JLabel(logoActual);
            logoLbl.setBounds(8, 10, 65, 65);
            header.add(logoLbl);
        }

        // Brand: KAPIT (white) BISIG (gold)
        int bx = logoActual != null ? 80 : 16;
        JLabel brand = new JLabel(
                "<html><span style='color:white;font-family:Arial Black;font-size:18pt;font-weight:bold'>KAPIT</span>"
                        + "<span style='color:#DCAA32;font-family:Arial Black;font-size:18pt;font-weight:bold'>BISIG</span></html>");
        brand.setBounds(bx, 10, 260, 36);
        header.add(brand);

        // "Help. Support. Safety." — bold white italic
        JLabel tagline1 = new JLabel("Help. Support. Safety.");
        tagline1.setForeground(WHITE);
        tagline1.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 15));
        tagline1.setBounds(bx, 48, 280, 22);
        header.add(tagline1);

        // Smaller tagline
        JLabel tagline2 = new JLabel("A SAFER AND MORE PREPARED COMMUNITY FOR EVERYONE");
        tagline2.setForeground(new Color(190, 200, 230));
        tagline2.setFont(new Font("Arial", Font.PLAIN, 8));
        tagline2.setBounds(bx, 72, 300, 16);
        header.add(tagline2);

        // ── Profile avatar (top-right of header) ─────────────────────────────
        // Load avatar image once before the panel is built
        final Image avatarImg;
        {
            // Try ICON_DIR first, then absolute fallback paths
            String[] avatarPaths = {
                ICON_DIR + "avatar.png",
                "C:/Users/kristine cassandra/OneDrive/Pictures/Documents/NetBeansProjects/PeaceAndJustice/src/icons/avatar.png"
            };
            Image tmp = null;
            for (String p : avatarPaths) {
                File f = new File(p);
                if (f.exists()) {
                    tmp = new ImageIcon(f.getAbsolutePath()).getImage();
                    break;
                }
            }
            avatarImg = tmp;
        }

        JPanel profileBtn = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                // Circular clip
                g2.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, w, h));
                if (avatarImg != null) {
                    g2.drawImage(avatarImg, 0, 0, w, h, null);
                } else {
                    // Fallback: gray circle
                    g2.setColor(new Color(150, 150, 160));
                    g2.fillOval(0, 0, w, h);
                }
                // White border ring
                g2.setClip(null);
                g2.setColor(new Color(255, 255, 255, 160));
                g2.setStroke(new java.awt.BasicStroke(2f));
                g2.drawOval(1, 1, w - 2, h - 2);
                g2.dispose();
            }
        };
        profileBtn.setBounds(302, 30, 54, 54);
        profileBtn.setOpaque(false);
        profileBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profileBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new ProfilePage(userName, userUsername, userEmail,
                        userMobile, userStreet, userBarangay, userCity)
                        .setVisible(true);
            }
        });
        header.add(profileBtn);

        // Full name label — centred under avatar
        JLabel nameLabel = new JLabel(userName, SwingConstants.CENTER);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 10));
        nameLabel.setBounds(274, 86, 110, 16);
        header.add(nameLabel);

        root.add(header);

        // ── SERVICE BUTTONS ───────────────────────────────────────────────────
        // Frame insets ~8px total; content area ≈ 392px
        // Left margin = 22px, right margin = 22px → bw = 392 - 44 = 348
        int bw = 348, bh = 64;
        int bStartX = 22;
        int bStartY = 152;
        int bSpacing = 10;

        String[][] services = {
                { "icon_phone.png", "Emergency" },
                { "icon_hospital.png", "Healthcare" },
                { "icon_scales.png", "Legal Aid" },
                { "icon_chat.png", "Reports" },
                { "icon_alert.png", "About" },
        };

        for (int i = 0; i < services.length; i++) {
            final String svcName = services[i][1];
            JPanel btn = makeServiceButton(services[i][0], svcName, () -> {
                if ("Emergency".equals(svcName)) {
                    new EmergencyPage().setVisible(true);
                } else if ("Healthcare".equals(svcName)) {
                    new HealthcarePage(userStreet, userBarangay, userCity).setVisible(true);
                } else if ("Legal Aid".equals(svcName)) {
                    new LegalAidPage(userUsername, userName, fullAddress(), userMobile).setVisible(true);
                } else if ("Reports".equals(svcName)) {
                    new ReportPage(userUsername, userName, fullAddress()).setVisible(true);
                } else if ("About".equals(svcName)) {
                    new AboutPage().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this,
                            svcName + " section coming soon!", svcName,
                            JOptionPane.INFORMATION_MESSAGE);
                }
            });
            btn.setBounds(bStartX, bStartY + i * (bh + bSpacing), bw, bh);
            root.add(btn);
        }

        // ── WAVE FOOTER ───────────────────────────────────────────────────────
        JPanel waveFooter = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Back wave (lighter navy)
                g2.setColor(new Color(32, 60, 130));
                int[] xBack = new int[w + 2];
                int[] yBack = new int[w + 2];
                for (int x = 0; x < w; x++) {
                    double rad = (x / (double) w) * 2 * Math.PI;
                    yBack[x] = (int) (h * 0.38 + Math.sin(rad + 0.8) * h * 0.18);
                    xBack[x] = x;
                }
                xBack[w] = w;
                yBack[w] = h;
                xBack[w + 1] = 0;
                yBack[w + 1] = h;
                // close the shape at bottom
                int[] xbPoly = new int[w + 3];
                int[] ybPoly = new int[w + 3];
                System.arraycopy(xBack, 0, xbPoly, 0, w);
                xbPoly[w] = w;
                ybPoly[w] = h;
                xbPoly[w + 1] = 0;
                ybPoly[w + 1] = h;
                xbPoly[w + 2] = 0;
                ybPoly[w + 2] = yBack[0];
                System.arraycopy(yBack, 0, ybPoly, 0, w);
                g2.fillPolygon(xbPoly, ybPoly, w + 3);

                // Front wave (dark navy)
                g2.setColor(DARK_NAVY);
                int[] xFront = new int[w];
                int[] yFront = new int[w];
                for (int x = 0; x < w; x++) {
                    double rad = (x / (double) w) * 2 * Math.PI;
                    yFront[x] = (int) (h * 0.6 + Math.sin(rad) * h * 0.18);
                    xFront[x] = x;
                }
                int[] xfPoly = new int[w + 3];
                int[] yfPoly = new int[w + 3];
                System.arraycopy(xFront, 0, xfPoly, 0, w);
                xfPoly[w] = w;
                yfPoly[w] = h;
                xfPoly[w + 1] = 0;
                yfPoly[w + 1] = h;
                xfPoly[w + 2] = 0;
                yfPoly[w + 2] = yFront[0];
                System.arraycopy(yFront, 0, yfPoly, 0, w);
                g2.fillPolygon(xfPoly, yfPoly, w + 3);

                g2.dispose();
            }
        };
        waveFooter.setBounds(0, 724, 400, 120);
        waveFooter.setOpaque(false);
        root.add(waveFooter);

        setContentPane(root);
    }

    private String fullAddress() {
        String address = userStreet;
        if (!userBarangay.isEmpty()) {
            address = address.isEmpty() ? userBarangay : address + ", " + userBarangay;
        }
        if (!userCity.isEmpty()) {
            address = address.isEmpty() ? userCity : address + ", " + userCity;
        }
        return address;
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
        java.awt.EventQueue.invokeLater(() -> new HomePage().setVisible(true));
    }
}
