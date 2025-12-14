package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.TeamManager;
import eu.telecomnancy.rpg.impl.SimpleTeamManager;
import eu.telecomnancy.rpg.patterns.observer.CharacterObserver;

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
    void test_team_sans_nom() {
        assertThrows(IllegalArgumentException.class, () -> {
            teamManager.addTeam(null);
        });
    }
    
    @Test
    void test_team_nom_vide() {
        assertThrows(IllegalArgumentException.class, () -> {
            teamManager.addTeam("");
        });
    }
    
    @Test
    void test_ajout_nom_identique() {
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
        // Deep copy expected: same "content" (name/type), but different object instances
        GameCharacter copiedWarrior = copiedTeam.getPlayer(warrior.getName());
        GameCharacter copiedWizard = copiedTeam.getPlayer(wizard.getName());

        assertNotNull(copiedWarrior);
        assertNotNull(copiedWizard);

        assertEquals(warrior.getClass(), copiedWarrior.getClass());
        assertEquals(wizard.getClass(), copiedWizard.getClass());

        assertNotSame(warrior, copiedWarrior);
        assertNotSame(wizard, copiedWizard);
        
        
        assertTrue(teamManager.containsTeam(copiedTeam));
        assertEquals(2, teamManager.getTeams().size());
    }
    
    // Classe interne pour enregistrer les notifications (observer de test)
    private static class RecordingObserver implements CharacterObserver {
        int deathCount = 0;
        int levelUpCount = 0;

        @Override
        public void onDeath(GameCharacter character) {
            deathCount++;
        }

        @Override
        public void onLevelUp(GameCharacter character, int oldLevel, int newLevel) {
            levelUpCount++;
        }
    }

    @Test
    void testGlobalObserverAppliedToExistingCharacters() {
        // Test que l'observer global est bien appliqué aux personnages déjà présents dans l'équipe
        Team team = teamManager.addTeam("TeamWithWarrior");
        teamManager.addCharacterToTeam(warrior, team);

        RecordingObserver observer = new RecordingObserver();
        ((SimpleTeamManager) teamManager).addGlobalObserver(observer); // Ajout après ajout du personnage

        warrior.setHealth(1);
        warrior.applyDamage(999); // Tue le guerrier

        assertEquals(1, observer.deathCount, "L'observer doit être notifié d'une mort");
    }

    @Test
    void testGlobalObserverAppliedWhenAddingCharacterToTeam() {
        // Test : si un observer global est enregistré avant, il doit être branché automatiquement
        ((SimpleTeamManager) teamManager).addGlobalObserver(new RecordingObserver());

        Team team = teamManager.addTeam("TeamAutoAttach");
        Warrior w = new Warrior("AutoWarrior");
        teamManager.addCharacterToTeam(w, team);

        RecordingObserver observer = new RecordingObserver();
        // On remplace l'observer global précédent pour avoir un compteur propre
        // (on l'ajoute aussi : le manager doit le propager aux persos déjà présents)
        ((SimpleTeamManager) teamManager).addGlobalObserver(observer);

        w.setHealth(1);
        w.applyDamage(999);

        assertEquals(1, observer.deathCount,
                "L'observer global doit être branché automatiquement lors de l'ajout d'un perso");
    }

    @Test
    void testCopyTeamClonesAreObserved() {
        // Test : les clones créés via copyTeam doivent aussi recevoir les observers globaux
        RecordingObserver observer = new RecordingObserver();
        ((SimpleTeamManager) teamManager).addGlobalObserver(observer);

        Team original = teamManager.addTeam("OriginalForObserver");
        Warrior originalWarrior = new Warrior("CloneMe");
        teamManager.addCharacterToTeam(originalWarrior, original);

        Team cloned = teamManager.copyTeam("ClonedForObserver", original);
        GameCharacter clonedWarrior = cloned.getPlayer("CloneMe");
        assertNotNull(clonedWarrior);

        clonedWarrior.setHealth(1);
        clonedWarrior.applyDamage(999);

        assertEquals(1, observer.deathCount,
                "Les personnages clonés doivent aussi notifier les observers globaux");
    }

    @Test
    void testRemoveTeamDetachesGlobalObservers() {
        // Test que la suppression d'une équipe détache les observers globaux des personnages
        Team team = teamManager.addTeam("TeamToRemove");
        teamManager.addCharacterToTeam(warrior, team);

        RecordingObserver observer = new RecordingObserver();
        ((SimpleTeamManager) teamManager).addGlobalObserver(observer);

        teamManager.removeTeam(team); // Suppression de l'équipe

        warrior.setHealth(1);
        warrior.applyDamage(999); // Tue le guerrier

        assertEquals(0, observer.deathCount, "L'observer ne doit pas être notifié après suppression de l'équipe");
    }

    @Test
    void testClearDetachesGlobalObservers() {
        // Test que clear détache les observers globaux des personnages
        Team team = teamManager.addTeam("TeamToClear");
        teamManager.addCharacterToTeam(warrior, team);

        RecordingObserver observer = new RecordingObserver();
        ((SimpleTeamManager) teamManager).addGlobalObserver(observer);

        teamManager.clear(); // Vide toutes les équipes

        warrior.setHealth(1);
        warrior.applyDamage(999); // Tue le guerrier

        assertEquals(0, observer.deathCount, "L'observer ne doit pas être notifié après clear");
    }
}
