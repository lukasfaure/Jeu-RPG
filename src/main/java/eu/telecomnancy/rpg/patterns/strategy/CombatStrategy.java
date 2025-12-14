package eu.telecomnancy.rpg.patterns.strategy;

public interface CombatStrategy {
    int modifyAttack(int attack_value);
    int modifyIncomingDamage( int incoming_damage);
}
