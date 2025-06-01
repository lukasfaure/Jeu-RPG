package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

public class CharacterTest {
    private Warrior warrior;
    private Wizard wizard;
    private Priest priest;
    
    @BeforeEach
    void setUp() {
        warrior = new Warrior("TestWarrior");
        wizard = new Wizard("TestWizard");
        priest = new Priest("TestPriest");
    }
    
    @Test
    void testCreateWarrior() {
        assertNotNull(warrior);
        assertEquals("TestWarrior", warrior.getName());
        assertEquals(1, warrior.getLevel());
        assertEquals(0, warrior.getExperiencePoints());
        assertTrue(warrior.getHealth() > 0, "Warrior should have positive health");
        assertTrue(warrior.getStrength() > 0, "Warrior should have positive strength");
    }
    
    @Test
    void testCreateWizard() {
        assertNotNull(wizard);
        assertEquals("TestWizard", wizard.getName());
        assertEquals(1, wizard.getLevel());
        assertEquals(0, wizard.getExperiencePoints());
        assertTrue(wizard.getHealth() > 0, "Wizard should have positive health");
        assertTrue(wizard.getIntelligence() > 0, "Wizard should have positive intelligence");
    }
    
    @Test
    void testCreatePriest() {
        assertNotNull(priest);
        assertEquals("TestPriest", priest.getName());
        assertEquals(1, priest.getLevel());
        assertEquals(0, priest.getExperiencePoints());
        assertTrue(priest.getHealth() > 0, "Priest should have positive health");
        assertTrue(priest.getWisdom() > 0, "Priest should have positive wisdom");
    }
    
    @Test
    void testWarriorAttackAndDefense() {
        int attackValue = warrior.attack();
        int defenseValue = warrior.defense();
        
        assertTrue(attackValue > 0, "Warrior attack should be positive");
        assertTrue(defenseValue > 0, "Warrior defense should be positive");
        assertTrue(attackValue > defenseValue, "Warrior attack should typically be higher than defense");
    }
    
    @Test
    void testWizardAttackAndDefense() {
        int attackValue = wizard.attack();
        int defenseValue = wizard.defense();
        
        assertTrue(attackValue > 0, "Wizard attack should be positive");
        assertTrue(defenseValue > 0, "Wizard defense should be positive");
        assertTrue(attackValue > defenseValue, "Wizard attack should typically be higher than defense");
    }
    
    @Test
    void testPriestAttackAndDefense() {
        int attackValue = priest.attack();
        int defenseValue = priest.defense();
        
        assertTrue(attackValue > 0, "Priest attack should be positive");
        assertTrue(defenseValue > 0, "Priest defense should be positive");
    }
    
    @Test
    void testWarriorDamageCalculation() {
        int initialDamage = 20;
        int calculatedDamage = warrior.damage(initialDamage);
        
        // Warriors reduce damage by (level * 2)
        assertTrue(calculatedDamage < initialDamage, "Warrior should reduce damage");
        assertEquals(initialDamage - (warrior.getLevel() * 2), calculatedDamage);
    }
    
    @Test
    void testWizardDamageCalculation() {
        int initialDamage = 20;
        int calculatedDamage = wizard.damage(initialDamage);
        
        // Wizards increase damage by damage/5
        assertTrue(calculatedDamage > initialDamage, "Wizard should increase damage");
        assertEquals(initialDamage + (initialDamage / 5), calculatedDamage);
    }
    
    @Test
    void testPriestDamageCalculation() {
        int initialDamage = 20;
        int calculatedDamage = priest.damage(initialDamage);
        
        // Priests take normal damage
        assertEquals(initialDamage, calculatedDamage);
    }
    
    @Test
    void testApplyDamage() {
        int initialHealth = warrior.getHealth();
        int damageAmount = 10;
        
        warrior.applyDamage(damageAmount);
        
        assertEquals(initialHealth - damageAmount, warrior.getHealth());
    }
    
    @Test
    void testApplyDamageNotBelowZero() {
        int damageAmount = warrior.getHealth() + 100; // Damage more than health
        
        warrior.applyDamage(damageAmount);
        
        assertEquals(0, warrior.getHealth(), "Health should not go below zero");
    }
    
    @Test
    void testPriestHealAbility() {
        // Setup: reduce warrior health
        int initialHealth = warrior.getHealth();
        warrior.applyDamage(20);
        assertTrue(warrior.getHealth() < initialHealth);
        
        // Test healing
        int healedAmount = priest.heal(warrior);
        
        assertTrue(healedAmount > 0, "Healing amount should be positive");
        assertTrue(warrior.getHealth() > initialHealth - 20, "Warrior should have been healed");
    }
    
    @Test
    void testLevelAndExperience() {
        assertEquals(1, warrior.getLevel());
        assertEquals(0, warrior.getExperiencePoints());
        
        warrior.setExperiencePoints(100);
        assertEquals(100, warrior.getExperiencePoints());
        
        warrior.setLevel(2);
        assertEquals(2, warrior.getLevel());
    }
    
    @Test
    void testToString() {
        String expectedPattern = "TestWarrior \\(Level 1\\) with \\d+ HP and 0 XP";
        assertTrue(warrior.toString().matches(expectedPattern), 
                "toString should match expected pattern: " + expectedPattern);
    }
}
