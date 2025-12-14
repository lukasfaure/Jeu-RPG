package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.patterns.visitor.DamageVisitor;
import eu.telecomnancy.rpg.patterns.visitor.HealVisitor;

public class VisitorHealDamageTest {

    @Test
    void damageVisitor_reducesHealth() {
        int rawDamage = 10;

        Warrior w = new Warrior("Conan");
        int wHp0 = w.getHealth();
        w.accept(new DamageVisitor(rawDamage));
        int expectedWarriorDamage = Math.max(1, rawDamage - (w.getLevel() * 2));
        assertEquals(wHp0 - expectedWarriorDamage, w.getHealth());

        Wizard z = new Wizard("Gandalf");
        int zHp0 = z.getHealth();
        z.accept(new DamageVisitor(rawDamage));
        int expectedWizardDamage = rawDamage + (rawDamage / 5);
        assertEquals(zHp0 - expectedWizardDamage, z.getHealth());

        Priest p = new Priest("Anduin");
        int pHp0 = p.getHealth();
        p.accept(new DamageVisitor(rawDamage));
        int expectedPriestDamage = Math.max(1, rawDamage - p.getLevel());
        assertEquals(pHp0 - expectedPriestDamage, p.getHealth());
    }

    @Test
    void healVisitor_increasesHealth_butNotAboveMax() {
        Warrior w = new Warrior("Conan");

        // On blesse le perso
        w.applyDamage(30);
        int hpAfterDamage = w.getHealth();
        assertTrue(hpAfterDamage < w.getMaxHealth());

        // On soigne
        w.accept(new HealVisitor(50));

        assertTrue(w.getHealth() > hpAfterDamage);
        assertTrue(w.getHealth() <= w.getMaxHealth());
        assertEquals(w.getMaxHealth(), w.getHealth(), "Le heal ne doit pas dépasser la vie max si on soigne trop");
    }

    @Test
    void damageVisitor_appliesToAllPlayersInTeam() {
        Team team = new Team("Team");
        Warrior w = new Warrior("Conan");
        Wizard z = new Wizard("Gandalf");

        team.addPlayer(w);
        team.addPlayer(z);

        int wHp0 = w.getHealth();
        int zHp0 = z.getHealth();

        team.applyVisitor(new DamageVisitor(12));

        int expectedWarriorDamage = Math.max(1, 12 - (w.getLevel() * 2));
        int expectedWizardDamage = 12 + (12 / 5);

        assertEquals(wHp0 - expectedWarriorDamage, w.getHealth());
        assertEquals(zHp0 - expectedWizardDamage, z.getHealth());
    }

    @Test
    void healVisitor_appliesToAllPlayersInTeam() {
        Team team = new Team("Team");
        Warrior w = new Warrior("Conan");
        Wizard z = new Wizard("Gandalf");

        team.addPlayer(w);
        team.addPlayer(z);

        // On blesse tout le monde
        w.applyDamage(20);
        z.applyDamage(20);

        int wHpAfter = w.getHealth();
        int zHpAfter = z.getHealth();

        team.applyVisitor(new HealVisitor(10));

        assertEquals(wHpAfter + 10, w.getHealth());
        assertEquals(zHpAfter + 10, z.getHealth());
    }
}