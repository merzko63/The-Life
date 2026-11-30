package ru.merzko63.life.gui;

import ru.merzko63.life.utils.ConfigUtil;
import ru.merzko63.life.utils.NewWorldDialogUtil;
import ru.merzko63.life.world.World;
import ru.merzko63.life.world.FrameWorld;

import javax.swing.*;
import java.awt.*;

public class WindowGui extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final MenuPanelGui menu;

    public WindowGui() {
        super("The Life");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        menu = new MenuPanelGui(this);
        root.add(menu, "menu");
        setContentPane(root);
        setSize(900, 650);
        setLocationRelativeTo(null);
        cards.show(root, "menu");
    }

    public void showNewWorldDialog() {
        World w = new NewWorldDialogUtil(this).showAndGet();
        if (w != null) startGame(w);
    }

    public void startGame(World world) {
        for (Component c : root.getComponents())
            if (c != menu) root.remove(c);

        FrameWorld game = new FrameWorld(world, () -> cards.show(root, "menu"));
        root.add(game, "game");
        cards.show(root, "game");
        game.getWorldPanel().requestFocusInWindow();

        int w = Math.min(1600, world.getWidth()  * ConfigUtil.CELL_SIZE + 40);
        int h = Math.min(1000, world.getHeight() * ConfigUtil.CELL_SIZE + 140);
        setSize(w, h);
        setLocationRelativeTo(null);
    }
}