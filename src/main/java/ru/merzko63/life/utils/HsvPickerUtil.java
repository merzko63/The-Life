package ru.merzko63.life.utils;

import ru.merzko63.life.gui.WindowGui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

public class HsvPickerUtil extends JPanel {
    private static final int SQUARE_SIZE = 160;
    private static final int SLIDER_HEIGHT = 20;
    private static final int GAP = 8;

    private float hue = 0f;
    private float sat = 0f;
    private float val = 1f;

    private final JComponent square;
    private final JComponent slider;
    private BufferedImage squareCache;
    private float squareCacheHue = -1f;

    private ColorListener listener;

    public interface ColorListener {
        void onColorChanged(Color c);
    }

    public HsvPickerUtil(Color initial) {
        if (initial != null) {
            float[] hsv = Color.RGBtoHSB(initial.getRed(), initial.getGreen(), initial.getBlue(), null);
            hue = hsv[0]; sat = hsv[1]; val = hsv[2];
        }
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(ConfigUtil.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));

        square = new JComponent() {
            @Override protected void paintComponent(Graphics g) { paintSquare(g); }
        };
        square.setPreferredSize(new Dimension(SQUARE_SIZE, SQUARE_SIZE));
        square.setMinimumSize(new Dimension(SQUARE_SIZE, SQUARE_SIZE));
        square.setMaximumSize(new Dimension(SQUARE_SIZE, SQUARE_SIZE));
        square.setAlignmentX(Component.LEFT_ALIGNMENT);

        slider = new JComponent() {
            @Override protected void paintComponent(Graphics g) { paintSlider(g); }
        };
        slider.setPreferredSize(new Dimension(SQUARE_SIZE, SLIDER_HEIGHT));
        slider.setMinimumSize(new Dimension(SQUARE_SIZE, SLIDER_HEIGHT));
        slider.setMaximumSize(new Dimension(SQUARE_SIZE, SLIDER_HEIGHT));
        slider.setAlignmentX(Component.LEFT_ALIGNMENT);

        MouseAdapter squareMouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { updateSquare(e); }
            @Override public void mouseDragged(MouseEvent e) { updateSquare(e); }
        };
        square.addMouseListener(squareMouse);
        square.addMouseMotionListener(squareMouse);

        MouseAdapter sliderMouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { updateSlider(e); }
            @Override public void mouseDragged(MouseEvent e) { updateSlider(e); }
        };
        slider.addMouseListener(sliderMouse);
        slider.addMouseMotionListener(sliderMouse);

        add(square);
        add(javax.swing.Box.createVerticalStrut(GAP));
        add(slider);
    }

    public void setColorListener(ColorListener l) { this.listener = l; }

    public Color getColor() { return Color.getHSBColor(hue, sat, val); }

    private void fireChanged() {
        if (listener != null) listener.onColorChanged(getColor());
    }

    private void updateSquare(MouseEvent e) {
        sat = clamp01((float) e.getX() / (square.getWidth() - 1));
        val = 1f - clamp01((float) e.getY() / (square.getHeight() - 1));
        square.repaint(); slider.repaint();
        fireChanged();
    }

    private void updateSlider(MouseEvent e) {
        hue = clamp01((float) e.getX() / (slider.getWidth() - 1));
        square.repaint(); slider.repaint();
        fireChanged();
    }

    private static float clamp01(float v) { return Math.max(0f, Math.min(1f, v)); }

    private void paintSquare(Graphics g) {
        int w = square.getWidth(), h = square.getHeight();
        if (w <= 0 || h <= 0) return;
        if (squareCache == null || squareCache.getWidth() != w || squareCache.getHeight() != h
                || Math.abs(squareCacheHue - hue) > 1e-4f) {
            squareCache = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            int hueRgb = Color.HSBtoRGB(hue, 1f, 1f);
            int r = (hueRgb >> 16) & 0xFF;
            int gg = (hueRgb >> 8) & 0xFF;
            int b = hueRgb & 0xFF;
            for (int y = 0; y < h; y++) {
                float v = 1f - (float) y / (h - 1);
                for (int x = 0; x < w; x++) {
                    float s = (float) x / (w - 1);
                    int rr = (int) (r * s * v + 255 * (1 - s) * v);
                    int g2 = (int) (gg * s * v + 255 * (1 - s) * v);
                    int bb = (int) (b * s * v + 255 * (1 - s) * v);
                    squareCache.setRGB(x, y, (rr << 16) | (g2 << 8) | bb);
                }
            }
            squareCacheHue = hue;
        }
        g.drawImage(squareCache, 0, 0, null);
        int cx = Math.round(sat * (w - 1));
        int cy = Math.round((1f - val) * (h - 1));
        g.setColor(Color.WHITE);
        g.drawOval(cx - 5, cy - 5, 10, 10);
        g.setColor(Color.BLACK);
        g.drawOval(cx - 6, cy - 6, 12, 12);
    }

    private void paintSlider(Graphics g) {
        int w = slider.getWidth(), h = slider.getHeight();
        if (w <= 0 || h <= 0) return;
        for (int x = 0; x < w; x++) {
            float hh = (float) x / (w - 1);
            g.setColor(Color.getHSBColor(hh, 1f, 1f));
            g.drawLine(x, 0, x, h - 1);
        }
        int cx = Math.round(hue * (w - 1));
        g.setColor(Color.WHITE);
        g.drawRect(cx - 3, 0, 6, h - 1);
        g.setColor(Color.BLACK);
        g.drawRect(cx - 4, 0, 8, h - 1);
    }

    public static void showPopup(Component anchor, Color initial, ColorListener onColor) {
        WindowGui owner = (WindowGui) SwingUtilities.getWindowAncestor(anchor);
        JWindow popup = new JWindow(owner);
        popup.setAlwaysOnTop(true);

        HsvPickerUtil picker = new HsvPickerUtil(initial);
        picker.setColorListener(onColor);
        popup.setContentPane(picker);
        popup.pack();

        Point p = anchor.getLocationOnScreen();
        popup.setLocation(p.x, p.y + anchor.getHeight());

        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            @Override public void eventDispatched(AWTEvent event) {
                if (!(event instanceof MouseEvent)) return;
                MouseEvent me = (MouseEvent) event;
                if (me.getID() != MouseEvent.MOUSE_PRESSED) return;

                Component c = me.getComponent();
                if (c != null && SwingUtilities.isDescendingFrom(c, popup)) return;

                closePopup(popup);
            }
        }, AWTEvent.MOUSE_EVENT_MASK);

        popup.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) closePopup(popup);
            }
        });
        picker.setFocusable(true);
        SwingUtilities.invokeLater(picker::requestFocusInWindow);

        popup.addWindowFocusListener(new WindowAdapter() {
            @Override public void windowLostFocus(WindowEvent e) {
                closePopup(popup);
            }
        });

        popup.setVisible(true);
        popup.requestFocus();
    }

    private static void closePopup(JWindow popup) {
        popup.setVisible(false);
        popup.dispose();
    }
}