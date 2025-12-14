package eu.telecomnancy.rpg;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameConfigurationTest {

    @Test
    void getInstance_shouldAlwaysReturnSameInstance() {
        GameConfiguration c1 = GameConfiguration.getInstance();
        GameConfiguration c2 = GameConfiguration.getInstance();

        assertSame(c1, c2, "GameConfiguration doit être un Singleton (même instance)");
    }

    @Test
    void settersAndGetters_shouldWork() {
        GameConfiguration config = GameConfiguration.getInstance();

        config.setDifficulty(GameConfiguration.Difficulty.HARD);
        config.setMaxSizeTeam(6);

        assertEquals(GameConfiguration.Difficulty.HARD, config.getDifficulty());
        assertEquals(6, config.getMaxSizeTeam());
    }

    @Test
    void setDifficulty_null_shouldThrow() {
        GameConfiguration config = GameConfiguration.getInstance();
        assertThrows(IllegalArgumentException.class, () -> config.setDifficulty(null));
    }

    @Test
    void setMaxSizeTeam_invalid_shouldThrow() {
        GameConfiguration config = GameConfiguration.getInstance();
        assertThrows(IllegalArgumentException.class, () -> config.setMaxSizeTeam(0));
        assertThrows(IllegalArgumentException.class, () -> config.setMaxSizeTeam(-3));
    }

    @Test
    void legacySnakeCaseMethods_shouldMapToCamelCase() {
        GameConfiguration config = GameConfiguration.getInstance();

        config.setSize_max_team(4);
        assertEquals(4, config.getSize_max_team());
        assertEquals(4, config.getMaxSizeTeam());
    }
}
