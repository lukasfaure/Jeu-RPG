package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.impl.SimpleTeamManager;

class TeamManagerTest {
    private TeamManager teamManager;
    private Warrior warrior;
    private Wizard wizard;
    private Priest priest;
    
    @BeforeEach
    void setUp() {
        teamManager = new SimpleTeamManager();
        warrior = new Warrior("TestWarrior");
        wizard = new Wizard("TestWizard");
        priest = new Priest("TestPriest");
    }
    
    @Test
    void testAddTeam() {
        Team team = teamManager.addTeam("Team1");
        
        assertNotNull(team);
        assertEquals("Team1", team.getName());
        assertEquals(0, team.size());
        assertTrue(teamManager.containsTeam(team));
        
        Collection<Team> teams = teamManager.getTeams();
        assertEquals(1, teams.size());
        assertTrue(teams.contains(team));
    }
    
    @Test
    void testAddTeamWithNullName() {
        assertThrows(IllegalArgumentException.class, () -> {
            teamManager.addTeam(null);
        });
    }
    
    @Test
    void testAddTeamWithEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> {
            teamManager.addTeam("");
        });
    }
    
    @Test
    void testAddTeamWithDuplicateName() {
        teamManager.addTeam("Team1");
        
        assertThrows(IllegalArgumentException.class, () -> {
            teamManager.addTeam("Team1");
        });
    }
    
    @Test
    void testRemoveTeam() {
        Team team1 = teamManager.addTeam("Team1");
        Team team2 = teamManager.addTeam("Team2");
        
        assertEquals(2, teamManager.getTeams().size());
        
        teamManager.removeTeam(team1);
        
        assertEquals(1, teamManager.getTeams().size());
        assertFalse(teamManager.containsTeam(team1));
        assertTrue(teamManager.containsTeam(team2));
    }
    
    @Test
    void testAddCharacterToTeam() {
        Team team = teamManager.addTeam("Team1");
        
        teamManager.addCharacterToTeam(warrior, team);
        
        assertEquals(1, team.size());
        assertTrue(team.containsPlayer(warrior));
        
        teamManager.addCharacterToTeam(wizard, team);
        
        assertEquals(2, team.size());
        assertTrue(team.containsPlayer(wizard));
    }
    
    @Test
    void testRemoveCharacterFromTeam() {
        Team team = teamManager.addTeam("Team1");
        teamManager.addCharacterToTeam(warrior, team);
        teamManager.addCharacterToTeam(wizard, team);
        
        assertEquals(2, team.size());
        
        teamManager.removeCharacterFromTeam(warrior, team);
        
        assertEquals(1, team.size());
        assertFalse(team.containsPlayer(warrior));
        assertTrue(team.containsPlayer(wizard));
    }
    
    @Test
    void testGetCharacter() {
        Team team = teamManager.addTeam("Team1");
        teamManager.addCharacterToTeam(warrior, team);
        teamManager.addCharacterToTeam(wizard, team);
        
        GameCharacter retrievedCharacter = teamManager.getCharacter(team, "TestWarrior");
        
        assertNotNull(retrievedCharacter);
        assertSame(warrior, retrievedCharacter);
        
        retrievedCharacter = teamManager.getCharacter(team, "NonExistentCharacter");
        assertNull(retrievedCharacter);
    }
    
    @Test
    void testGetCharactersInTeam() {
        Team team = teamManager.addTeam("Team1");
        teamManager.addCharacterToTeam(warrior, team);
        teamManager.addCharacterToTeam(wizard, team);
        
        Collection<GameCharacter> characters = teamManager.getCharactersInTeam(team);
        
        assertEquals(2, characters.size());
        assertTrue(characters.contains(warrior));
        assertTrue(characters.contains(wizard));
    }
    
    @Test
    void testClear() {
        teamManager.addTeam("Team1");
        teamManager.addTeam("Team2");
        
        assertEquals(2, teamManager.getTeams().size());
        
        teamManager.clear();
        
        assertEquals(0, teamManager.getTeams().size());
    }
    
    @Test
    void testCopyTeam() {
        Team originalTeam = teamManager.addTeam("OriginalTeam");
        teamManager.addCharacterToTeam(warrior, originalTeam);
        teamManager.addCharacterToTeam(wizard, originalTeam);
        
        Team copiedTeam = teamManager.copyTeam("CopiedTeam", originalTeam);
        
        assertNotNull(copiedTeam);
        assertEquals("CopiedTeam", copiedTeam.getName());
        assertEquals(originalTeam.size(), copiedTeam.size());
        assertTrue(copiedTeam.containsPlayer(warrior));
        assertTrue(copiedTeam.containsPlayer(wizard));
        
        // Verify that the copied team is added to the manager
        assertTrue(teamManager.containsTeam(copiedTeam));
        assertEquals(2, teamManager.getTeams().size());
    }
}
