package eu.telecomnancy.rpg.patterns.command;

import java.util.HashMap;
import java.util.Map;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.patterns.visitor.BuffVisitor;

public class BuffTeamCommand implements Command {

    private final Team team;

    // Snapshot pour undo : (character -> statAvant)
    private final Map<GameCharacter, Integer> before = new HashMap<>();
    private boolean executed = false;

    public BuffTeamCommand(Team team) {
        if (team == null) {
            throw new IllegalArgumentException("team cannot be null");
        }
        this.team = team;
    }

    @Override
    public void execute() {
        // snapshot
        before.clear();
        for (GameCharacter c : team.getPlayers()) {
            if (c instanceof Warrior w) before.put(c, w.getStrength());
            else if (c instanceof Wizard z) before.put(c, z.getIntelligence());
            else if (c instanceof Priest p) before.put(c, p.getWisdom());
        }

        team.applyVisitor(new BuffVisitor());
        executed = true;
    }

    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Cannot undo before execute()");
        }

        for (GameCharacter c : team.getPlayers()) {
            Integer statBefore = before.get(c);
            if (statBefore == null) continue;

            if (c instanceof Warrior w) w.setStrength(statBefore);
            else if (c instanceof Wizard z) z.setIntelligence(statBefore);
            else if (c instanceof Priest p) p.setWisdom(statBefore);
        }
    }
}