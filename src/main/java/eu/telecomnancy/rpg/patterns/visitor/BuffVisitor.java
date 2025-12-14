package eu.telecomnancy.rpg.patterns.visitor;

import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;

public class BuffVisitor implements CharacterVisitor {

    @Override
    public void visitWarrior(Warrior w) {
        int newStrength = (int) (w.getStrength() * 1.15);   
        w.setStrength(newStrength);
    }

    @Override
    public void visitWizard(Wizard w) {
        int newInt = (int) (w.getIntelligence() * 1.20);    
        w.setIntelligence(newInt);
    }

    @Override
    public void visitPriest(Priest p) {
        int newWisdom = (int) (p.getWisdom() * 1.12);    
        p.setWisdom(newWisdom);
    }
}