package eu.telecomnancy.rpg.patterns.factory;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Wizard;

public class WizardCreator implements CharacterCreator{
    @Override
    public GameCharacter createCharacter(String namae){
        return new Wizard(namae);
    }
}