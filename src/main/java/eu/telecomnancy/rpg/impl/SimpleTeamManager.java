package eu.telecomnancy.rpg.impl;

import eu.telecomnancy.rpg.GameCharacter;
import eu.telecomnancy.rpg.GameConfiguration;
import eu.telecomnancy.rpg.Team;
import eu.telecomnancy.rpg.TeamManager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Implémentation simple du gestionnaire d'équipes.
 */
public class SimpleTeamManager implements TeamManager {
    
    private Map<String, Team> teams;
    
    public SimpleTeamManager() {
        teams = new HashMap<>();
    }
    
@Override
     public Team addTeam(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Team name cannot be null or empty");
        }
        if (teams.containsKey(name)) {
            throw new IllegalArgumentException("Team with name '" + name + "' already exists");
        }
         Team team = new Team(name);
         teams.put(name, team);
         return team;
     }
    
    @Override
    public void removeTeam(Team team) {
        teams.remove(team.getName());
    }
    
    @Override
    public void addCharacterToTeam(GameCharacter character, Team team) {
        // Vérifier si l'équipe a atteint sa taille maximale selon la configuration
        GameConfiguration config = GameConfiguration.getInstance();
        int maxTeamSize = config.getMaxTeamSize();
        
        if (team.size() >= maxTeamSize) {
            throw new IllegalStateException("Cannot add character to team '" + team.getName() + 
                    "'. Maximum team size (" + maxTeamSize + ") reached.");
        }
        
        team.addPlayer(character);
    }
    
    @Override
    public void removeCharacterFromTeam(GameCharacter character, Team team) {
        team.removePlayer(character);
    }
    
    @Override
    public GameCharacter getCharacter(Team team, String name) {
        return team.getPlayer(name);
    }
    
    @Override
    public Collection<GameCharacter> getCharactersInTeam(Team team) {
        return team.getPlayers();
    }
    
    @Override
    public Collection<Team> getTeams() {
        return teams.values();
    }
    
    @Override
    public void clear() {
        teams.clear();
    }
    
    @Override
    public boolean containsTeam(Team team) {
        return teams.containsValue(team);
    }
    
    @Override
    public Team copyTeam(String name, Team team) {
        Team newTeam = new Team(name);
        for (GameCharacter character : team.getPlayers()) {
            newTeam.addPlayer(character);
        }
        teams.put(name, newTeam);
        return newTeam;
    }
    
    @Override
    public void resetTeams() {
        // Parcourir toutes les équipes et appeler leur méthode reset()
        System.out.println("resetTeams");
        for (Team team : teams.values()) {
            team.reset();
        }
    }
}
