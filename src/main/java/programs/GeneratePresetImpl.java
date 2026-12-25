package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int MAX_PER_TYPE = 11;
    private static final int HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = new ArrayList<>(unitList);
        types.removeIf(unit -> unit.getCost() <= 0);
        types.sort((a, b) -> {
            // Сравниваем атаку за одно очко без округления дробей.
            int result = Long.compare((long) b.getBaseAttack() * a.getCost(),
                                      (long) a.getBaseAttack() * b.getCost());
            if (result != 0) {
                return result;
            }
            return Long.compare((long) b.getHealth() * a.getCost(), (long) a.getHealth() * b.getCost());
        });

        Army army = new Army();
        Map<String, Integer> counts = new HashMap<>();
        int remaining = maxPoints;
        for (Unit type : types) {
            int count = counts.getOrDefault(type.getUnitType(), 0);
            while (count < MAX_PER_TYPE && type.getCost() <= remaining && army.getUnits().size() < 3 * HEIGHT) {
                count++;
                army.getUnits().add(createUnit(type, count, army.getUnits().size()));
                remaining -= type.getCost();
            }
            counts.put(type.getUnitType(), count);
        }
        army.setPoints(maxPoints - remaining);
        return army;
    }

    private Unit createUnit(Unit type, int number, int position) {
        // Начинаем с середины поля. В передней линии оставляем проходы по диагонали.
        int y = (position + HEIGHT / 2) % HEIGHT;
        int front = y % 3 == 1 ? 1 : 2;
        int x = switch (position / HEIGHT) {
            case 0 -> front;
            case 1 -> 0;
            default -> 3 - front;
        };

        return new Unit(type.getUnitType() + " " + number, type.getUnitType(),
                type.getHealth(), type.getBaseAttack(), type.getCost(), type.getAttackType(),
                new HashMap<>(type.getAttackBonuses()), new HashMap<>(type.getDefenceBonuses()), x, y);
    }
}
