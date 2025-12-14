package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;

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
    void testGetMaxHealth() {
        // Vérifier que les points de vie maximaux sont calculés correctement
        // Niveau 1 : Warrior = 110, Wizard = 60, Priest = 80
        assertEquals(110, warrior.getMaxHealth(), "Warrior should have 110 max health at level 1");
        assertEquals(60, wizard.getMaxHealth(), "Wizard should have 60 max health at level 1");
        assertEquals(80, priest.getMaxHealth(), "Priest should have 80 max health at level 1");
        
        // Augmenter le niveau et vérifier que les points de vie maximaux augmentent
        warrior.setLevel(2);
        wizard.setLevel(2);
        priest.setLevel(2);
        
        assertEquals(120, warrior.getMaxHealth(), "Warrior should have 120 max health at level 2");
        assertEquals(70, wizard.getMaxHealth(), "Wizard should have 70 max health at level 2");
        assertEquals(90, priest.getMaxHealth(), "Priest should have 90 max health at level 2");
    }
    
    @Test
    void testHealthInitialization() {
        // Vérifier que les points de vie sont initialisés à la valeur maximale
        assertEquals(warrior.getMaxHealth(), warrior.getHealth(), "Warrior's health should be initialized to max health");
        assertEquals(wizard.getMaxHealth(), wizard.getHealth(), "Wizard's health should be initialized to max health");
        assertEquals(priest.getMaxHealth(), priest.getHealth(), "Priest's health should be initialized to max health");
    }
    
    @Test
    void testHealthReset() {
        // Réduire les points de vie
        warrior.setHealth(10);
        wizard.setHealth(5);
        priest.setHealth(15);
        
        // Vérifier que les points de vie ont été réduits
        assertEquals(10, warrior.getHealth());
        assertEquals(5, wizard.getHealth());
        assertEquals(15, priest.getHealth());
        
        // Réinitialiser les points de vie au maximum
        warrior.setHealth(warrior.getMaxHealth());
        wizard.setHealth(wizard.getMaxHealth());
        priest.setHealth(priest.getMaxHealth());
        
        // Vérifier que les points de vie ont été réinitialisés correctement
        assertEquals(warrior.getMaxHealth(), warrior.getHealth(), "Warrior's health should be reset to max health");
        assertEquals(wizard.getMaxHealth(), wizard.getHealth(), "Wizard's health should be reset to max health");
        assertEquals(priest.getMaxHealth(), priest.getHealth(), "Priest's health should be reset to max health");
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
        
        // Le Warrior réduit les dégâts de base de (level * 2), avec un minimum de 1 dégât
        int expectedDamage = Math.max(1, damageAmount - (warrior.getLevel() * 2));
        assertEquals(initialHealth - expectedDamage, warrior.getHealth());
    }
    
    @Test
    void testApplyDamageNotBelowZero() {
        int damageAmount = warrior.getHealth() + 100; // Dégâts largement supérieurs à la vie
        
        warrior.applyDamage(damageAmount);
        
        // Même avec la réduction de dégâts, on doit atteindre 0 HP (jamais en dessous)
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
