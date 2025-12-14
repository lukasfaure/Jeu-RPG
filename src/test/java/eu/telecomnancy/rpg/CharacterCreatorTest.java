package eu.telecomnancy.rpg;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CharacterCreatorTest {

    @Test
    void priestCreator_shouldCreatePriestWithName() {
        CharacterCreator creator = new PriestCreator();
        GameCharacter c = creator.createCharacter("Anduin");

        assertNotNull(c);
        assertTrue(c instanceof Priest);
        assertEquals("Anduin", c.getName());
    }

    @Test
    void warriorCreator_shouldCreateWarriorWithName() {
        CharacterCreator creator = new WarriorCreator();
        GameCharacter c = creator.createCharacter("Guts");

        assertNotNull(c);
        assertTrue(c instanceof Warrior);
        assertEquals("Guts", c.getName());
    }

    @Test
    void wizardCreator_shouldCreateWizardWithName() {
        CharacterCreator creator = new WizardCreator();
        GameCharacter c = creator.createCharacter("Gandalf");

        assertNotNull(c);
        assertTrue(c instanceof Wizard);
        assertEquals("Gandalf", c.getName());
    }
}
