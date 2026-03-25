package org.example;

import java.util.*;
import java.util.stream.Collectors;

public class FPT {
    private Field field;
    private List<Cell> cells;
    private List<Cell> roadCells = new ArrayList<>();
    private List<Zone> draftZoneList;
    private List<Zone> sortedZoneList;
    private List<Zone> cleaneZoneList;
    private Set<Integer> visited = new HashSet<>();

    public FPT(int[] stations) {
        cells = Arrays.stream(stations)
                .mapToObj(Cell::new)
                .collect(Collectors.toList());
        field = new Field();
        draftZoneList = getDraftZonesList();
        sortedZoneList = getSortedZonesList();
        cleaneZoneList = getCleanZone();
    }

    public List<Zone> getCleanZone() {
        List<Zone> result = new ArrayList<>();
        Set<Integer> zoneSet = new HashSet<>();
        for (Zone zone : sortedZoneList) {
            List<Integer> listId = zone.getCellsId().stream()
                    .filter(a -> !zoneSet.contains(a))
                    .toList();
            // System.out.println("Я Клін : "+listId);
            Zone newZone = new Zone(zone.getId(), listId);
            result.add(newZone);
            zoneSet.addAll(listId);
        }
        return result;
    }

    public List<Zone> getSortedZonesList() {  //заповнює чистову мапу
        return draftZoneList.stream()
                .sorted(Comparator.comparingInt((Zone z) -> z.getCellsId().size())
                        .thenComparing(Zone::getId, Comparator.reverseOrder())
                )
                .toList();
    }

    public List<Zone> getDraftZonesList() {  //заповнює чернову мапу
        List<Zone> zoneList = new ArrayList<>();
        for (int i = 0; i < cells.size() - 1; i++) {
            List<Cell> cellsPair = new ArrayList<>(List.of(cells.get(i), cells.get(i + 1)));
            List<Integer> draftCells = calculateDraftZones(cellsPair);
            Zone zone = new Zone(i + 1, draftCells);
            zoneList.add(zone);
        }
        return zoneList;
    }

    public List<Integer> calculateDraftZones(List<Cell> cells) {
        Cell from = cells.get(0);
        Cell to = cells.get(1);
        int x1 = Math.min(from.getX(), to.getX());
        int x2 = Math.max(from.getX(), to.getX());
        int y1 = Math.min(from.getY(), to.getY());
        int y2 = Math.max(from.getY(), to.getY());
        List<Integer> cellsId =
                field.getFieldsCell().stream()
                        .filter(a -> a.getX() >= x1 && a.getX() <= x2)
                        .filter(a -> a.getY() >= y1 && a.getY() <= y2)
                        .map(a -> a.getId())
                        .toList();
        return cellsId;
    }

    public List<Integer> creatingAPath(int start, int finish, List<Integer> future, Zone zoneStart) {
        System.out.println("--------------------------");
        System.out.println(start + "," + finish + "\n" + future);
        System.out.println("---------------------");
        System.out.println("******************************");
        printCleanZoneLog();
        System.out.println("******************************");
        System.out.println("++++++++++++++++++++++++++++++++  " + zoneStart.getId());
        System.out.println(zoneStart.getCellsId());
        System.out.println("++++++++++++++++++++++");

        Set<Integer> fildsStart = new HashSet<>(zoneStart.getCellsId());

        List<Integer> path = getPath(start, finish, fildsStart);  // Перший запуск BFS

        if (path == null) { // fallback — розширення зони
            System.out.println("Fallback → розширюємо зону");
            fildsStart.addAll(
                    field.getFieldsCell().stream()
                            .map(Cell::getId)
                            .filter(id -> !visited.contains(id)) // не додавати тих які раніше відвідані
                            .toList()
            );
            path = getPath(start, finish, fildsStart); // повторний запуск BFS по розширеній зоні
        }

        return path;
    }

    // приватний метод для BFS
    private List<Integer> getPath(int start, int finish, Set<Integer> fildsStart) {
        Deque<List<Integer>> deque = new LinkedList<>();
        Set<Integer> localVisited = new HashSet<>();
        List<Integer> startPath = new ArrayList<>();
        startPath.add(start);
        deque.add(startPath);
        localVisited.add(start);

        while (!deque.isEmpty()) {
            List<Integer> path = deque.poll();
            int current = path.get(path.size() - 1);
            if (current == finish) {
                return path;
            }
            Cell cell = field.getCell(current);
            List<Cell> neighbors = field.getNeighbors(cell);
            for (Cell neighbor : neighbors) {
                int idNeighbor = neighbor.getId();
                if (!fildsStart.contains(idNeighbor) && idNeighbor != finish) {
                    continue;
                }
                if (localVisited.contains(idNeighbor)) {
                    continue;
                }
                localVisited.add(idNeighbor);
                List<Integer> newPath = new ArrayList<>(path);
                newPath.add(idNeighbor);
                deque.add(newPath);
            }
        }
        return null;
    }

    public List<Integer> solve() {
        List<Integer> road = new ArrayList<>();
        printIdLog();              //логування пунктів які требо посітити
//        printIdFilds();           // логування полів ігрового поля
//        printDrafZoneLog();
//        printSortedZoneLog();
        //     printCleanZoneLog();
        List<Zone> sortedCleanList = cleaneZoneList.stream()
                .sorted(Comparator.comparingInt(Zone::getId))
                .toList();
        for (int i = 0; i < cells.size() - 1; i++) {
            List<Integer> pointsOfInterest = cells.stream()
                    .skip(i + 1)
                    .map(Cell::getId)
                    .toList();
            //  System.out.println("Куди не ходимо  - " + pointsOfInterest);
            Zone zoneStart = sortedCleanList.get(i);
            List<Integer> tempRoad = creatingAPath(cells.get(i).getId(), cells.get(i + 1).getId(), pointsOfInterest, zoneStart);
            System.out.println(tempRoad);
            if (tempRoad == null) {
                return null;
            }

            visited.addAll(tempRoad);

            if (!road.isEmpty()) {
                tempRoad.remove(0);
            }
            //  System.out.println(" Solve : " + i + 1 + " прохід  = " + tempRoad);
            road.addAll(tempRoad);
        }
        if (!road.isEmpty()) {
            return road;
        }
        return null;
    }

    public void printIdFilds() {
        List<Integer> integerId = field.getFieldsCell().stream()
                .map(Cell::getId)
                .toList();
        System.out.println(" ПОЛЯ ГРИ : " + integerId);
    }

    public void printDrafZoneLog() {
        for (Zone zone : draftZoneList) {
            System.out.println(" Грязна Зона : " + zone.getId() + zone.getCellsId());
        }

    }

    public void printSortedZoneLog() {
        for (Zone zone : sortedZoneList) {
            System.out.println(" Сортована Зона : " + zone.getId() + zone.getCellsId());
        }
    }

    public void printCleanZoneLog() {
        for (Zone zone : cleaneZoneList) {
            System.out.println(" Чиста Зона : " + zone.getId() + zone.getCellsId());
        }
    }

    public void printIdLog() {
        System.out.println(" Такі поля : " + cells.get(0).getId() + " " + cells.get(1).getId()
                + " " + cells.get(2).getId() + " " + cells.get(3).getId());
    }


    public List<Zone> getSortedZoneList() {
        return sortedZoneList;
    }

    public List<Zone> getCleaneZoneList() {
        return cleaneZoneList;
    }

    public List<Zone> getDraftZoneList() {
        return draftZoneList;
    }

    public Field getField() {
        return field;
    }

    public List<Cell> getCells() {
        return cells;
    }

    public List<Cell> getRoadCells() {
        return roadCells;
    }

}

