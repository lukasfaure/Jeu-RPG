package eu.telecomnancy.rpg.patterns.strategy;

public class NeutralStrategy implements CombatStrategy {

    @Override
    public int modifyAttack(int attackValue) {
        return attackValue;
    }

    @Override
    public int modifyIncomingDamage(int incomingDamage) {
        return incomingDamage;
    }
}