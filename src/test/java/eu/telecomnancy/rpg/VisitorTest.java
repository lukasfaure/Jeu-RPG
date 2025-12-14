package eu.telecomnancy.rpg;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import eu.telecomnancy.rpg.domain.Priest;
import eu.telecomnancy.rpg.domain.Warrior;
import eu.telecomnancy.rpg.domain.Wizard;
import eu.telecomnancy.rpg.domain.team.Team;
import eu.telecomnancy.rpg.patterns.visitor.BuffVisitor;
import eu.telecomnancy.rpg.patterns.visitor.CharacterVisitor;
import eu.telecomnancy.rpg.patterns.visitor.DamageVisitor;
import eu.telecomnancy.rpg.patterns.visitor.DebuffVisitor;
import eu.telecomnancy.rpg.patterns.visitor.HealVisitor;

public class VisitorTest {

    @Test
    void buffVisitor_increasesMainStats() {
        Warrior w = new Warrior("Conan");
        Wizard z = new Wizard("Gandalf");
        Priest p = new Priest("Anduin");

        int s0 = w.getStrength();
        int i0 = z.getIntelligence();
        int wis0 = p.getWisdom();

        CharacterVisitor buff = new BuffVisitor();
        w.accept(buff);
        z.accept(buff);
        p.accept(buff);

        assertTrue(w.getStrength() > s0);
        assertTrue(z.getIntelligence() > i0);
        assertTrue(p.getWisdom() > wis0);
    }

    @Test
    void debuffVisitor_decreasesMainStats() {
        Warrior w = new Warrior("Conan");
        Wizard z = new Wizard("Gandalf");
        Priest p = new Priest("Anduin");

        int s0 = w.getStrength();
        int i0 = z.getIntelligence();
        int wis0 = p.getWisdom();

        CharacterVisitor debuff = new DebuffVisitor();
        w.accept(debuff);
        z.accept(debuff);
        p.accept(debuff);

        assertTrue(w.getStrength() < s0);
        assertTrue(z.getIntelligence() < i0);
        assertTrue(p.getWisdom() < wis0);
    }

    @Test
    void damageVisitor_reducesHealth() {
        int rawDamage = 10;

        Warrior w = new Warrior("Conan");
        int wHp0 = w.getHealth();
        w.accept(new DamageVisitor(rawDamage));
        int expectedWarriorDamage = Math.max(1, rawDamage - (w.getLevel() * 2));
        assertEquals(wHp0 - expectedWarriorDamage, w.getHealth(), "Warrior damage should follow its base reduction rule");

        Wizard z = new Wizard("Gandalf");
        int zHp0 = z.getHealth();
        z.accept(new DamageVisitor(rawDamage));
        int expectedWizardDamage = rawDamage + (rawDamage / 5);
        assertEquals(zHp0 - expectedWizardDamage, z.getHealth(), "Wizard damage should follow its base vulnerability rule");

        Priest p = new Priest("Anduin");
        int pHp0 = p.getHealth();
        p.accept(new DamageVisitor(rawDamage));
        int expectedPriestDamage = Math.max(1, rawDamage - p.getLevel());
        assertEquals(pHp0 - expectedPriestDamage, p.getHealth(), "Priest damage should follow its base resilience rule");
    }

    @Test
    void healVisitor_increasesHealth_butNotAboveMax() {
        Warrior w = new Warrior("Conan");

        // on le blesse
        w.applyDamage(30);
        int hpAfterDamage = w.getHealth();
        assertTrue(hpAfterDamage < w.getMaxHealth());

        // on le heal
        CharacterVisitor heal = new HealVisitor(50);
        w.accept(heal);

        assertTrue(w.getHealth() > hpAfterDamage);
        assertTrue(w.getHealth() <= w.getMaxHealth());
    }

    @Test
    void applyVisitor_onTeam_appliesToAllMembers() {
        Team team = new Team("T");
        Warrior w = new Warrior("Conan");
        Wizard z = new Wizard("Gandalf");
        team.addPlayer(w);
        team.addPlayer(z);

        int s0 = w.getStrength();
        int i0 = z.getIntelligence();

        team.applyVisitor(new BuffVisitor());

        assertTrue(w.getStrength() > s0);
        assertTrue(z.getIntelligence() > i0);
    }
}