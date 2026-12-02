import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

/**
 * Emergency hotline screen opened from HomePage.
 */
public class EmergencyPage extends javax.swing.JFrame {

    private static final Color DARK_NAVY = new Color(26, 35, 80);
    private static final Color TILE = new Color(18, 52, 112);
    private static final Color CREAM_BG = new Color(237, 234, 225);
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

    public EmergencyPage() {
        initComponents();
        setTitle("KAPITBISIG - Emergency Hotline");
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

        Image watermark = loadWhiteIcon(ICON_DIR + "icon_phone.png", 78);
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

        JLabel back = new JLabel("←");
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

        ImageIcon logo = loadLogo(56);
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

        Image phone = loadWhiteIcon(ICON_DIR + "icon_phone.png", 22);
        if (phone != null) {
            JLabel phoneLabel = new JLabel(new ImageIcon(phone));
            phoneLabel.setBounds(textX, 46, 22, 22);
            header.add(phoneLabel);
        }

        JLabel title = new JLabel("EMERGENCY HOTLINE");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setBounds(textX + 28, 44, 230, 26);
        header.add(title);

        root.add(header);

        int tile = 158;
        int gap = 18;
        int startX = (400 - (tile * 2 + gap)) / 2;
        int startY = 168;

        root.add(tile(ICON_DIR + "icon_police.png", "POLICE<br>ASSISTANCE", "POLICE ASSISTANCE"))
                .setBounds(startX, startY, tile, tile);
        root.add(tile(ICON_DIR + "icon_fire.png", "FIRE EMERGENCY<br>ASSISTANCE", "FIRE EMERGENCY ASSISTANCE"))
                .setBounds(startX + tile + gap, startY, tile, tile);
        root.add(tile(ICON_DIR + "icon_ambulance.png", "AMBULANCE", "AMBULANCE"))
                .setBounds(startX, startY + tile + gap, tile, tile);
        root.add(tile(ICON_DIR + "icon_disaster.png", "DISASTER RESPONSE<br>ASSISTANCE", "DISASTER RESPONSE ASSISTANCE"))
                .setBounds(startX + tile + gap, startY + tile + gap, tile, tile);

        setContentPane(root);
    }

    private JPanel tile(String iconPath, String labelHtml, String pageName) {
        Image icon = loadWhiteIcon(iconPath, 78);
        JPanel panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TILE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                if (icon != null) {
                    int iw = icon.getWidth(null);
                    g2.drawImage(icon, (getWidth() - iw) / 2, 14, null);
                }
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel label = new JLabel("<html><div style='text-align:center'>" + labelHtml + "</div></html>",
                SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 11));
        label.setBounds(8, 96, 142, 52);
        panel.add(label);

        java.awt.event.MouseAdapter open = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new HotlineCallPage(iconPath, pageName).setVisible(true);
            }
        };
        panel.addMouseListener(open);
        label.addMouseListener(open);
        return panel;
    }

    static void paintWaves(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(32, 60, 130));
        int[] xBack = new int[w + 3];
        int[] yBack = new int[w + 3];
        for (int x = 0; x < w; x++) {
            xBack[x] = x;
            yBack[x] = (int) (h - 70 + Math.sin((x / (double) w) * 2 * Math.PI + 0.6) * 16);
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

    /** Turns the black background of the attached icons into transparent. */
    static Image loadWhiteIcon(String path, int size) {
        File file = new File(path);
        if (!file.exists()) {
            return null;
        }
        try {
            BufferedImage src = ImageIO.read(file);
            if (src == null) {
                return null;
            }
            BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = out.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(src, 0, 0, size, size, null);
            g2.dispose();
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    int rgb = out.getRGB(x, y);
                    int r = (rgb >> 16) & 0xff;
                    int gv = (rgb >> 8) & 0xff;
                    int b = rgb & 0xff;
                    if (r < 45 && gv < 45 && b < 45) {
                        out.setRGB(x, y, 0);
                    }
                }
            }
            return out;
        } catch (Exception ex) {
            return null;
        }
    }

    static ImageIcon loadLogo(int size) {
        String[] paths = {
                "C:/Users/kristine cassandra/Downloads/logo.png",
                "C:/Users/kristine cassandra/Downloads/Logo.png",
                "C:/Users/kristine cassandra/Downloads/KAPITBISIG_logo.png"
        };
        for (String path : paths) {
            File file = new File(path);
            if (file.exists()) {
                return new ImageIcon(new ImageIcon(path).getImage()
                        .getScaledInstance(size, size, Image.SCALE_SMOOTH));
            }
        }
        return null;
    }
}
