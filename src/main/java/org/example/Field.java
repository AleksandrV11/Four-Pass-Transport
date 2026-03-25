package org.example;

import java.util.ArrayList;
import java.util.List;

public class Field {
    private List<Cell> fieldsCell;

    public Field() {
        fieldsCell = new ArrayList<>();
        assignFields();
    }

    private void assignFields() {
        for (int i = 0; i < 100; i++) {
            fieldsCell.add(new Cell(i));
        }
    }

    public List<Cell> getFieldsCell() {
        return fieldsCell;
    }

    public Cell getCell(int id) {
        return fieldsCell.get(id);
    }

    public List<Cell> getNeighbors(Cell cell) {
        List<Cell> neighbors = new ArrayList<>();

        int x = cell.getX();
        int y = cell.getY();

        if (y > 0) neighbors.add(getCell((y - 1) * 10 + x));
        if (y < 9) neighbors.add(getCell((y + 1) * 10 + x));
        if (x > 0) neighbors.add(getCell(y * 10 + (x - 1)));
        if (x < 9) neighbors.add(getCell(y * 10 + (x + 1)));

        return neighbors;
    }
}
