package eu.telecomnancy.rpg;

// The following interface describes the functions of a combat manager facade
// The combat manager helps to manage the combat between two teams, to
// start a combat, to stop a combat. It is a turn by turn combat. At each turn
// 
public interface CombatManager {  
    void startCombat(Team team1, Team team2);
    void stopCombat();
    boolean isCombatInProgress();
    void nextTurn();
    Team getWinner();
    Team getLoser();
    Team getTeam1();
    Team getTeam2();
    // give order to members of the team
    // order implements the command pattern
    // order include attack, defend, heal
    // order can also include  strategy change like defensive, aggressive, neutral  
    void executeTurn(Team team1, Team team2);
}
