import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import programs.GeneratePresetImpl;
import programs.SimulateBattleImpl;
import programs.SuitableForAttackUnitsFinderImpl;
import programs.UnitTargetPathFinderImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class BattleChecks {
    public static void main(String[] args) throws InterruptedException {
        if (!BattleChecks.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Для проверки добавьте ключ -ea");
        }
        checkArmy();
        checkTargets();
        checkPath();
        checkBattle();
        System.out.println("Все проверки пройдены");
    }

    private static Unit knight(int x, int y) {
        return new Unit("Knight", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), x, y);
    }

    private static void checkArmy() {
        var generator = new GeneratePresetImpl();
        var types = List.of(knight(0, 0));
        Army army = generator.generate(types, 1500);
        assert army.getUnits().size() == 11;
        assert army.getPoints() == 550;
        assert generator.generate(types, 99).getPoints() == 50;
    }

    private static void checkTargets() {
        var finder = new SuitableForAttackUnitsFinderImpl();
        Unit back = knight(0, 4);
        Unit front = knight(1, 4);
        var columns = List.of(List.of(back), List.of(front));
        assert finder.getSuitableUnits(columns, true).equals(List.of(front));
        front.setAlive(false);
        assert finder.getSuitableUnits(columns, true).equals(List.of(back));
        Unit right = knight(24, 4);
        var enemies = List.of(List.of(right), List.of(knight(25, 4)));
        assert finder.getSuitableUnits(enemies, false).equals(List.of(right));
    }

    private static void checkPath() {
        var finder = new UnitTargetPathFinderImpl();
        Unit start = knight(0, 0);
        Unit end = knight(2, 0);
        var path = finder.getTargetPath(start, end, List.of(start, knight(1, 0), end));
        assert path.size() == 3;
        assert path.get(1).getX() == 1 && path.get(1).getY() == 1;
        var wall = List.of(knight(1, 0), knight(0, 1), knight(1, 1));
        assert finder.getTargetPath(start, end, wall).isEmpty();
    }

    private static void checkBattle() throws InterruptedException {
        Unit player = knight(24, 0);
        Unit first = knight(2, 0);
        Unit second = knight(2, 1);
        List<String> moves = new ArrayList<>();

        attack(first, () -> { throw new AssertionError("Погибший боец получил ход"); });
        attack(second, () -> {
            moves.add("компьютер");
            return null;
        });
        attack(player, () -> {
            moves.add("игрок");
            Unit target = first.isAlive() ? first : second;
            target.setAlive(false);
            if (target == second) {
                player.setAlive(false);
            }
            return target;
        });

        var battle = new SimulateBattleImpl();
        battle.simulate(new Army(List.of(player)), new Army(List.of(first, second)));
        assert moves.equals(List.of("игрок", "компьютер", "игрок"));
        assert !player.isAlive() && !second.isAlive();
    }

    private static void attack(Unit fighter, Supplier<Unit> action) {
        fighter.setProgram(new Program(fighter, null, null, null) {
            @Override
            public Unit attack() {
                return action.get();
            }
        });
    }
}
