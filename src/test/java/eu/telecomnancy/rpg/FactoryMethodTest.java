package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.patterns.factory.CharacterCreator;
import eu.telecomnancy.rpg.patterns.factory.PriestCreator;
import eu.telecomnancy.rpg.patterns.factory.WarriorCreator;
import eu.telecomnancy.rpg.patterns.factory.WizardCreator;

public class FactoryMethodTest {

    @Test
    void test_create_warrior() {
        CharacterCreator creator = new WarriorCreator();
        GameCharacter c = creator.createCharacter("Conan");

        assertNotNull(c);
        assertTrue(c instanceof Warrior);
        assertEquals("Conan", c.getName());
    }

    @Test
    void test_create_wizard() {
        CharacterCreator creator = new WizardCreator();
        GameCharacter c = creator.createCharacter("Gandalf");

        assertNotNull(c);
        assertTrue(c instanceof Wizard);
        assertEquals("Gandalf", c.getName());
    }

    @Test
    void test_create_priest() {
        CharacterCreator creator = new PriestCreator();
        GameCharacter c = creator.createCharacter("Anduin");

        assertNotNull(c);
        assertTrue(c instanceof Priest);
        assertEquals("Anduin", c.getName());
    }
}