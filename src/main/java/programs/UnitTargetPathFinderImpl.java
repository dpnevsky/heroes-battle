package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int endX = targetUnit.getxCoordinate();
        int endY = targetUnit.getyCoordinate();
        if (!inside(startX, startY) || !inside(endX, endY)) {
            return List.of();
        }

        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            if (unit.isAlive() && unit != targetUnit) {
                visited[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }

        Edge[][] previous = new Edge[WIDTH][HEIGHT];
        Queue<Edge> queue = new ArrayDeque<>();
        queue.add(new Edge(startX, startY));
        visited[startX][startY] = true;

        while (!queue.isEmpty()) {
            Edge current = queue.remove();
            if (current.getX() == endX && current.getY() == endY) {
                return buildPath(current, previous);
            }

            // Горизонтальный, вертикальный и диагональный ходы стоят один шаг.
            for (int x = current.getX() - 1; x <= current.getX() + 1; x++) {
                for (int y = current.getY() - 1; y <= current.getY() + 1; y++) {
                    if (inside(x, y) && !visited[x][y]) {
                        visited[x][y] = true;
                        previous[x][y] = current;
                        queue.add(new Edge(x, y));
                    }
                }
            }
        }
        return List.of();
    }

    private boolean inside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private List<Edge> buildPath(Edge cell, Edge[][] previous) {
        List<Edge> path = new ArrayList<>();
        while (cell != null) {
            path.add(cell);
            cell = previous[cell.getX()][cell.getY()];
        }
        Collections.reverse(path);
        return path;
    }
}
