package game.logic;

import game.logic.GameConfig.ControlScheme;
import game.logic.GameConfig.PlayerKind;
import game.logic.MapFactory.MapPreset;
import game.controller.*;
import game.model.*;

import java.awt.Point;
import java.util.*;

/**
 * Fabrique (factory) de composants de jeu à partir d'une {@link GameConfig}.
 * <p>
 * Responsabilités principales :
 * </p>
 * <ul>
 *   <li>Créer la carte ({@link GameMap}) aux dimensions demandées.</li>
 *   <li>Utilise {@link MapFactory} pour créer les cartes avec obstacles.</li>
 *   <li>Instancier les joueurs ({@link Player}) et leurs cibles initiales.</li>
 *   <li>Associer à chaque équipe un {@link TargetController} (humain ou IA).</li>
 *   <li>Générer et placer les particules initiales sur la carte.</li>
 * </ul>
 * 
 * <p>
 * Cette classe est volontairement utilitaire (non instanciable).
 * </p>
 */
public final class GameFactory {
    /** Constructeur privé : classe utilitaire. */
    private GameFactory() {
    }

    /**
     * Détermine une position de cible initiale par défaut (coins de la carte), en fonction de l'index du joueur.
     *
     * @param map carte de jeu
     * @param idx index du joueur (0, 1, 2, ...)
     * @return position initiale de la cible du joueur
     */
    private static Point defaultStartTarget(GameMap map, int idx) {
        int w = map.getWidth();
        int h = map.getHeight();
        return switch (idx % 4) {
            case 0 -> new Point(0, 0);
            case 1 -> new Point(w - 1, 0);
            case 2 -> new Point(0, h - 1);
            default -> new Point(w - 1, h - 1);
        };
    }

    /**
     * Construit le contrôleur de cible correspondant au type de joueur.
     * <ul>
     *   <li>Humain : {@link KeyboardTargetController} ou {@link HumanPointerController}</li>
     *   <li>IA : contrôleur selon la difficulté</li>
     * </ul>
     *
     * @param pc   configuration du joueur
     * @param seed graine pour initialiser les IA nécessitant de l'aléatoire
     * @return contrôleur associé à ce joueur
     */
    private static TargetController buildController(GameConfig.PlayerConfig pc, long seed) {
        if (pc.kind() == PlayerKind.HUMAN) {
            return (pc.controlScheme() == ControlScheme.KEYS) ? new KeyboardTargetController() : new HumanPointerController();
        }
        return switch (pc.difficulty()) {
            case EASY -> new FixedTargetAI();
            case MEDIUM -> new RandomTargetAI(seed, 30);
            case HARD -> new HunterTargetAI(seed, 12, 3);
        };
    }

    /**
     * Crée un état de jeu initial complet à partir de la configuration.
     * <p>
     * Cette méthode :
     * </p>
     * <ol>
     *   <li>Utilise {@link MapFactory} pour générer la carte selon le preset ou charger un fichier.</li>
     *   <li>Crée la carte.</li>
     *   <li>Crée les joueurs et leur affecte une cible initiale.</li>
     *   <li>Associe un contrôleur à chaque équipe.</li>
     *   <li>Place les particules de départ sur des cases libres.</li>
     * </ol>
     *
     * @param config configuration de partie (provenant typiquement des menus)
     * @return état de jeu initialisé
     * @throws NullPointerException     si {@code config} est {@code null}
     * @throws IllegalArgumentException si la configuration est incohérente (ex: trop de particules
     *                                  par rapport à la taille de la carte)
     * @throws IllegalStateException    si le placement aléatoire échoue à placer toutes les particules
     */
    public static GameState create(GameConfig config) {
        Objects.requireNonNull(config, "config");
        Objects.requireNonNull(config.players, "players");

        MapFactory.MapPreset mapPreset;
        switch (config.mapId) {
            case "Vide" : 
                mapPreset = MapFactory.MapPreset.EMPTY; break;
            case "Labyrinthe" : 
                mapPreset = MapFactory.MapPreset.MAZE; break;
            case "Arène" : 
                mapPreset = MapFactory.MapPreset.ARENA; break;
            case "Symétrique" : 
                mapPreset = MapFactory.MapPreset.SYMMETRIC; break;
            case "Artistique" :
                mapPreset = MapFactory.MapPreset.ARTISTIC; break;
            case "Aléatoire" :
                mapPreset = MapFactory.MapPreset.RANDOM; break;
            default :
                mapPreset = MapFactory.MapPreset.EMPTY; break;
        }
        
        GameMap map = MapFactory.createMap(mapPreset, config.width, config.height, System.nanoTime());
        
        List<Player> players = new ArrayList<>();
        Map<TeamColor, TargetController> controllers = new HashMap<>();

        int i = 0;
        for (GameConfig.PlayerConfig pc : config.players) {
            Player p = new Player();
            p.setTeamColor(pc.color());
            p.setTarget(defaultStartTarget(map, i));
            players.add(p);

            controllers.put(pc.color(), buildController(pc, config.randomSeed + i));
            i++;
        }

        spawnBasic(map, players, config.particlesPerPlayer, config.randomSeed);
        return new GameState(map, players, controllers, 0L);
    }

    /**
     * Place des particules aléatoirement sur des cases libres de la carte.
     * <p>
     * Le placement est déterministe si {@code seed} est fixé.
     * Chaque joueur reçoit exactement {@code perPlayer} particules.
     * </p>
     *
     * @param map       carte de jeu à remplir
     * @param players   joueurs à qui attribuer les particules
     * @param perPlayer nombre de particules à générer pour chaque joueur
     * @param seed      graine aléatoire pour le placement
     * @throws IllegalArgumentException si {@code perPlayer * players.size()} dépasse le nombre de cases
     * @throws IllegalStateException    si la boucle de placement n'arrive pas à placer toutes les particules
     */
    private static void spawnBasic(GameMap map, List<Player> players, int perPlayer, long seed) {
        Random rnd = new Random(seed);
        int w = map.getWidth();
        int h = map.getHeight();
        // ========== COMPTER LES CASES LIBRES ==========
        int freeTiles = 0;
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                if (map.isFree(new Point(x, y))) {
                    freeTiles++;
                }
            }
        }
        int needed = perPlayer * players.size();
        if (needed > freeTiles) {
            throw new IllegalArgumentException("Trop de particules pour la taille de carte : " + needed + " > " + freeTiles);
        }
        for (Player p : players) {
            int spawned = 0;
            int guard = 0;
            int maxAttempts = w * h * 100; // Protection contre boucle infinie

            while (spawned < perPlayer && guard < maxAttempts) {
                int x = rnd.nextInt(w);
                int y = rnd.nextInt(h);
                Point pos = new Point(x, y);
                if (!map.isFree(pos)) {
                    guard++;
                    continue;
                }
                Particule part = new Particule(GameRules.MIN_ENERGY, p.getTeamColor(), new Point(pos));
                p.addParticule(part);
                map.getTileAt(pos).setOccupant(part);
                spawned++;
                guard++;
            }
            if (spawned != perPlayer) {
                throw new IllegalStateException("Spawn incomplet pour " + p.getTeamColor() + " : " + spawned + "/" + perPlayer);
            }
        }
    }
}
