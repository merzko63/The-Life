package ru.merzko63.life.world;

import ru.merzko63.life.utils.ConfigUtil;
import ru.merzko63.life.utils.HsvPickerUtil;

import javax.swing.*;
import java.awt.*;

public class FrameWorld extends JPanel {
    private final JScrollPane scroll;
    private final PanelWorld worldPanel;

    public FrameWorld(World world, Runnable onBack) {
        setLayout(new BorderLayout());
        setBackground(ConfigUtil.BACKGROUND);

        scroll = new JScrollPane();
        scroll.setBorder(null);
        scroll.getViewport().setBackground(ConfigUtil.BOARD);
        add(scroll, BorderLayout.CENTER);

        worldPanel = new PanelWorld(this, world);
        scroll.setViewportView(worldPanel);
        worldPanel.setWorld(world);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        tools.setBackground(ConfigUtil.BACKGROUND);

        JButton pick = new JButton("Color...");
        pick.setFocusable(false);
        pick.addActionListener(e -> {
            HsvPickerUtil.showPopup(pick, worldPanel.getBrushColor(),
                    c -> worldPanel.setBrushColor(c));
        });
        tools.add(pick);

        JButton eraserBtn = new JButton("Eraser (E)");
        eraserBtn.setFocusable(false);
        eraserBtn.addActionListener(e -> worldPanel.setEraser(true));
        tools.add(eraserBtn);

        add(tools, BorderLayout.NORTH);

        JButton back = new JButton("Menu");
        back.setFocusable(false);
        back.addActionListener(e -> onBack.run());
        tools.add(back);

    }

    public PanelWorld getWorldPanel() { return worldPanel; }

    public void onWorldResized() {
        if (scroll != null) scroll.revalidate();
    }

}