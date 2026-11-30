package ru.merzko63.life;

import ru.merzko63.life.gui.WindowGui;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WindowGui().setVisible(true));
    }
}