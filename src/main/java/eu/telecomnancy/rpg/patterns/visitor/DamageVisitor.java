package eu.telecomnancy.rpg.patterns.visitor;

import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;

public class DamageVisitor implements CharacterVisitor {

    private final int damage;

    public DamageVisitor(int damage) {
        
        this.damage = damage;
    }

    @Override
    public void visitWarrior(Warrior w) {
        w.applyDamage(damage);
    }

    @Override
    public void visitWizard(Wizard w) {
        w.applyDamage(damage);
    }

    @Override
    public void visitPriest(Priest p) {
        p.applyDamage(damage);
    }
}