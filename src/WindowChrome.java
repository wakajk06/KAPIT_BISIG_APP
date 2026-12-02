import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.WindowConstants;

/** Removes the default OS title bar and adds drag + close controls to a frame. */
public final class WindowChrome {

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

        JButton close = new JButton("\u00D7");
        close.setBounds(366, 8, 26, 26);
        close.setFont(new Font("Arial", Font.BOLD, 18));
        close.setForeground(whiteClose ? Color.WHITE : new Color(26, 35, 80));
        close.setContentAreaFilled(false);
        close.setBorderPainted(false);
        close.setFocusPainted(false);
        close.setOpaque(false);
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
