package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests pour la classe GameConfiguration (pattern Singleton)
 */
public class GameConfigurationTest {
    
    @BeforeEach
    public void setUp() {
        // Réinitialiser l'instance entre les tests
        GameConfiguration.reset();
    }
    
    @Test
    public void testSingletonInstance() {
        // Vérifier que nous obtenons la même instance à chaque appel
        GameConfiguration instance1 = GameConfiguration.getInstance();
        GameConfiguration instance2 = GameConfiguration.getInstance();
        
        assertNotNull(instance1);
        assertNotNull(instance2);
        assertSame(instance1, instance2, "Les instances devraient être identiques (Singleton)");
    }
    
    @Test
    public void testDefaultValues() {
        GameConfiguration config = GameConfiguration.getInstance();
        
        assertEquals(GameConfiguration.DifficultyLevel.NORMAL, config.getDifficultyLevel(),
                "Le niveau de difficulté par défaut devrait être NORMAL");
        assertEquals(5, config.getMaxTeamSize(),
                "La taille maximale d'équipe par défaut devrait être 5");
    }
    
    @Test
    public void testSetDifficultyLevel() {
        GameConfiguration config = GameConfiguration.getInstance();
        
        config.setDifficultyLevel(GameConfiguration.DifficultyLevel.HARD);
        assertEquals(GameConfiguration.DifficultyLevel.HARD, config.getDifficultyLevel(),
                "Le niveau de difficulté devrait être HARD après modification");
    }
    
    @Test
    public void testSetMaxTeamSize() {
        GameConfiguration config = GameConfiguration.getInstance();
        
        config.setMaxTeamSize(8);
        assertEquals(8, config.getMaxTeamSize(),
                "La taille maximale d'équipe devrait être 8 après modification");
        
        // Tester avec une valeur invalide
        config.setMaxTeamSize(-1);
        assertEquals(8, config.getMaxTeamSize(),
                "La taille maximale d'équipe ne devrait pas changer avec une valeur négative");
    }
    
    @Test
    public void testDifficultyAdjustments() {
        GameConfiguration config = GameConfiguration.getInstance();
        
        // Tester les ajustements en fonction de la difficulté
        config.setBaseEnemyHealth(100);
        config.setBaseEnemyStrength(10);
        
        // Difficulté EASY
        config.setDifficultyLevel(GameConfiguration.DifficultyLevel.EASY);
        assertEquals(80, config.getAdjustedEnemyHealth(), 
                "La santé ajustée devrait être réduite en difficulté EASY");
        assertEquals(8, config.getAdjustedEnemyStrength(), 
                "La force ajustée devrait être réduite en difficulté EASY");
        assertEquals(2, config.getAdjustedEnemyCount(3), 
                "Le nombre d'ennemis devrait être réduit en difficulté EASY");
        
        // Difficulté HARD
        config.setDifficultyLevel(GameConfiguration.DifficultyLevel.HARD);
        assertEquals(120, config.getAdjustedEnemyHealth(), 
                "La santé ajustée devrait être augmentée en difficulté HARD");
        assertEquals(12, config.getAdjustedEnemyStrength(), 
                "La force ajustée devrait être augmentée en difficulté HARD");
        assertEquals(3, config.getAdjustedEnemyCount(3), 
                "Le nombre d'ennemis devrait rester inchangé en difficulté HARD");
        
        // Difficulté NIGHTMARE
        config.setDifficultyLevel(GameConfiguration.DifficultyLevel.NIGHTMARE);
        assertEquals(150, config.getAdjustedEnemyHealth(), 
                "La santé ajustée devrait être fortement augmentée en difficulté NIGHTMARE");
        assertEquals(15, config.getAdjustedEnemyStrength(), 
                "La force ajustée devrait être fortement augmentée en difficulté NIGHTMARE");
        assertEquals(4, config.getAdjustedEnemyCount(3), 
                "Le nombre d'ennemis devrait être augmenté en difficulté NIGHTMARE");
    }
}
