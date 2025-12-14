package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.app.GameController;
import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.facade.CombatManager;

/**
 * Tests d'intégration simples :
 * - les actions passent par la façade CombatManager (Command côté modèle)
 * - règle : 1 action par personnage par tour (gérée par SimpleCombatManager)
 */
public class GameControllerCommandIntegrationTest {

    @Test
    void combatTeam_runsUntilOneTeamIsDefeated() {
        GameController controller = new GameController();
        CombatManager cm = controller.getCombatManager();

        Team t1 = new Team("Blue");
        Team t2 = new Team("Red");

        Warrior w1 = new Warrior("Conan");
        Warrior w2 = new Warrior("Conan2");

        // HP max (combat stable)
        w1.setHealth(w1.getMaxHealth());
        w2.setHealth(w2.getMaxHealth());

        t1.addPlayer(w1);
        t2.addPlayer(w2);

        int hpBefore = w1.getHealth() + w2.getHealth();

        cm.startCombat(t1, t2);

        // On simule un combat côté test en jouant les actions du joueur.
        // Le manager applique la règle "1 action par perso" et déclenche le tour IA.
        int safety = 200; // évite boucle infinie en cas de bug
        while (cm.isCombatInProgress() && safety-- > 0) {
            // Tour joueur : chaque héros vivant attaque une cible vivante
            for (GameCharacter attacker : t1.getLivingPlayers()) {
                GameCharacter target = t2.getLivingPlayers().stream().findFirst().orElse(null);
                if (target == null) break;
                cm.playerAttack(attacker, target);
                if (!cm.isCombatInProgress()) break;
            }

            // Si pour une raison quelconque le tour IA n'a pas été déclenché automatiquement,
            // on force la fin du tour joueur.
            if (cm.isCombatInProgress() && cm.getActiveTeam() == t1) {
                cm.endPlayerTurn();
            }
        }

        assertTrue(safety > 0, "Combat loop safety triggered (possible infinite loop)");

        // À la fin : une équipe doit être éliminée
        assertTrue(!t1.hasLivingCharacters() || !t2.hasLivingCharacters());

        int hpAfter = w1.getHealth() + w2.getHealth();
        assertTrue(hpAfter < hpBefore, "At least some damage should have been applied during the fight");
    }

    @Test
    void buffTeam_usesCommand_andIncreasesStats() {
        GameController controller = new GameController();
        CombatManager cm = controller.getCombatManager();

        Team t1 = new Team("Blue");
        Team t2 = new Team("Red");

        Warrior caster = new Warrior("Conan");
        Warrior enemy = new Warrior("Enemy");

        t1.addPlayer(caster);
        t2.addPlayer(enemy);

        int s0 = caster.getStrength();

        cm.startCombat(t1, t2);

        // Buff = action du joueur (1 action par perso)
        boolean ok = cm.playerBuffTeam(caster);
        assertTrue(ok, "Buff should be accepted as a valid player action");

        assertTrue(caster.getStrength() > s0);
    }

    @Test
    void healTeam_usesCommand_andHealsAllPlayers_notAboveMax() {
        GameController controller = new GameController();
        CombatManager cm = controller.getCombatManager();

        Team t1 = new Team("Blue");
        Team t2 = new Team("Red");

        Warrior caster = new Warrior("Conan");
        Wizard z = new Wizard("Gandalf");
        Warrior enemy = new Warrior("Enemy");

        t1.addPlayer(caster);
        t1.addPlayer(z);
        t2.addPlayer(enemy);

        // On blesse
        caster.setHealth(10);
        z.setHealth(5);

        cm.startCombat(t1, t2);

        boolean ok = cm.playerHealTeam(caster, 999);
        assertTrue(ok, "Heal should be accepted as a valid player action");

        assertEquals(caster.getMaxHealth(), caster.getHealth());
        assertEquals(z.getMaxHealth(), z.getHealth());
    }
}