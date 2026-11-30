package ru.merzko63.life;

import ru.merzko63.life.utils.ConfigUtil;

import javax.swing.*;

public class Box extends JPanel {
    public final Cell cell = new Cell(this);

    public Box() {
        setOpaque(true);
        setBackground(ConfigUtil.BOARD);
    }

    public void setColor() {
        setBackground(ConfigUtil.getColor(cell.status, cell.owner));
    }
}