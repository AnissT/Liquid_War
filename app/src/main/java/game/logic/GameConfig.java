package game.logic;

import java.util.ArrayList;
import game.logic.MapFactory.MapPreset;
import game.model.TeamColor;

import java.util.List;
import java.util.Objects;

import game.model.TeamColor;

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
 * @param mapPreset         preset de map prédéfini (EMPTY, MAZE, etc.)
 * @param customMapId             identifiant de la carte (ex: nom de preset). 
 * @param particlesPerPlayer nombre de particules à créer par joueur au démarrage
 * @param randomSeed        graine utilisée pour rendre la génération / le placement déterministe si besoin
 * @param localMultiplayer  {@code true} si plusieurs joueurs humains jouent sur la même machine
 * @param soundEnabled      {@code true} si le son est activé (option UI)
 * @param players           configuration des joueurs (entre 1 et 4)
 */
public class GameConfig {

    int width;
    int height;
    String mapId;
    int particlesPerPlayer;
    long randomSeed;
    boolean localMultiplayer;
    boolean soundEnabled;
    List<PlayerConfig> players;

    private GameConfig(Builder builder) {
        width = builder.width;
        height = builder.height;
        mapId = builder.mapId;
        particlesPerPlayer = builder.particlesPerPlayer;
        randomSeed = builder.randomSeed;
        localMultiplayer = builder.localMultiplayer;
        soundEnabled = builder.soundEnabled;
        this.players = List.copyOf(builder.players);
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

        /**
         * Constructeur pratique pour un joueur humain.
         * @param color
         * @param scheme
         * @return
         */
        public static PlayerConfig human(TeamColor color, ControlScheme scheme) {
            return new PlayerConfig(color, PlayerKind.HUMAN, Difficulty.EASY, scheme);
        }

        /**
         * Constructeur pratique pour un joueur IA.
         * @param color
         * @param difficulty
         * @return
         */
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
     * Utilisé  pour sélectionner le comportement des IA.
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

    /**
     * Retourne un constructeur de configuration de partie.
     * @return
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Constructeur de configuration de partie.
     * <p>
     * Utilise le pattern "Builder" pour faciliter la création d'instances de {@link GameConfig}.
     * </p> 
     */
    public static final class Builder {
        private int width = 80;
        private int height = 60;
        private String mapId = null;
        private int particlesPerPlayer = 650;
        private long randomSeed = 123L;
        private boolean localMultiplayer = false;
        private boolean soundEnabled = true;
        private final List<PlayerConfig> players = new ArrayList<>();

        /**
         * Définit la largeur de la carte.
         * @param width
         * @return
         */
        public Builder width(int width) {
            if(width <= 0) {
                throw new IllegalArgumentException("width doit être > 0");
            }
            this.width = width;
            return this;
        }
        /**
         * Définit la hauteur de la carte.
         * @param height
         * @return
         */
        public Builder height(int height) { 
            if(height <= 0) {
                throw new IllegalArgumentException("height doit être > 0");
            }
            this.height = height;
            return this;
        }

        /**
         * Définit l'identifiant de la carte.
         * @param mapId
         * @return
         */
        public Builder mapId(String mapId) {
            this.mapId = mapId;
            return this;
        }
        /**
         * Définit le nombre de particules par joueur.
         * @param n
         * @return
         */
        public Builder particlesPerPlayer(int n) {
            if(n <= 0) {
                throw new IllegalArgumentException("particlesPerPlayer doit être > 0");
            }
            this.particlesPerPlayer = n;
            return this;
        }
        /**
         * Définit la graine aléatoire.         
         * @param seed
         * @return
         */
        public Builder randomSeed(long seed) {
            this.randomSeed = seed;
            return this;
        }
        /**
         * Définit si la partie est en multijoueur local.
         * @param b
         * @return
         */
        public Builder localMultiplayer(boolean b) {
            this.localMultiplayer = b;
            return this;
        }
        /**
         * Définit si le son est activé.
         * @param b
         * @return
         */ 
        public Builder soundEnabled(boolean b) {
            this.soundEnabled = b;
            return this;
        }
        /**
         * Vide la liste des joueurs.
         * @return
         */
        public Builder clearPlayers() {
            this.players.clear();
            return this;
        }
        /**
         * Ajoute un joueur à la configuration.
         * @param pc
         * @return
         */
        public Builder addPlayer(PlayerConfig pc) {
            this.players.add(Objects.requireNonNull(pc));
            return this;
        }

        /**
         * Définit la liste des joueurs.
         * @param pcs
         * @return
         */
        public Builder setPlayers(List<PlayerConfig> pcs) {
            Objects.requireNonNull(pcs, "players");
            if(pcs.isEmpty()) {
                throw new IllegalArgumentException("Aucun joueur séléctionné");
            }
            if(pcs.size() > 4) {
                throw new IllegalArgumentException("Nombre maximal de joueurs accepté : 4");
            }
            this.players.clear();
            this.players.addAll(Objects.requireNonNull(pcs));
            return this;
        }
        /**
         * Construit la configuration de partie.
         * @return
         */
        public GameConfig build() {
            return new GameConfig(this);
        }
    }
}
