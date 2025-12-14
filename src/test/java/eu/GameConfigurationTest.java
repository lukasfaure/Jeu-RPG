package eu.telecomnancy.rpg;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameConfigurationTest {

    @Test
    public void testSingletonProperty() {
        // 1. Obtenir la première instance
        GameConfiguration config1 = GameConfiguration.getInstance();

        // 2. Obtenir la deuxième instance
        GameConfiguration config2 = GameConfiguration.getInstance();

        // Vérification de la propriété Singleton : les deux références doivent pointer vers le même objet
        assertSame(config1, config2, "config1 et config2 doivent être la même instance.");
    }

    @Test
    public void testGlobalParametersUpdate() {
        GameConfiguration config = GameConfiguration.getInstance();

        // Paramètres initiaux (par défaut)
        assertEquals("Normal", config.getDifficultyLevel(), "Le niveau de difficulté initial doit être 'Normal'.");
        assertEquals(4, config.getMaxTeamSize(), "La taille maximale d'équipe initiale doit être 4.");

        // Modifier les paramètres
        config.setDifficultyLevel("Hard");
        config.setMaxTeamSize(6);

        // Récupérer une "nouvelle" instance (qui est la même)
        GameConfiguration configCheck = GameConfiguration.getInstance();

        // Vérifier que les changements sont visibles via l'instance de vérification
        assertEquals("Hard", configCheck.getDifficultyLevel(), "Le niveau de difficulté doit être 'Hard' après modification.");
        assertEquals(6, configCheck.getMaxTeamSize(), "La taille maximale d'équipe doit être 6 après modification.");
    }

    @Test
    public void testPrivateConstructorAccessibility() {
        // Vérifie qu'il n'est pas possible d'instancier directement la classe
        // Le code de la classe garantit cela : GameConfiguration config = new GameConfiguration(); ne compile pas.
        // Ce test est plus conceptuel car la vérification est faite à la compilation.
        // Nous nous contentons de vérifier que getInstance() fonctionne correctement.
        assertNotNull(GameConfiguration.getInstance(), "L'instance ne doit pas être null.");
    }
}