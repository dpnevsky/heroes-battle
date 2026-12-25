package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Queue;
import java.util.stream.Collectors;

public class SimulateBattleImpl implements SimulateBattle {
    // Игра устанавливает журнал перед началом боя.
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        Queue<Unit> player = new ArrayDeque<>(playerArmy.getUnits());
        Queue<Unit> computer = new ArrayDeque<>(computerArmy.getUnits());

        while (hasFighters(player) && hasFighters(computer)) {
            Queue<Unit> playerMoves = orderByAttack(player);
            Queue<Unit> computerMoves = orderByAttack(computer);
            boolean playerTurn = true;
            boolean hadAttack = false;

            while (!playerMoves.isEmpty() || !computerMoves.isEmpty()) {
                Queue<Unit> moves = playerTurn ? playerMoves : computerMoves;
                playerTurn = !playerTurn;
                if (!hasFighters(moves)) {
                    continue;
                }

                Unit attacker = moves.remove();
                Unit target = attacker.getProgram().attack();
                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(attacker, target);
                }
                // Если путь закрыт, некоторые программы возвращают самого бойца.
                if (target != null && target != attacker && attacker.getBaseAttack() > 0) {
                    hadAttack = true;
                }
                if (!hasFighters(player) || !hasFighters(computer)) {
                    return;
                }
            }
            if (!hadAttack) {
                return;
            }
        }
    }

    private Queue<Unit> orderByAttack(Queue<Unit> army) {
        return army.stream()
                .filter(Unit::isAlive)
                .sorted(Comparator.comparingInt(Unit::getBaseAttack).reversed())
                .collect(Collectors.toCollection(ArrayDeque::new));
    }

    private boolean hasFighters(Queue<Unit> units) {
        while (!units.isEmpty() && (!units.peek().isAlive() || units.peek().getProgram() == null)) {
            units.remove();
        }
        return !units.isEmpty();
    }
}
