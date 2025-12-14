package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.CombatManager;
import eu.telecomnancy.rpg.facade.TeamManager;
import eu.telecomnancy.rpg.impl.SimpleCombatManager;
import eu.telecomnancy.rpg.impl.SimpleTeamManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires pour vérifier la réinitialisation des équipes après un combat
 * et la création d'équipe.
 */
public class CombatResetTest {
    private TeamManager teamManager;
    private CombatManager combatManager;
    private Team team1;
    private Team team2;
    
    @BeforeEach
    void setUp() {
        // Initialiser les gestionnaires
        teamManager = new SimpleTeamManager();
        combatManager = new SimpleCombatManager();
        
        // Créer deux équipes pour les tests
        team1 = new Team("TestTeam1");
        team2 = new Team("TestTeam2");
        
        // Ajouter des personnages aux équipes
        team1.addPlayer(new Warrior("Warrior1"));
        team1.addPlayer(new Wizard("Wizard1"));
        team1.addPlayer(new Priest("Priest1"));
        
        team2.addPlayer(new Warrior("Warrior2"));
        team2.addPlayer(new Wizard("Wizard2"));
        team2.addPlayer(new Priest("Priest2"));
        
        // Enregistrer les équipes dans le gestionnaire d'équipes
        teamManager.addTeam(team1.getName());
        teamManager.addTeam(team2.getName());
        
        // Créer des références aux personnages pour les ajouter via le gestionnaire
        GameCharacter warrior1 = new Warrior("Warrior1");
        GameCharacter wizard1 = new Wizard("Wizard1");
        GameCharacter priest1 = new Priest("Priest1");
        
        GameCharacter warrior2 = new Warrior("Warrior2");
        GameCharacter wizard2 = new Wizard("Wizard2");
        GameCharacter priest2 = new Priest("Priest2");
        
        // Ajouter les personnages aux équipes
        team1.addPlayer(warrior1);
        team1.addPlayer(wizard1);
        team1.addPlayer(priest1);
        
        team2.addPlayer(warrior2);
        team2.addPlayer(wizard2);
        team2.addPlayer(priest2);
        
        // Ajouter les personnages aux équipes via le gestionnaire
        teamManager.addCharacterToTeam(warrior1, team1);
        teamManager.addCharacterToTeam(wizard1, team1);
        teamManager.addCharacterToTeam(priest1, team1);
        
        teamManager.addCharacterToTeam(warrior2, team2);
        teamManager.addCharacterToTeam(wizard2, team2);
        teamManager.addCharacterToTeam(priest2, team2);
    }
    
    /**
     * Teste la création d'une équipe et l'ajout de personnages.
     */
    @Test
    void testTeamCreation() {
        // Créer une nouvelle équipe
        Team newTeam = new Team("NewTeam");
        
        // Vérifier que l'équipe est correctement initialisée
        assertNotNull(newTeam);
        assertEquals("NewTeam", newTeam.getName());
        assertEquals(0, newTeam.getPlayers().size());
        
        // Ajouter des personnages à l'équipe
        GameCharacter warrior = new Warrior("NewWarrior");
        GameCharacter wizard = new Wizard("NewWizard");
        
        newTeam.addPlayer(warrior);
        newTeam.addPlayer(wizard);
        
        // Vérifier que les personnages ont été ajoutés
        assertEquals(2, newTeam.getPlayers().size());
        assertTrue(newTeam.getPlayers().contains(warrior));
        assertTrue(newTeam.getPlayers().contains(wizard));
        
        // Ajouter l'équipe au gestionnaire
        Team managedTeam = teamManager.addTeam(newTeam.getName());
        
        // Ajouter les personnages à l'équipe via le gestionnaire directement
        teamManager.addCharacterToTeam(warrior, managedTeam);
        teamManager.addCharacterToTeam(wizard, managedTeam);
        
        // Vérifier que l'équipe a été ajoutée au gestionnaire
        assertTrue(teamManager.containsTeam(managedTeam));
    }
    
    /**
     * Teste la réinitialisation des points de vie des personnages après un combat.
     */
    @Test
    void testTeamReset() {
        // Récupérer le guerrier de l'équipe 1 et le magicien de l'équipe 2
        GameCharacter warrior1 = team1.getPlayers().stream()
                .filter(p -> p instanceof Warrior)
                .findFirst()
                .get();
        
        GameCharacter wizard2 = team2.getPlayers().stream()
                .filter(p -> p instanceof Wizard)
                .findFirst()
                .get();

        System.out.println("Warrior 1 "+warrior1.getHealth());
        
        // Enregistrer les points de vie initiaux (avant d'appliquer des dégâts)
        int warrior1InitialHealth = warrior1.getHealth();
        int wizard2InitialHealth = wizard2.getHealth();
        
        // Simuler des dégâts aux personnages
        warrior1.applyDamage(20);
        wizard2.applyDamage(15);
        
        // Vérifier que les dégâts ont été appliqués
        int warrior1DamagedHealth = warrior1.getHealth();
        int wizard2DamagedHealth = wizard2.getHealth();
        
        assertTrue(warrior1DamagedHealth < warrior1InitialHealth);
        assertTrue(wizard2DamagedHealth < wizard2InitialHealth);
        
        // Réinitialiser les équipes
        team1.reset();
        team2.reset();
        
        // Vérifier que les points de vie ont été restaurés à leur valeur initiale
        assertEquals(warrior1InitialHealth, warrior1.getHealth(), 
                "La santé du guerrier devrait être restaurée à sa valeur initiale");
        assertEquals(wizard2InitialHealth, wizard2.getHealth(), 
                "La santé du magicien devrait être restaurée à sa valeur initiale");
    }
    
    /**
     * Teste la réinitialisation des équipes après un combat complet.
     */
    @Test
    void testResetAfterCombat() {
        // Démarrer un combat
        combatManager.startCombat(team1, team2);
        
        // Appliquer des dégâts manuellement à certains personnages pour être sûr
        GameCharacter warrior1 = team1.getPlayers().stream()
                .filter(p -> p instanceof Warrior)
                .findFirst()
                .get();
        int warrior1InitialHealth = warrior1.getHealth();
        warrior1.applyDamage(20);
        
        GameCharacter wizard2 = team2.getPlayers().stream()
                .filter(p -> p instanceof Wizard)
                .findFirst()
                .get();
        int wizard2InitialHealth = wizard2.getHealth();
        wizard2.applyDamage(15);
        
        // Vérifier que des dégâts ont été infligés directement sur les personnages
        assertTrue(warrior1.getHealth() < warrior1InitialHealth, 
                "Le guerrier devrait avoir subi des dégâts");
        assertTrue(wizard2.getHealth() < wizard2InitialHealth, 
                "Le magicien devrait avoir subi des dégâts");
        
        // Arrêter le combat
        combatManager.stopCombat();
        
        // Réinitialiser les équipes
        team1.reset();
        team2.reset();
        
        // Vérifier que tous les personnages ont retrouvé leurs points de vie initiaux
        assertEquals(warrior1InitialHealth, warrior1.getHealth(), 
                "La santé du guerrier devrait être restaurée après réinitialisation");
        assertEquals(wizard2InitialHealth, wizard2.getHealth(), 
                "La santé du magicien devrait être restaurée après réinitialisation");
    }
    
}
