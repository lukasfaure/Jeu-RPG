package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.domain.team.TeamBuilder;

public class TeamBuilderTest {

    @Test
    void test_team_builder() {
        Team team = new TeamBuilder("Heroes")
                .addPlayer(new Warrior("Conan"))
                .addPlayer(new Wizard("Gandalf"))
                .addPlayer(new Priest("Anduin"))
                .build();

        assertEquals("Heroes", team.getName());
        assertEquals(3, team.size());
        assertTrue(team.containsPlayer("Conan"));
        assertTrue(team.containsPlayer("Gandalf"));
        assertTrue(team.containsPlayer("Anduin"));
    }
}