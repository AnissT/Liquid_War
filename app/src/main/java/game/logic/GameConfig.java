package game.logic;

import game.model.TeamColor;

import java.util.List;
import java.util.Objects;

public record GameConfig (int width, int height, String mapId, int particlesPerPlayer, long randomSeed, boolean localMultiplayer, boolean soundEnabled, List<PlayerConfig> players) {
    public GameConfig {
        if(width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width/height doivent être > 0");
        }
        if(particlesPerPlayer <= 0) {
            throw new IllegalArgumentException("particlesPerPlayer doit être > 0");
        }
        Objects.requireNonNull(players, "players");
        if(players.isEmpty()) {
            throw new IllegalArgumentException("Aucun joueur séléctionné");
        }
        if(players.size() > 4) {
            throw new IllegalArgumentException("Nombre maximal de joueurs accepté : 4");
        }
    }
    public record PlayerConfig (TeamColor color, PlayerKind kind, Difficulty difficulty, ControlScheme controlscheme) {
        public PlayerConfig {
            Objects.requireNonNull(color, "color");
            Objects.requireNonNull(kind, "kind");
            Objects.requireNonNull(difficulty, "difficulty");
            Objects.requireNonNull(controlscheme, "controlscheme");
        }
    }
    
    public enum PlayerKind {
        HUMAN,
        AI
    }

    public enum Difficulty {
        EASY,
        MEDIUM,
        HARD
    }

    public enum ControlScheme {
        MOUSE,
        KEYS
    }
}
