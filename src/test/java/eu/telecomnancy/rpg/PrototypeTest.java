package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Iterator;

import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;

public class PrototypeTest {

    @Test
    void test_deep_clone() {
        Team test_team = new Team("Proto");
        test_team.addPlayer(new Warrior("Conan"));
        test_team.addPlayer(new Wizard("Gandalf"));
        test_team.addPlayer(new Priest("Anduin"));

        Team clone = test_team.clone();

        assertNotSame(test_team, clone);
        assertEquals(test_team.getName(), clone.getName());
        assertEquals(test_team.size(), clone.size());

        Iterator<GameCharacter> it1 = test_team.getPlayers().iterator();
        Iterator<GameCharacter> it2 = clone.getPlayers().iterator();

        while (it1.hasNext() && it2.hasNext()) {
            GameCharacter a = it1.next();
            GameCharacter b = it2.next();

            // même "contenu"
            assertEquals(a.getName(), b.getName());
            assertEquals(a.getClass(), b.getClass());

            // mais objets différents 
            assertNotSame(a, b);
        }
    }
}