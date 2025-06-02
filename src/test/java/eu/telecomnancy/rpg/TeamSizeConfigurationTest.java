package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.impl.SimpleTeamManager;

/**
 * Tests pour vérifier que la taille maximale des équipes est bien contrôlée
 * par la configuration globale du jeu (GameConfiguration).
 */
public class TeamSizeConfigurationTest {
    
    private TeamManager teamManager;
    private Team team;
    
    @BeforeEach
    public void setUp() {
        // Réinitialiser l'instance de configuration entre les tests
        GameConfiguration.reset();
        
        // Créer un gestionnaire d'équipes et une équipe de test
        teamManager = new SimpleTeamManager();
        team = teamManager.addTeam("TestTeam");
    }
    
    @Test
    public void testDefaultMaxTeamSize() {
        // La taille maximale par défaut est de 5
        GameConfiguration config = GameConfiguration.getInstance();
        assertEquals(5, config.getMaxTeamSize());
        
        // Ajouter 5 personnages (maximum autorisé)
        for (int i = 1; i <= 5; i++) {
            GameCharacter character = new Warrior("Character" + i);
            teamManager.addCharacterToTeam(character, team);
        }
        
        // Vérifier que l'équipe contient bien 5 personnages
        assertEquals(5, team.size());
        
        // Essayer d'ajouter un 6ème personnage devrait lancer une exception
        GameCharacter extraCharacter = new Warrior("ExtraCharacter");
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            teamManager.addCharacterToTeam(extraCharacter, team);
        });
        
        // Vérifier le message d'erreur
        String expectedMessage = "Cannot add character to team 'TestTeam'. Maximum team size (5) reached.";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }
    
    @Test
    public void testCustomMaxTeamSize() {
        // Modifier la taille maximale à 3
        GameConfiguration config = GameConfiguration.getInstance();
        config.setMaxTeamSize(3);
        assertEquals(3, config.getMaxTeamSize());
        
        // Ajouter 3 personnages (maximum autorisé)
        for (int i = 1; i <= 3; i++) {
            GameCharacter character = new Warrior("Character" + i);
            teamManager.addCharacterToTeam(character, team);
        }
        
        // Vérifier que l'équipe contient bien 3 personnages
        assertEquals(3, team.size());
        
        // Essayer d'ajouter un 4ème personnage devrait lancer une exception
        GameCharacter extraCharacter = new Warrior("ExtraCharacter");
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            teamManager.addCharacterToTeam(extraCharacter, team);
        });
        
        // Vérifier le message d'erreur
        String expectedMessage = "Cannot add character to team 'TestTeam'. Maximum team size (3) reached.";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }
    
    @Test
    public void testIncreaseMaxTeamSize() {
        // Commencer avec une taille maximale de 2
        GameConfiguration config = GameConfiguration.getInstance();
        config.setMaxTeamSize(2);
        
        // Ajouter 2 personnages
        for (int i = 1; i <= 2; i++) {
            GameCharacter character = new Warrior("Character" + i);
            teamManager.addCharacterToTeam(character, team);
        }
        
        // Essayer d'ajouter un 3ème personnage devrait échouer
        GameCharacter extraCharacter = new Warrior("ExtraCharacter");
        assertThrows(IllegalStateException.class, () -> {
            teamManager.addCharacterToTeam(extraCharacter, team);
        });
        
        // Augmenter la taille maximale à 4
        config.setMaxTeamSize(4);
        
        // Maintenant on devrait pouvoir ajouter 2 personnages de plus
        teamManager.addCharacterToTeam(extraCharacter, team);
        GameCharacter anotherCharacter = new Wizard("AnotherCharacter");
        teamManager.addCharacterToTeam(anotherCharacter, team);
        
        // Vérifier que l'équipe contient maintenant 4 personnages
        assertEquals(4, team.size());
    }
}
