package eu.telecomnancy.rpg.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.TeamManager;
import eu.telecomnancy.rpg.impl.SimpleCombatManager;
import eu.telecomnancy.rpg.impl.SimpleTeamManager;

/**
 * Tests pour la classe MainController.
 * Note: Ces tests sont limités car ils n'incluent pas l'interface graphique.
 */
public class MainControllerTest {
    
    private MainController controller;
    private TeamManager teamManager;
    private SimpleCombatManager combatManager;
    private Team team1;
    private Team team2;
    private Warrior warrior1;
    private Wizard wizard1;
    private Warrior warrior2;
    private Wizard wizard2;
    
    @BeforeEach
    void setUp() throws Exception {
        // Initialiser les gestionnaires
        teamManager = new SimpleTeamManager();
        combatManager = new SimpleCombatManager();
        
        // Créer les équipes de test
        team1 = teamManager.addTeam("TestTeam1");
        team2 = teamManager.addTeam("TestTeam2");
        
        // Créer les personnages
        warrior1 = new Warrior("TestWarrior1");
        wizard1 = new Wizard("TestWizard1");
        warrior2 = new Warrior("TestWarrior2");
        wizard2 = new Wizard("TestWizard2");
        
        // Ajouter les personnages aux équipes
        teamManager.addCharacterToTeam(warrior1, team1);
        teamManager.addCharacterToTeam(wizard1, team1);
        teamManager.addCharacterToTeam(warrior2, team2);
        teamManager.addCharacterToTeam(wizard2, team2);
    }
    
    /**
     * Test pour vérifier que la méthode getMaxHealth retourne les valeurs correctes.
     */
    @Test
    void testCharacterMaxHealth() {
        // Vérifier les points de vie maximaux pour chaque type de personnage au niveau 1
        assertEquals(110, warrior1.getMaxHealth(), "Warrior should have 110 max health at level 1");
        assertEquals(60, wizard1.getMaxHealth(), "Wizard should have 60 max health at level 1");
        
        // Créer un prêtre pour tester
        Priest priest = new Priest("TestPriest");
        assertEquals(80, priest.getMaxHealth(), "Priest should have 80 max health at level 1");
        
        // Augmenter le niveau et vérifier que les points de vie maximaux augmentent
        warrior1.setLevel(2);
        assertEquals(120, warrior1.getMaxHealth(), "Warrior should have 120 max health at level 2");
        
        wizard1.setLevel(3);
        assertEquals(80, wizard1.getMaxHealth(), "Wizard should have 80 max health at level 3");
        
        priest.setLevel(4);
        assertEquals(110, priest.getMaxHealth(), "Priest should have 110 max health at level 4");
    }
    
    /**
     * Test pour vérifier que les points de vie sont correctement initialisés.
     */
    @Test
    void testCharacterHealthInitialization() {
        // Vérifier que les points de vie sont initialisés au maximum
        assertEquals(warrior1.getMaxHealth(), warrior1.getHealth(), 
                "Warrior's health should be initialized to max health");
        assertEquals(wizard1.getMaxHealth(), wizard1.getHealth(), 
                "Wizard's health should be initialized to max health");
        
        // Créer un nouveau personnage et vérifier que sa vie est au maximum
        Priest priest = new Priest("NewPriest");
        assertEquals(priest.getMaxHealth(), priest.getHealth(),
                "Newly created character's health should be at max");
    }
    
    /**
     * Test pour vérifier que la réinitialisation de la vie fonctionne correctement.
     */
    @Test
    void testCharacterHealthReset() {
        // Réduire les points de vie
        warrior1.setHealth(10);
        wizard1.setHealth(5);
        
        // Vérifier que les points de vie ont été réduits
        assertEquals(10, warrior1.getHealth());
        assertEquals(5, wizard1.getHealth());
        
        // Réinitialiser les points de vie au maximum
        warrior1.setHealth(warrior1.getMaxHealth());
        wizard1.setHealth(wizard1.getMaxHealth());
        
        // Vérifier que les points de vie ont été réinitialisés correctement
        assertEquals(warrior1.getMaxHealth(), warrior1.getHealth(), 
                "Warrior's health should be reset to max health");
        assertEquals(wizard1.getMaxHealth(), wizard1.getHealth(), 
                "Wizard's health should be reset to max health");
    }
}
