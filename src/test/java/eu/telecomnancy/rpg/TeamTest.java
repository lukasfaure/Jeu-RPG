package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Collection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TeamTest {
    private Team team;
    private Warrior warrior;
    private Wizard wizard;
    private Priest priest;
    
    @BeforeEach
    void setUp() {
        team = new Team("TestTeam");
        warrior = new Warrior("TestWarrior");
        wizard = new Wizard("TestWizard");
        priest = new Priest("TestPriest");
    }

    @Test
    void testCreateTeam() {
        assertNotNull(team);
        assertEquals("TestTeam", team.getName());
        assertEquals(0, team.size());
        assertNotNull(team.getPlayers(), "Players collection should not be null");
        assertTrue(team.getPlayers().isEmpty(), "Players collection should be empty");
    }

    @Test 
    void testAddCharacterToTeam() {
        team.addPlayer(warrior);
        assertEquals(1, team.size());
        assertTrue(team.containsPlayer(warrior));
        assertTrue(team.containsPlayer("TestWarrior"));
        
        team.addPlayer(wizard);
        assertEquals(2, team.size());
        assertTrue(team.containsPlayer(wizard));
        assertTrue(team.containsPlayer("TestWizard"));
    }
    
    @Test
    void testGetPlayer() {
        team.addPlayer(warrior);
        team.addPlayer(wizard);
        
        GameCharacter retrievedCharacter = team.getPlayer("TestWarrior");
        assertNotNull(retrievedCharacter);
        assertSame(warrior, retrievedCharacter);
        
        retrievedCharacter = team.getPlayer("TestWizard");
        assertNotNull(retrievedCharacter);
        assertSame(wizard, retrievedCharacter);
        
        retrievedCharacter = team.getPlayer("NonExistentCharacter");
        assertNull(retrievedCharacter);
    }
    
    @Test
    void testRemovePlayerByReference() {
        team.addPlayer(warrior);
        team.addPlayer(wizard);
        assertEquals(2, team.size());
        
        team.removePlayer(warrior);
        assertEquals(1, team.size());
        assertFalse(team.containsPlayer(warrior));
        assertFalse(team.containsPlayer("TestWarrior"));
        assertTrue(team.containsPlayer(wizard));
    }
    
    @Test
    void testRemovePlayerByName() {
        team.addPlayer(warrior);
        team.addPlayer(wizard);
        assertEquals(2, team.size());
        
        team.removePlayer("TestWizard");
        assertEquals(1, team.size());
        assertFalse(team.containsPlayer(wizard));
        assertFalse(team.containsPlayer("TestWizard"));
        assertTrue(team.containsPlayer(warrior));
    }
    
    @Test
    void testGetPlayers() {
        team.addPlayer(warrior);
        team.addPlayer(wizard);
        team.addPlayer(priest);
        
        Collection<GameCharacter> players = team.getPlayers();
        assertEquals(3, players.size());
        assertTrue(players.contains(warrior));
        assertTrue(players.contains(wizard));
        assertTrue(players.contains(priest));
    }
    
    @Test
    void testContainsPlayer() {
        assertFalse(team.containsPlayer(warrior));
        assertFalse(team.containsPlayer("TestWarrior"));
        
        team.addPlayer(warrior);
        
        assertTrue(team.containsPlayer(warrior));
        assertTrue(team.containsPlayer("TestWarrior"));
    }
}