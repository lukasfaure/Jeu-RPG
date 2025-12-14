package eu.telecomnancy.rpg.patterns.visitor;

import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;

public class DebuffVisitor implements CharacterVisitor {

    @Override
    public void visitWarrior(Warrior w) {
        int newStrength = (int) (w.getStrength() * 0.85);   
        w.setStrength(newStrength);
    }

    @Override
    public void visitWizard(Wizard w) {
        int newInt = (int) (w.getIntelligence() * 0.8);    
        w.setIntelligence(newInt);
    }

    @Override
    public void visitPriest(Priest p) {
        int newWisdom = (int) (p.getWisdom() * 0.88);    
        p.setWisdom(newWisdom);
    }
}