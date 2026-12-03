import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.WindowConstants;

/** Removes the default OS title bar and adds rounded corners, drag, and close controls. */
public final class WindowChrome {

    public static final String FONT_FAMILY = "Segoe UI";

    static {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
    }

    private WindowChrome() {
    }

    public static void makeBorderless(JFrame frame) {
        makeBorderless(frame, true);
    }

    public static void makeBorderless(JFrame frame, boolean whiteClose) {
        if (!frame.isDisplayable()) {
            frame.setUndecorated(true);
        }
        attachDragAndClose(frame, whiteClose);
    }

    public static void attachDragAndClose(JFrame frame, boolean whiteClose) {
        applyRoundedShape(frame);
        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                applyRoundedShape(frame);
            }
        });

        Point[] dragStart = { null };
        MouseAdapter drag = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragStart[0] = e.getLocationOnScreen();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragStart[0] == null) {
                    return;
                }
                Point now = e.getLocationOnScreen();
                Point loc = frame.getLocation();
                frame.setLocation(loc.x + now.x - dragStart[0].x, loc.y + now.y - dragStart[0].y);
                dragStart[0] = now;
            }
        };
        frame.getLayeredPane().addMouseListener(drag);
        frame.getLayeredPane().addMouseMotionListener(drag);

        JButton close = new JButton("\u00D7") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(whiteClose ? new Color(255, 255, 255, 70) : new Color(0, 0, 0, 45));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                } else if (getModel().isRollover()) {
                    g2.setColor(whiteClose ? new Color(255, 255, 255, 40) : new Color(0, 0, 0, 22));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        close.setBounds(362, 12, 26, 26);
        close.setFont(new Font(FONT_FAMILY, Font.PLAIN, 18));
        close.setForeground(whiteClose ? new Color(255, 255, 255, 220) : new Color(26, 35, 80));
        close.setContentAreaFilled(false);
        close.setBorderPainted(false);
        close.setFocusPainted(false);
        close.setOpaque(false);
        close.setRolloverEnabled(true);
        close.setCursor(new Cursor(Cursor.HAND_CURSOR));
        close.setToolTipText("Close");
        close.addActionListener(e -> {
            if (frame.getDefaultCloseOperation() == WindowConstants.EXIT_ON_CLOSE) {
                System.exit(0);
            } else {
                frame.dispose();
            }
        });
        frame.getLayeredPane().add(close, JLayeredPane.PALETTE_LAYER);
    }

    private static void applyRoundedShape(JFrame frame) {
        if (frame.isUndecorated() && frame.getWidth() > 0 && frame.getHeight() > 0) {
            frame.setShape(new RoundRectangle2D.Double(0, 0, frame.getWidth(), frame.getHeight(), 28, 28));
        }
    }

    /** Hides the visible scrollbar while keeping mouse-wheel and trackpad scrolling active. */
    public static void hideScrollbar(JScrollPane scroll) {
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setWheelScrollingEnabled(true);
        Component view = scroll.getViewport().getView();
        if (view != null) {
            forwardWheel(scroll, view);
        }
    }

    private static void forwardWheel(JScrollPane scroll, Component component) {
        component.addMouseWheelListener(e -> {
            JScrollBar bar = scroll.getVerticalScrollBar();
            bar.setValue(bar.getValue() + e.getUnitsToScroll() * 16);
            e.consume();
        });
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                forwardWheel(scroll, child);
            }
        }
    }
}
