package eu.telecomnancy.rpg.patterns.strategy;

public class DefensiveStrategy implements CombatStrategy {

    @Override
    public int modifyAttack(int attackValue) {
        return (int) (attackValue * 0.7);
    }

    @Override
    public int modifyIncomingDamage(int incomingDamage) {
        return (int) (incomingDamage * 0.6);
    }
}