package eu.telecomnancy.rpg.patterns.command;

import java.util.HashMap;
import java.util.Map;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.patterns.visitor.HealVisitor;

public class HealTeamCommand implements Command {

    private final Team team;
    private final int amount;

    // snapshot HP pour undo
    private final Map<GameCharacter, Integer> before = new HashMap<>();
    private boolean executed = false;

    public HealTeamCommand(Team team, int amount) {
        if (team == null) {
            throw new IllegalArgumentException("team cannot be null");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
        this.team = team;
        this.amount = amount;
    }

    @Override
    public void execute() {
        before.clear();
        for (GameCharacter c : team.getPlayers()) {
            before.put(c, c.getHealth());
        }

        team.applyVisitor(new HealVisitor(amount));
        executed = true;
    }

    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Cannot undo before execute()");
        }
        for (GameCharacter c : team.getPlayers()) {
            Integer hp = before.get(c);
            if (hp != null) {
                c.setHealth(hp);
            }
        }
    }
}