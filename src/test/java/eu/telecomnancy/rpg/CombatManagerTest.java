package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.CombatManager;
import eu.telecomnancy.rpg.impl.SimpleCombatManager;
import eu.telecomnancy.rpg.impl.SimpleCombatManager.CombatListener;

class CombatManagerTest {
    private CombatManager combatManager;
    private Team team1;
    private Team team2;
    private Warrior warrior1;
    private Wizard wizard1;
    private Warrior warrior2;
    private Wizard wizard2;
    private List<String> combatEvents;
    
    @BeforeEach
    void setUp() {
        combatManager = new SimpleCombatManager();
        
        // Créer les équipes
        team1 = new Team("Team1");
        team2 = new Team("Team2");
        
        // Créer les personnages
        warrior1 = new Warrior("Warrior1");
        wizard1 = new Wizard("Wizard1");
        warrior2 = new Warrior("Warrior2");
        wizard2 = new Wizard("Wizard2");
        
        // Ajouter les personnages aux équipes
        team1.addPlayer(warrior1);
        team1.addPlayer(wizard1);
        team2.addPlayer(warrior2);
        team2.addPlayer(wizard2);
        
        // Configurer un écouteur pour les événements de combat
        combatEvents = new ArrayList<>();
        ((SimpleCombatManager) combatManager).addCombatListener(new CombatListener() {
            @Override
            public void onCombatEvent(String message) {
                combatEvents.add(message);
            }
        });
    }
    
    @Test
    void testStartCombat() {
        combatManager.startCombat(team1, team2);
        
        assertTrue(combatManager.isCombatInProgress());
        assertSame(team1, combatManager.getTeam1());
        assertSame(team2, combatManager.getTeam2());
        assertSame(null, combatManager.getWinner());
        assertSame(null, combatManager.getLoser());
        
        // Vérifier que l'événement de début de combat a été émis
        assertTrue(combatEvents.size() > 0);
        assertTrue(combatEvents.get(0).contains("Combat started"));
    }
    
    @Test
    void testStopCombat() {
        combatManager.startCombat(team1, team2);
        assertTrue(combatManager.isCombatInProgress());
        
        combatManager.stopCombat();
        
        assertFalse(combatManager.isCombatInProgress());
        
        // Vérifier que l'événement de fin de combat a été émis
        assertTrue(combatEvents.size() > 1);
        assertTrue(combatEvents.get(combatEvents.size() - 1).contains("Combat stopped"));
    }
    
    @Test
    void testExecuteTurn() {
        // Enregistrer la santé initiale
        int initialHealthWarrior2 = warrior2.getHealth();
        int initialHealthWizard2 = wizard2.getHealth();
        
        // Effacer les événements précédents
        combatEvents.clear();
        
        // Exécuter un tour de l'équipe 1 contre l'équipe 2
        combatManager.startCombat(team1, team2);
        combatManager.executeTurn(team1, team2);
        
        // Vérifier que des dégâts ont été infligés à l'équipe 2
        boolean damageDealt = (warrior2.getHealth() < initialHealthWarrior2) || 
                             (wizard2.getHealth() < initialHealthWizard2);
        
        assertTrue(damageDealt, "Des dégâts devraient être infligés lors d'un tour de combat");
        
        // Vérifier que des événements de combat ont été émis
        assertTrue(combatEvents.size() > 0, "Au moins un événement de combat devrait être émis");
        boolean attackEventFound = false;
        for (String event : combatEvents) {
            if (event.contains("attacking") || event.contains("damage") || event.contains("deals")) {
                attackEventFound = true;
                break;
            }
        }
        assertTrue(attackEventFound, "Un événement d'attaque devrait être émis");
    }
    
    @Test
    void testCombatEndWhenTeamDefeated() {
        // Configurer les personnages avec peu de santé pour accélérer le test
        warrior2.setHealth(1);
        wizard2.setHealth(1);
        
        // Effacer les événements précédents
        combatEvents.clear();
        
        combatManager.startCombat(team1, team2);
        
        // Le joueur doit effectuer des actions : ici, on attaque les deux cibles à 1 HP.
        combatManager.playerAttack(warrior1, warrior2);
        combatManager.playerAttack(wizard1, wizard2);

        // Si le tour IA n'a pas été déclenché automatiquement, on force la fin du tour joueur.
        if (combatManager.isCombatInProgress() && combatManager.getActiveTeam() == team1) {
            combatManager.endPlayerTurn();
        }

        // Vérifier que le combat est terminé
        assertFalse(combatManager.isCombatInProgress(), "Le combat devrait être terminé après la défaite d'une équipe");
        assertSame(team1, combatManager.getWinner(), "L'équipe 1 devrait être déclarée gagnante");
        assertSame(team2, combatManager.getLoser(), "L'équipe 2 devrait être déclarée perdante");
        
        // Vérifier que l'événement de fin de combat a été émis
        boolean combatEndEventFound = false;
        for (String event : combatEvents) {
            if ((event.contains("wins") || event.contains("win")) && 
                (event.contains("Combat ended") || event.contains("wins the combat"))) {
                combatEndEventFound = true;
                break;
            }
        }
        assertTrue(combatEndEventFound, "Un événement de fin de combat avec un gagnant devrait être émis");
    }
    
    @Test
    void testNextTurn() {
        combatManager.startCombat(team1, team2);

        // Enregistrer la santé initiale
        int initialHealthWarrior1 = warrior1.getHealth();
        int initialHealthWizard1 = wizard1.getHealth();
        int initialHealthWarrior2 = warrior2.getHealth();
        int initialHealthWizard2 = wizard2.getHealth();

        // Action du joueur : une attaque ciblée
        combatManager.playerAttack(warrior1, warrior2);

        // Fin du tour joueur -> déclenche le tour IA
        combatManager.nextTurn();

        // Vérifier que des dégâts ont potentiellement été infligés aux deux équipes
        boolean team1Damaged = (warrior1.getHealth() < initialHealthWarrior1) ||
                               (wizard1.getHealth() < initialHealthWizard1);
        boolean team2Damaged = (warrior2.getHealth() < initialHealthWarrior2) ||
                               (wizard2.getHealth() < initialHealthWizard2);

        assertTrue(team1Damaged || team2Damaged, "Au moins une équipe devrait subir des dégâts sur un round");

        // Vérifier que des événements de combat ont été émis
        assertTrue(combatEvents.size() > 0);
    }
    
    @Test
    void testCombatUntilVictory() {
        combatManager.startCombat(team1, team2);
        
        // Simuler un combat jusqu'à la victoire
        // Pour accélérer le test, on réduit la santé d'une équipe
        warrior2.setHealth(1);
        wizard2.setHealth(1);
        
        // Le joueur doit effectuer des actions : on attaque les deux cibles à 1 HP.
        combatManager.playerAttack(warrior1, warrior2);
        combatManager.playerAttack(wizard1, wizard2);

        if (combatManager.isCombatInProgress() && combatManager.getActiveTeam() == team1) {
            combatManager.endPlayerTurn();
        }
        
        // Vérifier que le combat est terminé
        assertFalse(combatManager.isCombatInProgress());
        assertSame(team1, combatManager.getWinner());
        assertSame(team2, combatManager.getLoser());
        
        // Vérifier que des événements de fin de combat ont été émis
        assertTrue(combatEvents.stream().anyMatch(event -> event.contains("wins")));
    }
    
    @Test
    void testNoActionWhenCombatNotInProgress() {
        // Essayer d'exécuter un tour sans avoir démarré de combat
        combatEvents.clear();
        combatManager.nextTurn();

        // Aucun combat -> pas de crash, et pas d'état modifié
        assertFalse(combatManager.isCombatInProgress());
        // Selon l'implémentation, aucun événement n'est forcément émis hors combat
        // (on accepte donc 0 événement)
        assertTrue(combatEvents.isEmpty());
    }
}
