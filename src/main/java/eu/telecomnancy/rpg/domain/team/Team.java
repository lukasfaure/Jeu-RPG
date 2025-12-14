package eu.telecomnancy.rpg.domain.team;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import eu.telecomnancy.rpg.domain.GameCharacter;
import eu.telecomnancy.rpg.patterns.visitor.CharacterVisitor;

public class Team implements Cloneable {

    private final String name;

    private final List<GameCharacter> players;

    @Override
    public Team clone() {
        Team cloneTeam = new Team(this.name);
        for (GameCharacter p : this.players) {
            cloneTeam.addPlayer(p.copy());
        }
        return cloneTeam;
    }
    
    public Team(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name cannot be null or blank");
        }
        this.name = name;
        this.players = new ArrayList<>();
    }

    public String getName() {
        return name;
    }
    
    public Collection<GameCharacter> getPlayers() {
        return Collections.unmodifiableList(players);
    }
    public void addPlayer(GameCharacter player) {
        if (player == null) {
            throw new IllegalArgumentException("player cannot be null");
        }
        players.add(player);
    }

    public void removePlayer(GameCharacter player) {
        if (player == null) {
            throw new IllegalArgumentException("player cannot be null");
        }
        players.remove(player);
    }

    public void removePlayer(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name cannot be null or blank");
        }
        for (Iterator<GameCharacter> it = players.iterator(); it.hasNext(); ) {
            GameCharacter player = it.next();
            if (name.equals(player.getName())) {
                it.remove();
                return;
            }
        }
    }

    public GameCharacter getPlayer(String name) {
        for (GameCharacter player : players) {
            if (player.getName().equals(name)) {
                return player;
            }
        }
        return null;
    }

    public boolean containsPlayer(String name) {
        for (GameCharacter player : players) {
            if (player.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    public boolean containsPlayer(GameCharacter player) {
        return players.contains(player);
    }

    public int size() {
        return players.size();
    }
    
    /**
     * Réinitialise tous les personnages de l'équipe en appelant leur méthode reset().
     * Cela restaure notamment leurs points de vie à leur valeur maximale.
     */
    public void reset() {
        for (GameCharacter player : players) {
            player.reset();
        }
    }
    
    /**
     * Vérifie si l'équipe a au moins un personnage vivant.
     * 
     * @return true si au moins un personnage est vivant, false si tous sont morts
     */
    public boolean hasLivingCharacters() {
        for (GameCharacter player : players) {
            if (!player.isDead()) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Retourne la liste des personnages vivants de l'équipe.
     * 
     * @return une collection de personnages vivants
     */
    public Collection<GameCharacter> getLivingPlayers() {
        Collection<GameCharacter> livingPlayers = new ArrayList<>();
        for (GameCharacter player : players) {
            if (!player.isDead()) {
                livingPlayers.add(player);
            }
        }
        return livingPlayers;
    }
    
    public void applyVisitor(CharacterVisitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("visitor cannot be null");
        }
        for (GameCharacter player : players) {
            player.accept(visitor);
        }
    }
}
