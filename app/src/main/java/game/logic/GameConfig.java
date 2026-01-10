package game.logic;

import game.model.TeamColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Configuration immuable d'une partie.
 * <p>
 * Cette configuration est construite à partir des choix de l'utilisateur dans les menus
 * (taille de carte, nombre de joueurs, types de joueurs, difficultés, contrôles, etc.).
 * Elle sert ensuite à instancier l'état du jeu via {@code GameFactory}.
 * </p>
 *
 * @param width             largeur de la carte (en tuiles)
 * @param height            hauteur de la carte (en tuiles)
 * @param mapId             identifiant de la carte (ex: nom de preset). Peut être utilisé plus tard pour charger une carte depuis des ressources.
 * @param particlesPerPlayer nombre de particules à créer par joueur au démarrage
 * @param randomSeed        graine utilisée pour rendre la génération / le placement déterministe si besoin
 * @param localMultiplayer  {@code true} si plusieurs joueurs humains jouent sur la même machine
 * @param soundEnabled      {@code true} si le son est activé (option UI)
 * @param players           configuration des joueurs (entre 1 et 4)
 */
public record GameConfig (int width, int height, String mapId, int particlesPerPlayer, long randomSeed, boolean localMultiplayer, boolean soundEnabled, List<PlayerConfig> players) {
    /**
     * Constructeur canonique avec validation des invariants de configuration.
     *
     * @throws IllegalArgumentException si {@code width <= 0} ou {@code height <= 0},
     *                                  si {@code particlesPerPlayer <= 0},
     *                                  si la liste des joueurs est vide ou contient plus de 4 joueurs
     * @throws NullPointerException     si {@code players} est {@code null}
     */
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

    /**
     * Configuration immuable d'un joueur.
     *
     * @param color         couleur/équipe du joueur
     * @param kind          type de joueur (humain ou IA)
     * @param difficulty    difficulté (notamment utilisée pour le comportement des IA)
     * @param controlScheme schéma de contrôle (souris/clavier). Utilisé uniquement si {@code kind == HUMAN}.
     */
    public record PlayerConfig (TeamColor color, PlayerKind kind, Difficulty difficulty, ControlScheme controlScheme) {
        /**
         * Constructeur canonique avec validation des champs.
         *
         * @throws NullPointerException si un des champs est {@code null}
         */
        public PlayerConfig {
            Objects.requireNonNull(color, "color");
            Objects.requireNonNull(kind, "kind");
            Objects.requireNonNull(difficulty, "difficulty");
            Objects.requireNonNull(controlScheme, "controlScheme");
        }

        public static PlayerConfig human(TeamColor color, ControlScheme scheme) {
            return new PlayerConfig(color, PlayerKind.HUMAN, Difficulty.EASY, scheme);
        }

        public static PlayerConfig ai(TeamColor color, Difficulty difficulty) {
            return new PlayerConfig(color, PlayerKind.AI, difficulty, ControlScheme.MOUSE);
        }
    }
    
    /** Type de joueur : humain ou contrôlé par une IA. */
    public enum PlayerKind {
        /** Joueur humain (entrées clavier/souris). */ HUMAN,
        /** Joueur contrôlé par une IA. */ AI
    }

    /**
     * Niveau de difficulté.
     * <p>
     * Utilisé principalement pour sélectionner le comportement des IA.
     * </p>
     */
    public enum Difficulty {
        /** IA simple : cible fixe / comportement très basique. */ EASY,
        /** IA moyenne : déplacements aléatoires / comportements simples. */ MEDIUM,
        /** IA plus avancée (si implémentée). */ HARD
    }

    /** Schéma de contrôle pour un joueur humain. */
    public enum ControlScheme {
        /** Contrôle via la souris (cible suit la position du curseur). */ MOUSE,
        /** Contrôle via le clavier (déplacement discret de la cible). */ KEYS
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private int width = 80;
        private int height = 60;
        private String mapId = null;
        private int particlesPerPlayer = 650;
        private long randomSeed = 123L;
        private boolean localMultiplayer = false;
        private boolean soundEnabled = true;
        private final List<PlayerConfig> players = new ArrayList<>();

        public Builder width(int width) {
            this.width = width;
            return this;
        }

        public Builder height(int height) {
            this.height = height;
            return this;
        }

        public Builder mapId(String mapId) {
            this.mapId = mapId;
            return this;
        }

        public Builder particlesPerPlayer(int n) {
            this.particlesPerPlayer = n;
            return this;
        }

        public Builder randomSeed(long seed) {
            this.randomSeed = seed;
            return this;
        }

        public Builder localMultiplayer(boolean b) {
            this.localMultiplayer = b;
            return this;
        }

        public Builder soundEnabled(boolean b) {
            this.soundEnabled = b;
            return this;
        }

        public Builder clearPlayers() {
            this.players.clear();
            return this;
        }

        public Builder addPlayer(PlayerConfig pc) {
            this.players.add(Objects.requireNonNull(pc));
            return this;
        }

        /** Pratique si ton menu a “slots” J1..J4. */
        public Builder setPlayers(List<PlayerConfig> pcs) {
            this.players.clear();
            this.players.addAll(Objects.requireNonNull(pcs));
            return this;
        }

        public GameConfig build() {
            return new GameConfig(
                    width, height, mapId, particlesPerPlayer, randomSeed,
                    localMultiplayer, soundEnabled,
                    List.copyOf(players)
            );
        }
    }
}
