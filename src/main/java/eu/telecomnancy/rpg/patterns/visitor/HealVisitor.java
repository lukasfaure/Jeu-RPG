package eu.telecomnancy.rpg.patterns.visitor;

import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;

public class HealVisitor implements CharacterVisitor {

    private int amount;

    public HealVisitor(int amount) {
        this.amount = amount;
    }

    @Override
    public void visitWarrior(Warrior w) {
        w.heal(amount);
    }

    @Override
    public void visitWizard(Wizard w) {
        w.heal(amount);
    }

    @Override
    public void visitPriest(Priest p) {
        p.heal(amount);
    }
}