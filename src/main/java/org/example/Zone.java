package org.example;

import java.util.List;

public class Zone {
    private int id;
    private List<Integer> cellsId;

    public Zone(int id, List<Integer> cellsId) {
        this.id = id;
        this.cellsId = cellsId;
    }

    public int getId() {
        return id;
    }

    public List<Integer> getCellsId() {
        return cellsId;
    }

}
