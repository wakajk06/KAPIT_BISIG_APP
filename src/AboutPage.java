import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import javax.swing.*;

/**
 * About screen opened from HomePage.
 * Frame size: 400 x 844 (fixed)
 */
public class AboutPage extends javax.swing.JFrame {

    private static final Color DARK_NAVY = new Color(26, 35, 80);
    private static final Color MID_NAVY  = new Color(32, 60, 130);
    private static final Color CREAM_BG  = new Color(237, 234, 225);
    private static final Color GOLD      = new Color(220, 170, 50);
    private static final Color TEXT_DARK = new Color(32, 38, 62);
    private static final Color BORDER_C  = new Color(210, 212, 224);

    private static final String ICON_DIR;
    static {
        String candidate = System.getProperty("user.dir") + "/src/icons/";
        if (new File(candidate).exists()) {
            ICON_DIR = candidate;
        } else {
            ICON_DIR = "C:/Users/kristine cassandra/OneDrive/Pictures/Documents/"
                    + "NetBeansProjects/PeaceAndJustice/src/icons/";
        }
    }

    public AboutPage() {
        initComponents();
        setTitle("KAPITBISIG - About");
        setSize(400, 844);
        setResizable(false);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        WindowChrome.makeBorderless(this);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        JPanel root = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CREAM_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                paintWaves(g2, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setPreferredSize(new Dimension(400, 844));

        // ── HEADER ────────────────────────────────────────────────────────────
        Image watermark = EmergencyPage.loadWhiteIcon(ICON_DIR + "icon_alert.png", 78);
        JPanel header = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(DARK_NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                if (watermark != null) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f));
                    g2.drawImage(watermark, 312, 20, null);
                }
                g2.dispose();
            }
        };
        header.setBounds(0, 0, 400, 118);
        header.setOpaque(false);

        JLabel back = new JLabel("\u2190");
        back.setForeground(Color.WHITE);
        back.setFont(new Font("Arial", Font.BOLD, 22));
        back.setBounds(8, 14, 28, 28);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose();
            }
        });
        header.add(back);

        ImageIcon logo = EmergencyPage.loadLogo(56);
        int textX = 44;
        if (logo != null) {
            JLabel logoLabel = new JLabel(logo);
            logoLabel.setBounds(36, 10, 56, 56);
            header.add(logoLabel);
            textX = 100;
        }

        JLabel brand = new JLabel(
                "<html><span style='color:#DCAA32;font-family:Arial Black;font-size:16pt;font-weight:bold'>KAPIT</span>"
                        + "<span style='color:white;font-family:Arial Black;font-size:16pt;font-weight:bold'>BISIG</span></html>");
        brand.setBounds(textX, 8, 220, 32);
        header.add(brand);

        Image alertIcon = EmergencyPage.loadWhiteIcon(ICON_DIR + "icon_alert.png", 22);
        if (alertIcon != null) {
            JLabel iconLbl = new JLabel(new ImageIcon(alertIcon));
            iconLbl.setBounds(textX, 46, 22, 22);
            header.add(iconLbl);
        }

        JLabel title = new JLabel("ABOUT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setBounds(textX + 28, 44, 230, 26);
        header.add(title);

        root.add(header);

        // ── SECTION HEADING ───────────────────────────────────────────────────
        JLabel heading = new JLabel("About Kapit-Bisig", SwingConstants.CENTER);
        heading.setForeground(DARK_NAVY);
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setBounds(24, 138, 344, 28);
        root.add(heading);

        JPanel accent = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(GOLD);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
            }
        };
        accent.setBounds(156, 170, 80, 4);
        accent.setOpaque(false);
        root.add(accent);

        // ── ABOUT CONTENT CARD ────────────────────────────────────────────────
        String aboutHtml = "<html><div style='width:296px; font-family:Arial; font-size:11.5pt; color:#20263E; line-height:1.45;'>"
                + "<p style='margin-top:0; margin-bottom:14px;'>"
                + "<b>Kapit-Bisig</b> is a Peace and Justice Assistance System created to help individuals and families "
                + "who struggle financially and cannot easily afford essential services such as legal assistance and healthcare. "
                + "This system aims to connect people with accessible and affordable services, including free or low-cost legal support, "
                + "nearby healthcare facilities, emergency hotlines, and a platform for reporting community concerns."
                + "</p>"
                + "<p style='margin-top:0; margin-bottom:14px;'>"
                + "Through this system, we hope to lessen the difficulties faced by people with limited financial resources "
                + "by providing them with information and access to the assistance they need."
                + "</p>"
                + "<p style='margin-top:0; margin-bottom:0; padding:10px 12px; background-color:#F4F2EC; border-left:4px solid #DCAA32;'>"
                + "<b>Our Mission:</b><br>"
                + "Our mission is to promote equality, fairness, and compassion by making essential services more accessible "
                + "to everyone, regardless of their financial situation."
                + "</p>"
                + "</div></html>";

        JLabel body = new JLabel(aboutHtml);
        body.setVerticalAlignment(SwingConstants.TOP);
        Dimension textSize = body.getPreferredSize();
        int pad = 20;
        int cardH = textSize.height + pad * 2;
        body.setBounds(pad, pad, 304, textSize.height);

        JPanel card = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 18, 18));
                g2.setColor(BORDER_C);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 18, 18));
                g2.dispose();
            }
        };
        card.setBounds(24, 190, 344, cardH);
        card.setOpaque(false);
        card.add(body);

        root.add(card);
        setContentPane(root);
    }

    private static void paintWaves(Graphics2D g2, int w, int h) {
        g2.setColor(MID_NAVY);
        int[] xBack = new int[w + 3];
        int[] yBack = new int[w + 3];
        for (int x = 0; x < w; x++) {
            xBack[x] = x;
            yBack[x] = (int) (h - 68 + Math.sin((x / (double) w) * 2 * Math.PI + 0.8) * 18);
        }
        xBack[w] = w;
        yBack[w] = h;
        xBack[w + 1] = 0;
        yBack[w + 1] = h;
        xBack[w + 2] = 0;
        yBack[w + 2] = yBack[0];
        g2.fillPolygon(xBack, yBack, w + 3);

        g2.setColor(DARK_NAVY);
        int[] xFront = new int[w + 3];
        int[] yFront = new int[w + 3];
        for (int x = 0; x < w; x++) {
            xFront[x] = x;
            yFront[x] = (int) (h - 42 + Math.sin((x / (double) w) * 2 * Math.PI) * 14);
        }
        xFront[w] = w;
        yFront[w] = h;
        xFront[w + 1] = 0;
        yFront[w + 1] = h;
        xFront[w + 2] = 0;
        yFront[w + 2] = yFront[0];
        g2.fillPolygon(xFront, yFront, w + 3);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new AboutPage().setVisible(true));
    }
}
