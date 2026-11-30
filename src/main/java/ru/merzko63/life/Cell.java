package ru.merzko63.life;

import ru.merzko63.life.utils.StatusUtil;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class Cell {
    final Box box;
    public final List<Cell> near = new ArrayList<>();
    public StatusUtil status = StatusUtil.NONE;
    public Color owner = null;

    public Cell(Box box) { this.box = box; }

    public void addNear(Cell c) { near.add(c); }

    int countNearLive() {
        int n = 0;
        for (Cell c : near) if (c.status.isLive()) n++;
        return n;
    }

    Cell firstLiveNeighbour() {
        for (Cell c : near) if (c.status == StatusUtil.LIVE) return c;
        return null;
    }

    public void step1() {
        StatusUtil before = status;
        status = status.step1(countNearLive());
        if (before == StatusUtil.NONE && status == StatusUtil.BORN) {
            Cell parent = firstLiveNeighbour();
            owner = (parent != null) ? parent.owner : null;
        }
    }

    public void step2() {
        status = status.step2();
        if (status == StatusUtil.NONE) owner = null;
        box.setColor();
    }

    public void setManual(StatusUtil s, Color newOwner) {
        status = s;
        owner = (s == StatusUtil.NONE) ? null : newOwner;
        box.setColor();
    }
}