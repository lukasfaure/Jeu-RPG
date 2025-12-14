package eu.telecomnancy.rpg.patterns.command;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.patterns.visitor.HealVisitor;

public class HealCommand implements Command {

    private final GameCharacter target;
    private final int amount;

    private Integer targetHealthBefore = null;

    public HealCommand(GameCharacter target, int amount) {
        if (target == null) {
            throw new IllegalArgumentException("target cannot be null");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
        this.target = target;
        this.amount = amount;
    }

    @Override
    public void execute() {
        targetHealthBefore = target.getHealth();
        target.accept(new HealVisitor(amount));
    }

    @Override
    public void undo() {
        if (targetHealthBefore == null) {
            throw new IllegalStateException("Cannot undo before execute()");
        }
        target.setHealth(targetHealthBefore);
    }
}