package game.view;

import game.logic.*;
import game.logic.GameConfig.*;
import game.controller.HumanPointerController;
import game.controller.KeyboardTargetController;
import game.controller.TargetController;
import game.model.Player;
import game.model.TeamColor;
import game.model.Tile;
import game.model.TileType;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import game.audio.SoundManager;
import java.awt.Point;
import java.security.PublicKey;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Scène principale du jeu Liquid War.
 *
 * <p>
 * Cette classe est responsable :
 * <ul>
 *   <li>De la création de l'interface graphique principale</li>
 *   <li>De l'affichage du terrain de jeu sur un Canvas</li>
 *   <li>De l'affichage du HUD (chrono et barres de progression)</li>
 *   <li>Du lancement et de l'exécution de la boucle de jeu</li>
 *   <li>De la gestion des entrées utilisateur (souris, clavier)</li>
 *   <li>D'un thread séparé pour la simulation (threads virtuels Java 21)</li>
 *   <li>De la gestion de la pause (touche ESC)</li>
 * </ul>
 */
public class GameScene {

    /** Scène JavaFX associée au jeu */
    private Scene scene;

    /** Canvas principal sur lequel le jeu est dessiné */
    private Canvas canvas;

    /** Temps de démarrage de la partie (pour le chrono) */
    private long startTime;

    /** Label affichant le temps écoulé */
    private Label timeLabel;

    /** Barres de progression des joueurs */
    private ProgressBar player1Bar, player2Bar, player3Bar, player4Bar;

    /** État logique courant du jeu */
    private GameState state;

    /** Taille d'une case du jeu en pixels */
    private static  int CELL = 8;

    /** Flag thread-safe pour contrôler l'exécution de la simulation */
    private final AtomicBoolean running = new AtomicBoolean(false);

    private HumanPointerController mouseCtrl;

    private KeyboardTargetController keyCtrl;

    /** Thread virtuel dédié à la simulation */
    private Thread simulationThread;

    /** Objet de synchronisation pour l'accès concurrent à l'état */
    private final Object stateLock = new Object();

    /** Timer JavaFX pour le rendu (uniquement) */
    private AnimationTimer renderTimer;

    /**
     * Crée la scène de jeu et démarre le thread simulation + rendu.
     *
     * <p>
     * Cette méthode :
     * <ul>
     *   <li>Crée le layout général (HUD + Canvas)</li>
     *   <li>Initialise la configuration et l'état du jeu</li>
     *   <li>Configure les contrôles utilisateur</li>
     *   <li>Démarre un thread virtuel pour la simulation (60 TPS)</li>
     *   <li>Démarre un AnimationTimer pour le rendu (~60 FPS)</li>
     * </ul>
     *
     * @param sceneManager gestionnaire des scènes (pause, menu, etc.)
     */
    public GameScene(SceneManager sceneManager, GameConfig config) {

        // ----- Layout principal -----
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: black;");

        // ----- HUD à gauche -----
        VBox leftPanel = new VBox(20);
        leftPanel.setPrefWidth(260);
        leftPanel.setStyle("-fx-padding: 20;");

        Label chronoTitle = new Label("Temps");
        chronoTitle.setFont(Font.font("Orbitron", 22));
        chronoTitle.setTextFill(Color.YELLOW);

        timeLabel = new Label("00:00");
        timeLabel.setFont(Font.font("Orbitron", 26));
        timeLabel.setTextFill(Color.CYAN);

        Label playersTitle = new Label("Joueurs");
        playersTitle.setFont(Font.font("Orbitron", 22));
        playersTitle.setTextFill(Color.YELLOW);

        player1Bar = createPlayerBar(Color.RED);
        player2Bar = createPlayerBar(Color.BLUE);
        player3Bar = createPlayerBar(Color.GREEN);
        player4Bar = createPlayerBar(Color.YELLOW);

        leftPanel.getChildren().addAll(
                chronoTitle, timeLabel,
                playersTitle,
                new Label("Joueur 1"), player1Bar,
                new Label("Joueur 2"), player2Bar,
                new Label("Joueur 3"), player3Bar,
                new Label("Joueur 4"), player4Bar
        );

        root.setLeft(leftPanel);

        canvas = new Canvas(1008, 780);
        root.setCenter(canvas);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        state = GameFactory.create(config);

        // ----- Gestion de la souris pour le joueur humain -----
        mouseCtrl = null;
        Player mousePlayer = null;

        keyCtrl = null;
        Player keyPlayer = null;

        for (Player p : state.getPlayers()) {
            TargetController tc = state.getControllers().get(p.getTeamColor());
            if (tc instanceof HumanPointerController h) {
                mouseCtrl = h;
                mousePlayer = p;
            } else if (tc instanceof KeyboardTargetController k) {
                keyCtrl = k;
                keyPlayer = p;
            }
        }
       
        if (mouseCtrl != null && mousePlayer != null) {
            mouseCtrl.setDesiredTarget(mousePlayer.getTarget());
        }

        if (keyCtrl != null && keyPlayer != null) {
            keyCtrl.setTarget(keyPlayer.getTarget());
        }          

        canvas.addEventHandler(MouseEvent.MOUSE_MOVED, e -> {
            if (mouseCtrl == null) return;
            int x = (int) (e.getX() / CELL);
            int y = (int) (e.getY() / CELL);
            synchronized (state) {
                mouseCtrl.setDesiredTarget(new Point(x, y));
            }
        });

        scene = new Scene(root, 1300, 800);

        canvas.setFocusTraversable(true);
        canvas.requestFocus();

        // Gestion de la pause avec la touche ESC
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                pauseSimulation();
                sceneManager.showPauseScene();
            }

            synchronized (state) {
                if (keyCtrl != null) keyCtrl.keyDown(e.getCode());
            }
        });

        scene.setOnKeyReleased(e -> {
            synchronized (state) {
                if (keyCtrl != null) keyCtrl.keyUp(e.getCode());
            }
        });

        // Chrono 
        startTime = System.currentTimeMillis();
        // Démarre la simulation dans un thread séparé
        startSimulation();

        renderTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Lecture thread-safe de l'état
                synchronized (stateLock) {
                    render(gc);
                    updateTime();
                    updateProgressBars();

                    // Vérification de victoire
                    TeamColor winner = state.getWinner();
                    if (winner != null) {
                        stop();
                        stopSimulation(); // Arrête aussi la simulation
                        SoundManager.getInstance().playVictory();
                        SoundManager.getInstance().stopMusic();
                        String winnerName = "Joueur " + winner;
                        Color winnerColor = switch (winner) {
                            case RED -> Color.RED;
                            case BLUE -> Color.DODGERBLUE;
                            case GREEN -> Color.LIMEGREEN;
                            case YELLOW -> Color.GOLD;
                        };
                        String time = getElapsedTime();

                        sceneManager.showEndGameScene(winnerName, winnerColor, time);
                    }
                }
            }
        };

        renderTimer.start();
    }

    /**
     * Démarre le thread de simulation à 60 ticks par seconde.
     * <p>
     * Utilise un thread virtuel .
     * La simulation tourne indépendamment du rendu, garantissant une vitesse constante.
     */
    private void startSimulation() {
        if (running.get()) {
            return; // Déjà en cours
        }

        running.set(true);

        //  Thread virtuel 
        simulationThread = Thread.ofVirtual()
                .name("LiquidWar-Simulation")
                .start(() -> {
                    long targetFrameTime = 1_000_000_000L / 60; // 60 TPS (16.67ms par tick)
                    long lastTime = System.nanoTime();

                    while (running.get()) {
                        long currentTime = System.nanoTime();
                        long elapsed = currentTime - lastTime;

                        if (elapsed >= targetFrameTime) {
                            // ⚙️ EXÉCUTION D'UN TICK DE SIMULATION
                            synchronized (stateLock) {
                                try {
                                    GameLoop.tick(state);
                                } catch (Exception e) {
                                    // Log l'erreur mais continue la simulation
                                    System.err.println("Erreur simulation: " + e.getMessage());
                                    e.printStackTrace();
                                }
                            }

                            lastTime = currentTime;
                        } else {
                            // Dormir le temps restant pour économiser le CPU
                            try {
                                long sleepTime = (targetFrameTime - elapsed) / 1_000_000; // ns → ms
                                if (sleepTime > 0) {
                                    Thread.sleep(sleepTime);
                                }
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                break; // Sortie propre du thread
                            }
                        }
                    }
                });
    }

    /**
     * Met en pause la simulation (appelé lors d'un ESC ou fin de partie).
     * <p>
     * Attend jusqu'à 1 seconde que le thread se termine proprement.
     */
    private void pauseSimulation() {
        running.set(false);
        
        if (simulationThread != null && simulationThread.isAlive()) {
            try {
                simulationThread.join(1000); // Attend max 1 seconde
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Arrête définitivement la simulation (appelé à la fin de partie).
     */
    private void stopSimulation() {
        pauseSimulation();
    }

    /**
     * Reprend la simulation après une pause.
     * <p>
     * Appelé par le SceneManager lorsque le joueur reprend la partie.
     */
    public void resumeSimulation() {
        if (!running.get()) {
            startSimulation();
        }
    }

    /**
     * Calcule le temps écoulé depuis le début de la partie.
     *
     * <p>Le temps est retourné sous la forme {@code mm:ss}.</p>
     *
     * @return une chaîne représentant le temps écoulé
     */
    private String getElapsedTime() {
        long elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
        long minutes = elapsedSeconds / 60;
        long seconds = elapsedSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * Dessine le fond du jeu ainsi que le cadre du Canvas.
     *
     * @param gc contexte graphique du Canvas
     */
    private void drawBackground(GraphicsContext gc) {
        gc.setFill(Color.rgb(15, 15, 15));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(5);
        gc.strokeRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    /**
     * Effectue le rendu du jeu :
     * <ul>
     *   <li>Fond et cadre</li>
     *   <li>Cibles des joueurs</li>
     *   <li>Particules de chaque équipe</li>
     * </ul>
     *
     * @param gc contexte graphique du Canvas
     */
    private void render(GraphicsContext gc) {
        drawBackground(gc);

        for (int x = 0; x < state.getMap().getWidth(); x++) {
            for (int y = 0; y < state.getMap().getHeight(); y++) {
                Tile tile = state.getMap().getTileAt(new Point(x, y));
                if (tile.getType() == TileType.WALL) {
                    gc.setFill(Color.DARKGRAY);
                    gc.fillRect(x * CELL, y * CELL, CELL, CELL);
                }
            }
        }
        for (var player : state.getPlayers()) {
            int tx = player.getTarget().x;
            int ty = player.getTarget().y;

            gc.setStroke(Color.WHITE);
            gc.strokeRect(tx * CELL, ty * CELL, CELL, CELL);

            for (var part : player.getTeam()) {
                int x = part.getCurrentPosition().x;
                int y = part.getCurrentPosition().y;
                gc.setFill(colorOf(part.getTeam()));
                gc.fillRect(x * CELL, y * CELL, CELL, CELL);
            }
        }
    }

    /**
     * Convertit une couleur logique d'équipe en couleur JavaFX.
     *
     * @param c couleur logique de l'équipe
     * @return couleur JavaFX correspondante
     */
    private Color colorOf(TeamColor c) {
        return switch (c) {
            case RED -> Color.RED;
            case BLUE -> Color.DODGERBLUE;
            case GREEN -> Color.LIMEGREEN;
            case YELLOW -> Color.GOLD;
        };
    }

    /**
     * Met à jour l'affichage du temps écoulé depuis le début de la partie.
     */
    private void updateTime() {
        long elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
        long minutes = elapsedSeconds / 60;
        long seconds = elapsedSeconds % 60;
        timeLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    /**
     * Met à jour les barres de progression des joueurs
     * en fonction du nombre de particules possédées.
     */
    private void updateProgressBars() {
        int total = state.getPlayers().stream()
                .flatMap(p -> p.getTeam().stream())
                .toList()
                .size();

        if (total == 0) return;

        for (var player : state.getPlayers()) {
            double percent = (double) player.getTeam().size() / total;
            switch (player.getTeamColor()) {
                case RED -> player1Bar.setProgress(percent);
                case BLUE -> player2Bar.setProgress(percent);
                case GREEN -> player3Bar.setProgress(percent);
                case YELLOW -> player4Bar.setProgress(percent);
            }
        }
    }

    /**
     * Crée une barre de progression stylisée pour un joueur.
     *
     * @param color couleur associée au joueur
     * @return barre de progression configurée
     */
    private ProgressBar createPlayerBar(Color color) {
        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(180);
        String cssColor = String.format(
                "#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255)
        );
        bar.setStyle(
                "-fx-accent: " + cssColor + ";" +
                "-fx-control-inner-background: #222;"
        );
        return bar;
    }

    /**
     * Retourne la scène JavaFX associée au jeu.
     *
     * @return scène de jeu
     */
    public Scene getScene() {
        return scene;
    }
    
    public int getCELL() {
        return CELL;
    }
    
    /**
     * Définit la taille d'une cellule du jeu en pixels.
     *
     * @param size taille de la cellule
     */
    public void setCellSize(int size) {
        this.CELL = size;
    }
}