package game.logic;

import game.model.GameMap;
import game.model.TileType;

import java.awt.Point;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fabrique statique pour créer des cartes de jeu avec obstacles (murs).
 * <p>
 * Cette classe utilise le patron de conception <b>Fabrique Statique</b> pour centraliser
 * la création de toutes les maps du jeu. Elle fournit :
 * <ul>
 *   <li>Des maps prédéfinies avec motifs géométriques (EMPTY, MAZE, CORRIDORS, ARENA, SYMMETRIC)</li>
 *   <li>Un chargement depuis fichiers texte (.map) dans resources/maps/</li>
 *   <li>Une génération aléatoire d'obstacles</li>
 * </ul>
 * </p>
 * 
 * <p><b>Format des fichiers .map :</b></p>
 * <pre>
 * . = case vide (EMPTY)
 * # = mur (WALL)
 * 
 * Exemple (10x5) :
 * ##########
 * #........#
 * #..##....#
 * #........#
 * ##########
 * </pre>
 */
public final class MapFactory {
    
    /** Caractère représentant une case vide dans les fichiers .map */
    private static final char EMPTY_CHAR = '.';
    
    /** Caractère représentant un mur dans les fichiers .map */
    private static final char WALL_CHAR = '#';
    
    /** Constructeur privé : classe utilitaire */
    private MapFactory() {}
    
    /**
     * Énumération des maps prédéfinies disponibles.
     */
    public enum MapPreset {
        /** Map vide sans obstacles */
        EMPTY("Vide"),
        
        /** Map avec un labyrinthe */
        MAZE("Labyrinthe"),
        
        /** Map arène avec murs périphériques et obstacle central */
        ARENA("Arène"),
        
        /** Map symétrique pour parties équilibrées */
        SYMMETRIC("Symétrique"),
        
        /** Map avec obstacles aléatoires */
        RANDOM("Aléatoire"),

        ARTISTIC("Artistique");
        
        private final String displayName;
        
        MapPreset(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    /**
     * Crée une map selon le preset choisi.
     * <p>
     * Cette méthode est le point d'entrée principal de la fabrique.
     * </p>
     *
     * @param preset le type de map à créer
     * @param width  largeur de la map
     * @param height hauteur de la map
     * @param seed   graine aléatoire (utilisée uniquement pour RANDOM)
     * @return la carte générée
     * @throws IllegalArgumentException si les dimensions sont invalides
     */
    public static GameMap createMap(MapPreset preset, int width, int height, long seed) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Dimensions de map invalides : " + width + "x" + height);
        }
        
        return switch (preset) {
            case EMPTY -> createEmptyMap(width, height);
            case MAZE -> createMazeMap(width, height);
            case ARENA -> createArenaMap(width, height);
            case SYMMETRIC -> createSymmetricMap(width, height);
            case RANDOM -> createRandomMap(width, height, seed);
            case ARTISTIC -> createArtisticMap(width, height);
        };
    }
     
    /**
     * Charge une map depuis un fichier .map dans resources/maps/.
     *
     * @param mapId nom du fichier (sans extension)
     * @return la carte chargée
     * @throws RuntimeException si le fichier est introuvable ou invalide
     */
    public static GameMap loadFromFile(String mapId) {
        String filename = "/maps/" + mapId + ".map";
        
        try (InputStream is = MapFactory.class.getResourceAsStream(filename);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            
            if (is == null) {
                throw new RuntimeException("Fichier map introuvable : " + filename);
            }
            
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty() && !line.startsWith("//")) {
                    lines.add(line);
                }
            }
            
            if (lines.isEmpty()) {
                throw new RuntimeException("Fichier map vide : " + filename);
            }
            
            int height = lines.size();
            int width = lines.get(0).length();
            
            for (String l : lines) {
                if (l.length() != width) {
                    throw new RuntimeException("Largeur incohérente dans " + filename);
                }
            }
            
            GameMap map = new GameMap(width, height);
            
            for (int y = 0; y < height; y++) {
                String row = lines.get(y);
                for (int x = 0; x < width; x++) {
                    char c = row.charAt(x);
                    if (c == WALL_CHAR) {
                        map.setTileAt(new Point(x, y), TileType.WALL);
                    }
                }
            }
            
            return map;
            
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du chargement de " + filename + " : " + e.getMessage(), e);
        }
    }
    
    /**
     * Crée une map vide sans obstacles.
     */
    private static GameMap createEmptyMap(int width, int height) {
        return new GameMap(width, height);
    }
    
    /**
     * Crée une map avec un motif de labyrinthe.
     * <p>
     * Génère des murs verticaux et horizontaux réguliers avec des ouvertures.
     * </p>
     */
    private static GameMap createMazeMap(int width, int height) {
        GameMap map = new GameMap(width, height);
        
        addBorders(map);
        
        // Murs verticaux réguliers
        for (int x = 8; x < width - 8; x += 12) {
            for (int y = 2; y < height - 2; y++) {
                if (y % 6 != 0) {
                    map.setTileAt(new Point(x, y), TileType.WALL);
                }
            }
        }
        
        // Murs horizontaux réguliers
        for (int y = 8; y < height - 8; y += 12) {
            for (int x = 2; x < width - 2; x++) {
                if (x % 6 != 0) {
                    map.setTileAt(new Point(x, y), TileType.WALL);
                }
            }
        }
        
        return map;
    }
    private static GameMap createSmileyMap(int width, int height) {
        GameMap map = new GameMap(width, height);
        
        int cx = width / 2;
        int cy = height / 2;
        int radius = Math.min(width, height) / 3; // rayon du cercle
        
        // Cercle extérieur (murs)
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int dx = x - cx;
                int dy = y - cy;
                double distance = Math.sqrt(dx * dx + dy * dy);
                
                if (Math.abs(distance - radius) < 1.5) { // cercle d'épaisseur 1-2
                    map.setTileAt(new Point(x, y), TileType.WALL);
                }
            }
        }
    
        // Yeux
        int eyeOffsetX = radius / 2;
        int eyeOffsetY = radius / 2;
        map.setTileAt(new Point(cx - eyeOffsetX, cy - eyeOffsetY), TileType.WALL);
        map.setTileAt(new Point(cx + eyeOffsetX, cy - eyeOffsetY), TileType.WALL);
    
        // Bouche (arc)
        for (int dx = -radius / 2; dx <= radius / 2; dx++) {
            int dy = (int) (Math.sqrt((radius / 2.0) * (radius / 2.0) - dx * dx));
            map.setTileAt(new Point(cx + dx, cy + dy / 2), TileType.WALL);
        }
    
        return map;
    }

    /**
     * Crée une map avec des couloirs étroits.
     */
    private static GameMap createCorridorsMap(int width, int height) {
        GameMap map = new GameMap(width, height);
        
        addBorders(map);
        
        int corridorSpacing = 15;
        
        // Couloirs horizontaux
        for (int y = corridorSpacing; y < height - corridorSpacing; y += corridorSpacing) {
            for (int x = 1; x < width - 1; x++) {
                // Murs au-dessus et en-dessous du couloir
                if (y - 1 > 0) {
                    map.setTileAt(new Point(x, y - 1), TileType.WALL);
                }
                if (y + 1 < height) {
                    map.setTileAt(new Point(x, y + 1), TileType.WALL);
                }
            }
        }
        
        // Couloirs verticaux
        for (int x = corridorSpacing; x < width - corridorSpacing; x += corridorSpacing) {
            for (int y = 1; y < height - 1; y++) {
                if (x - 1 > 0) {
                    map.setTileAt(new Point(x - 1, y), TileType.WALL);
                }
                if (x + 1 < width) {
                    map.setTileAt(new Point(x + 1, y), TileType.WALL);
                }
            }
        }
        
        return map;
    }
    
    /**
     * Crée une map arène avec bordures épaisses et obstacle en croix au centre.
     */
    private static GameMap createArenaMap(int width, int height) {
        GameMap map = new GameMap(width, height);
        
        addThickBorders(map, 2);
        
        int centerX = width / 2;
        int centerY = height / 2;
        int obstacleSize = Math.min(width, height) / 8;
        
        // Obstacle en croix au centre
        for (int i = -obstacleSize; i <= obstacleSize; i++) {
            // Ligne horizontale
            int x = centerX + i;
            if (x >= 0 && x < width) {
                map.setTileAt(new Point(x, centerY), TileType.WALL);
            }
            
            // Ligne verticale
            int y = centerY + i;
            if (y >= 0 && y < height) {
                map.setTileAt(new Point(centerX, y), TileType.WALL);
            }
        }
        
        return map;
    }
    
    /**
     * Crée une map symétrique pour garantir l'équité.
     * <p>
     * Les obstacles sont dupliqués en symétrie centrale.
     * </p>
     */
    private static GameMap createSymmetricMap(int width, int height) {
        GameMap map = new GameMap(width, height);
        
        addBorders(map);
        
        // Créer des blocs d'obstacles dans le quart supérieur gauche
        int spacing = 10;
        int blockSize = 4;
        
        for (int bx = spacing; bx < width / 2 - spacing; bx += spacing) {
            for (int by = spacing; by < height / 2 - spacing; by += spacing) {
                // Créer un bloc blockSize x blockSize
                for (int dx = 0; dx < blockSize; dx++) {
                    for (int dy = 0; dy < blockSize; dy++) {
                        int x = bx + dx;
                        int y = by + dy;
                        
                        if (x < width && y < height) {
                            // Bloc original (quart supérieur gauche)
                            map.setTileAt(new Point(x, y), TileType.WALL);
                            
                            // Symétrie centrale (quart inférieur droit)
                            int symX = width - 1 - x;
                            int symY = height - 1 - y;
                            if (symX >= 0 && symY >= 0) {
                                map.setTileAt(new Point(symX, symY), TileType.WALL);
                            }
                        }
                    }
                }
            }
        }
        
        return map;
    }
    
    /**
     * Crée une map avec obstacles aléatoires.
     */
    private static GameMap createRandomMap(int width, int height, long seed) {
        GameMap map = new GameMap(width, height);
        Random rnd = new Random(seed);
        
        addBorders(map);
        
        // Densité : 5% de la surface en murs
        int totalCells = width * height;
        int numWallClusters = (int) (totalCells * 0.01); // Nombre de clusters
        
        for (int i = 0; i < numWallClusters; i++) {
            int centerX = rnd.nextInt(width - 10) + 5;
            int centerY = rnd.nextInt(height - 10) + 5;
            int clusterSize = rnd.nextInt(5) + 3; // 3 à 7 cases
            
            // Créer un cluster de murs
            for (int dx = -clusterSize / 2; dx <= clusterSize / 2; dx++) {
                for (int dy = -clusterSize / 2; dy <= clusterSize / 2; dy++) {
                    int x = centerX + dx;
                    int y = centerY + dy;
                    
                    if (x > 0 && x < width - 1 && y > 0 && y < height - 1) {
                        if (rnd.nextDouble() < 0.7) {
                            map.setTileAt(new Point(x, y), TileType.WALL);
                        }
                    }
                }
            }
        }
        
        return map;
    }

    private static GameMap createArtisticMap(int width, int height) {
        GameMap map = new GameMap(width, height);
        addBorders(map);

        int cx = width / 2;
        int cy = height / 2;

        // Forme centrale : diamant
        int radius = Math.min(width, height) / 4;
        for (int x = cx - radius; x <= cx + radius; x++) {
            for (int y = cy - radius; y <= cy + radius; y++) {
                int dx = Math.abs(x - cx);
                int dy = Math.abs(y - cy);
                if (dx + dy == radius) {
                    map.setTileAt(new Point(x, y), TileType.WALL);
                }
            }
        }

        // Piliers latéraux (formes douces)
        for (int y = cy - radius; y <= cy + radius; y++) {
            map.setTileAt(new Point(cx - radius - 4, y), TileType.WALL);
            map.setTileAt(new Point(cx + radius + 4, y), TileType.WALL);
        }

        // Ouvertures haut / bas
        for (int x = cx - 3; x <= cx + 3; x++) {
            map.setTileAt(new Point(x, cy - radius), TileType.EMPTY);
            map.setTileAt(new Point(x, cy + radius), TileType.EMPTY);
        }

        return map;
    }

    
    /**
     * Ajoute des bordures simples (1 case d'épaisseur).
     */
    private static void addBorders(GameMap map) {
        int width = map.getWidth();
        int height = map.getHeight();
        
        for (int x = 0; x < width; x++) {
            map.setTileAt(new Point(x, 0), TileType.WALL);
            map.setTileAt(new Point(x, height - 1), TileType.WALL);
        }
        
        for (int y = 0; y < height; y++) {
            map.setTileAt(new Point(0, y), TileType.WALL);
            map.setTileAt(new Point(width - 1, y), TileType.WALL);
        }
    }
    
    /**
     * Ajoute des bordures épaisses.
     */
    private static void addThickBorders(GameMap map, int thickness) {
        int width = map.getWidth();
        int height = map.getHeight();
        
        for (int t = 0; t < thickness; t++) {
            for (int x = t; x < width - t; x++) {
                if (t < height) {
                    map.setTileAt(new Point(x, t), TileType.WALL);
                    map.setTileAt(new Point(x, height - 1 - t), TileType.WALL);
                }
            }
            
            for (int y = t; y < height - t; y++) {
                if (t < width) {
                    map.setTileAt(new Point(t, y), TileType.WALL);
                    map.setTileAt(new Point(width - 1 - t, y), TileType.WALL);
                }
            }
        }
    }


}