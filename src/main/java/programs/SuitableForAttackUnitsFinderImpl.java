package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        boolean[][] occupied = new boolean[27][21];
        List<Unit> targets = new ArrayList<>();

        for (List<Unit> column : unitsByRow) {
            for (Unit unit : column) {
                if (unit.isAlive()) {
                    occupied[unit.getxCoordinate()][unit.getyCoordinate()] = true;
                    targets.add(unit);
                }
            }
        }

        // Левую армию атакуют справа, правую — слева.
        int dx = isLeftArmyTarget ? 1 : -1;
        targets.removeIf(unit -> occupied[unit.getxCoordinate() + dx][unit.getyCoordinate()]);
        return targets;
    }
}
