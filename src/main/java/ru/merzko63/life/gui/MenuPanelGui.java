package ru.merzko63.life.gui;

import ru.merzko63.life.utils.ConfigUtil;
import ru.merzko63.life.world.World;

import javax.swing.*;
import java.awt.*;

public class MenuPanelGui extends JPanel {
    public MenuPanelGui(WindowGui window) {
        setLayout(new GridBagLayout());
        setBackground(ConfigUtil.BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("THE LIFE", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        gbc.gridy = 0; add(title, gbc);

        JButton newBtn = new JButton("Create world");
        newBtn.addActionListener(e -> window.showNewWorldDialog());
        gbc.gridy = 1; add(newBtn, gbc);

        JButton loadBtn = new JButton("Load save");
        loadBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try { window.startGame(World.load(chooser.getSelectedFile())); }
                catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Load error: " + ex.getMessage());
                }
            }
        });
        gbc.gridy = 2; add(loadBtn, gbc);
    }
}