package eu.telecomnancy.rpg.patterns.visitor;

import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;

public interface CharacterVisitor {
    void visitWarrior(Warrior w);
    void visitWizard( Wizard w);
    void visitPriest( Priest p);
    
}
