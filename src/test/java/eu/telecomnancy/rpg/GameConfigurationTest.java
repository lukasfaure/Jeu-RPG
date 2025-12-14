package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.config.GameConfiguration;

public class GameConfigurationTest {

    @Test
    void test_game_instance() {
        GameConfiguration c1 = GameConfiguration.getInstance();
        GameConfiguration c2 = GameConfiguration.getInstance();
        assertSame(c1, c2);
    }

    @Test
    void test_setters() {
        GameConfiguration c1 = GameConfiguration.getInstance();
        GameConfiguration c2 = GameConfiguration.getInstance();

        c1.setSize_max_team(7);
        assertEquals(7, c2.getSize_max_team());

        c1.setDifficulty(GameConfiguration.Difficulty.HARD);
        assertEquals(GameConfiguration.Difficulty.HARD, c2.getDifficutly());
    }
}