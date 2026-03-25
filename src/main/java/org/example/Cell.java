package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Cell {
    private int id;
    private int x;
    private int y;

    public Cell(int id) {
        this.id = id;
        assignCoordinates();
    }

    public int getId() {
        return id;
    }


    public int getX() {
        return x;
    }


    public int getY() {
        return y;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        Cell cell = (Cell) object;
        return id == cell.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    private void assignCoordinates() {
        x = id % 10;
        y = id / 10;
    }

    @Override
    public String toString() {
        return "Cell{id=" + id + ", х =" + x + ", у =" + y + "}";
    }

}
