package eu.telecomnancy.rpg.patterns.command;

import eu.telecomnancy.rpg.domain.GameCharacter;

public class AttackCommand implements Command {

    private final GameCharacter attacker;
    private final GameCharacter target;

    // Si non null => dégâts imposés (tests déterministes)
    private final Integer forcedDamage;

    // Pour undo
    private Integer targetHealthBefore = null;

    public AttackCommand(GameCharacter attacker, GameCharacter target) {
        this(attacker, target, null);
    }

    public AttackCommand(GameCharacter attacker, GameCharacter target, Integer forcedDamage) {
        if (attacker == null || target == null) {
            throw new IllegalArgumentException("attacker/target cannot be null");
        }
        this.attacker = attacker;
        this.target = target;
        this.forcedDamage = forcedDamage;
    }

    @Override
    public void execute() {
        targetHealthBefore = target.getHealth();

        int rawDamage = (forcedDamage != null) ? forcedDamage : attacker.attack();
        target.applyDamage(rawDamage);
    }

    @Override
    public void undo() {
        if (targetHealthBefore == null) {
            throw new IllegalStateException("Cannot undo before execute()");
        }
        target.setHealth(targetHealthBefore);
    }
}