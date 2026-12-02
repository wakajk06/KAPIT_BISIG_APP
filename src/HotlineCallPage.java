import java.awt.*;
import java.io.File;
import javax.swing.*;

/**
 * Call screen for one emergency hotline.
 * Same layout for each service, with that service's icon and name.
 */
public class HotlineCallPage extends javax.swing.JFrame {

    private static final Color DARK_NAVY = new Color(26, 35, 80);
    private static final Color TILE = new Color(18, 52, 112);
    private static final Color CREAM_BG = new Color(237, 234, 225);
    private static final Color BLUE_BTN = new Color(13, 110, 190);
    private static final Color FIELD_FG = new Color(30, 30, 50);

    private final String iconPath;
    private final String serviceName;

    public HotlineCallPage(String iconPath, String serviceName) {
        this.iconPath = iconPath;
        this.serviceName = serviceName;
        initComponents();
        setTitle("KAPITBISIG - " + serviceName);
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
                EmergencyPage.paintWaves(g2, getWidth(), getHeight());
                g2.dispose();
            }
        };

        String phonePath = new File(new File(iconPath).getParentFile(), "icon_phone.png").getAbsolutePath();
        Image watermark = EmergencyPage.loadWhiteIcon(phonePath, 78);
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

        Image phone = EmergencyPage.loadWhiteIcon(phonePath, 22);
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

        Image serviceIcon = EmergencyPage.loadWhiteIcon(iconPath, 40);
        JPanel iconTile = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TILE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                if (serviceIcon != null) {
                    int iw = serviceIcon.getWidth(null);
                    int ih = serviceIcon.getHeight(null);
                    g2.drawImage(serviceIcon, (getWidth() - iw) / 2, (getHeight() - ih) / 2, null);
                }
                g2.dispose();
            }
        };
        iconTile.setOpaque(false);
        iconTile.setBounds(28, 150, 62, 62);
        root.add(iconTile);

        JLabel name = new JLabel(serviceName);
        name.setForeground(FIELD_FG);
        name.setFont(new Font("Arial", Font.BOLD, 16));
        name.setBounds(104, 150, 270, 62);
        root.add(name);

        JPanel numberBox = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                g2.dispose();
            }
        };
        numberBox.setOpaque(false);
        numberBox.setBounds(48, 300, 304, 78);
        JLabel number = new JLabel("09**********");
        number.setForeground(Color.BLACK);
        number.setFont(new Font("Arial", Font.BOLD, 32));
        numberBox.add(number);
        root.add(numberBox);

        JButton call = new JButton("CLICK TO CALL") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? BLUE_BTN.darker() : BLUE_BTN);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        call.setBounds(110, 410, 180, 42);
        call.setOpaque(false);
        call.setContentAreaFilled(false);
        call.setBorderPainted(false);
        call.setFocusPainted(false);
        call.setForeground(Color.WHITE);
        call.setFont(new Font("Arial", Font.BOLD, 13));
        call.setCursor(new Cursor(Cursor.HAND_CURSOR));
        root.add(call);

        setContentPane(root);
    }
}
