package ru.merzko63.life.world;

import ru.merzko63.life.Box;
import ru.merzko63.life.utils.ConfigUtil;
import ru.merzko63.life.utils.StatusUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class PanelWorld extends JPanel {
    private World world;
    private boolean paused = true;
    private final Timer timer;
    private final FrameWorld owner;

    private double zoom = 1.0;
    private static final double MIN_ZOOM = 0.3;
    private static final double MAX_ZOOM = 4.0;
    private int offsetX = 0, offsetY = 0;

    private int hoverCol = -1, hoverRow = -1;

    private Color brushColor = ConfigUtil.DEFAULT_OWNER;
    private boolean eraser = false;

    private boolean panning = false;
    private int panStartX, panStartY, panStartOffX, panStartOffY;
    private boolean drawing = false;

    public PanelWorld(FrameWorld owner, World world) {
        this.owner = owner;
        setLayout(null);
        setOpaque(true);
        setBackground(ConfigUtil.BOARD);
        setFocusable(true);
        this.world = world;

        timer = new Timer(ConfigUtil.STEP_DELAY_MS, e -> {
            if (!paused) {
                world.step();
                relayoutBoxes();
                repaint();
            }
        });

        addMouseWheelListener(e -> zoomAt(e.getX(), e.getY(), e.getWheelRotation()));

        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (SwingUtilities.isMiddleMouseButton(e) || SwingUtilities.isRightMouseButton(e)) {
                    panning = true;
                    panStartX = e.getX(); panStartY = e.getY();
                    panStartOffX = offsetX; panStartOffY = offsetY;
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    drawing = true;
                    paintAt(e.getX(), e.getY());
                }
            }
            @Override public void mouseReleased(MouseEvent e) { panning = false; drawing = false; }
            @Override public void mouseExited(MouseEvent e) { hoverCol = hoverRow = -1; repaint(); }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) { updateHover(e.getX(), e.getY()); }
            @Override public void mouseDragged(MouseEvent e) {
                if (panning) {
                    offsetX = panStartOffX + (e.getX() - panStartX);
                    offsetY = panStartOffY + (e.getY() - panStartY);
                    relayoutBoxes(); repaint();
                } else if (drawing) {
                    paintAt(e.getX(), e.getY());
                }
                updateHover(e.getX(), e.getY());
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) { paused = !paused; repaint(); }
                else if (e.getKeyCode() == KeyEvent.VK_E) { eraser = !eraser; repaint(); }
                else if (e.getKeyCode() == KeyEvent.VK_S && e.isControlDown()) { saveDialog(); }
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                relayoutBoxes();
                repaint();
            }
        });

        timer.start();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        SwingUtilities.invokeLater(this::centerView);
    }

    public World getWorld() { return world; }
    public Color getBrushColor() { return brushColor; }
    public void setBrushColor(Color c) { this.brushColor = c; this.eraser = false; repaint(); }
    public boolean isEraser() { return eraser; }
    public void setEraser(boolean e) { this.eraser = e; repaint(); }
    public boolean isPaused() { return paused; }
    public void setPaused(boolean p) { this.paused = p; repaint(); }

    public void centerView() {
        if (world == null) return;
        int vw = getWidth(), vh = getHeight();
        if (vw <= 0 || vh <= 0) { relayoutBoxes(); return; }
        double cell = ConfigUtil.CELL_SIZE * zoom;
        int worldW = (int) Math.round(world.getWidth()  * cell);
        int worldH = (int) Math.round(world.getHeight() * cell);
        offsetX = (vw - worldW) / 2;
        offsetY = (vh - worldH) / 2;
        relayoutBoxes();
        repaint();
    }

    private void zoomAt(int sx, int sy, int rot) {
        double old = zoom;
        double factor = (rot < 0) ? 1.1 : 1.0 / 1.1;
        double nz = clamp(old * factor, MIN_ZOOM, MAX_ZOOM);
        if (Math.abs(nz - old) < 1e-9) return;
        double wx = (sx - offsetX) / (ConfigUtil.CELL_SIZE * old);
        double wy = (sy - offsetY) / (ConfigUtil.CELL_SIZE * old);
        zoom = nz;
        offsetX = (int) Math.round(sx - wx * ConfigUtil.CELL_SIZE * zoom);
        offsetY = (int) Math.round(sy - wy * ConfigUtil.CELL_SIZE * zoom);
        relayoutBoxes(); repaint();
    }

    private static double clamp(double v, double a, double b) { return Math.max(a, Math.min(b, v)); }

    private int screenToCol(int sx) { return (int) Math.floor((sx - offsetX) / (ConfigUtil.CELL_SIZE * zoom)); }
    private int screenToRow(int sy) { return (int) Math.floor((sy - offsetY) / (ConfigUtil.CELL_SIZE * zoom)); }

    private void updateHover(int sx, int sy) {
        int c = screenToCol(sx), r = screenToRow(sy);
        if (c != hoverCol || r != hoverRow) { hoverCol = c; hoverRow = r; repaint(); }
    }

    private void paintAt(int sx, int sy) {
        if (world == null) return;
        ru.merzko63.life.Box b = world.getBox(screenToCol(sx), screenToRow(sy));
        if (b == null) return;
        if (eraser) b.cell.setManual(StatusUtil.NONE, null);
        else b.cell.setManual(StatusUtil.LIVE, brushColor);
        repaint();
    }

    public void setWorld(World world) {
        this.world = world;
        removeAll();
        if (world != null)
            for (ru.merzko63.life.Box[] col : world.getBoxes())
                for (Box b : col) add(b);
        relayoutBoxes();
        revalidate(); repaint();
        SwingUtilities.invokeLater(this::centerView);
        requestFocusInWindow();
    }

    public void relayoutBoxes() {
        if (world == null) return;
        double cell = ConfigUtil.CELL_SIZE * zoom;
        int size = Math.max(1, (int) Math.ceil(cell));
        for (int x = 0; x < world.getWidth(); x++) {
            for (int y = 0; y < world.getHeight(); y++) {
                int sx = offsetX + (int) Math.round(x * cell);
                int sy = offsetY + (int) Math.round(y * cell);
                world.getBoxes()[x][y].setBounds(sx, sy, size, size);
            }
        }
        if (owner != null) owner.onWorldResized();
        revalidate();
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (world == null) return;
        Graphics2D g2 = (Graphics2D) g.create();

        if (hoverCol >= 0 && hoverRow >= 0
                && hoverCol < world.getWidth() && hoverRow < world.getHeight()) {
            double cell = ConfigUtil.CELL_SIZE * zoom;
            int sx = offsetX + (int) Math.round(hoverCol * cell);
            int sy = offsetY + (int) Math.round(hoverRow * cell);
            int size = Math.max(1, (int) Math.round(cell));
            g2.setColor(eraser ? Color.RED : Color.ORANGE);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRect(sx, sy, size - 1, size - 1);
        }

        if (paused) {
            String s = "PAUSED (space)";
            g2.setFont(getFont().deriveFont(Font.BOLD, 16f));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(s);
            int px = (getWidth() - tw) / 2 - 10;
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRoundRect(px, 10, tw + 20, 28, 10, 10);
            g2.setColor(Color.WHITE);
            g2.drawString(s, px + 10, 30);
        }

        g2.setColor(eraser ? Color.RED : brushColor);
        g2.fillRect(10, 10, 20, 20);
        g2.setColor(Color.WHITE);
        g2.drawRect(10, 10, 20, 20);
        g2.drawString(eraser ? "eraser (E)" : "brush", 36, 25);

        g2.dispose();
    }

    private void saveDialog() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("world.save"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                world.save(chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Saved");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
}