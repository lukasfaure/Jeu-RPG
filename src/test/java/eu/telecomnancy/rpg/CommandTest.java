package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.patterns.command.AttackCommand;
import eu.telecomnancy.rpg.patterns.command.BuffTeamCommand;
import eu.telecomnancy.rpg.patterns.command.Command;
import eu.telecomnancy.rpg.patterns.command.GameInvoker;
import eu.telecomnancy.rpg.patterns.command.HealCommand;

public class CommandTest {

    @Test
    void attackCommand_reducesTargetHealth_deterministic() {
        Warrior attacker = new Warrior("Conan");
        Wizard target = new Wizard("Gandalf");

        target.setHealth(target.getMaxHealth());
        int hp0 = target.getHealth();

        // forcedDamage => test stable (pas dépendant du Random)
        Command attack = new AttackCommand(attacker, target, 30);
        attack.execute();

        assertTrue(target.getHealth() < hp0);
    }

    @Test
    void invoker_executesCommandsInSequence() {
        GameInvoker invoker = new GameInvoker();

        Warrior attacker = new Warrior("Conan");
        Wizard target = new Wizard("Gandalf");
        target.setHealth(target.getMaxHealth());
        int hp0 = target.getHealth();

        invoker.add(new AttackCommand(attacker, target, 20));
        invoker.add(new AttackCommand(attacker, target, 20));
        invoker.executeAll();

        assertTrue(target.getHealth() < hp0);
        assertEquals(0, invoker.queuedCount());
        assertEquals(2, invoker.historyCount());
    }

    @Test
    void undoLast_restoresPreviousState_forAttack() {
        GameInvoker invoker = new GameInvoker();

        Warrior attacker = new Warrior("Conan");
        Wizard target = new Wizard("Gandalf");
        target.setHealth(target.getMaxHealth());
        int hp0 = target.getHealth();

        invoker.add(new AttackCommand(attacker, target, 25));
        invoker.executeAll();
        assertTrue(target.getHealth() < hp0);

        invoker.undoLast();
        assertEquals(hp0, target.getHealth());
    }

    @Test
    void healCommand_increasesHealth_butNotAboveMax() {
        Warrior w = new Warrior("Conan");
        w.setHealth(10);

        Command heal = new HealCommand(w, 999);
        heal.execute();

        assertEquals(w.getMaxHealth(), w.getHealth());
    }

    @Test
    void buffTeamCommand_buffsAndUndoRestoresStats() {
        Team team = new Team("Blue");
        Warrior w = new Warrior("Conan");
        Wizard z = new Wizard("Gandalf");
        team.addPlayer(w);
        team.addPlayer(z);

        int s0 = w.getStrength();
        int i0 = z.getIntelligence();

        BuffTeamCommand buff = new BuffTeamCommand(team);
        buff.execute();

        assertTrue(w.getStrength() > s0);
        assertTrue(z.getIntelligence() > i0);

        buff.undo();
        assertEquals(s0, w.getStrength());
        assertEquals(i0, z.getIntelligence());
    }
}