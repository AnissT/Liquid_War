package game.view;

import game.logic.*;
import game.logic.GameConfig.*;
import game.controller.HumanPointerController;
import game.model.TeamColor;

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

import java.awt.Point;
import java.util.List;

/**
 * Scène principale du jeu Liquid War.
 * 
 * <p>
 * Cette classe gère :
 * <ul>
 *     <li>Le rendu du terrain de jeu et des particules sur un Canvas agrandi</li>
 *     <li>Un cadre visible autour du Canvas pour le distinguer du fond</li>
 *     <li>Le HUD : chrono et barres de progression des joueurs</li>
 *     <li>La logique du jeu via {@link GameState} et {@link GameLoop}</li>
 *     <li>La gestion de la pause (touche ESC)</li>
 * </ul>
 * </p>
 */
public class GameScene {

    private Scene scene;
    private Canvas canvas;
    private long startTime;
    private Label timeLabel;
    private ProgressBar player1Bar, player2Bar, player3Bar, player4Bar;

    /** Logique de jeu */
    private GameState state;
    private static final int CELL = 8;

    /**
     * Crée la scène de jeu avec zone Canvas agrandie et cadre visible.
     *
     * @param sceneManager le {@link SceneManager} pour gérer la pause ou revenir au menu
     */
    public GameScene(SceneManager sceneManager) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: black;");

        // --------- HUD à gauche ---------
        VBox leftPanel = new VBox(20);
        leftPanel.setPrefWidth(260);
        leftPanel.setStyle("-fx-padding: 20;");

        Label chronoTitle = new Label("Temps");
        chronoTitle.setFont(Font.font("Orbitron", 22));
        chronoTitle.setTextFill(Color.YELLOW);

        timeLabel = new Label("00:00");
        timeLabel.setFont(Font.font("Orbitron", 26));
        timeLabel.setTextFill(Color.CYAN);

        Label playersTitle = new Label("Contrôle");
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

        // --------- Canvas pour le jeu ---------
        canvas = new Canvas(1000, 780); // Canvas agrandi
        root.setCenter(canvas);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // --------- Initialisation de la partie ---------
        GameConfig config = new GameConfig(
                100, 70,
                null,
                400,
                123L,
                false,
                false,
                List.of(
                        new PlayerConfig(TeamColor.RED, PlayerKind.HUMAN, Difficulty.EASY, ControlScheme.MOUSE),
                        new PlayerConfig(TeamColor.BLUE, PlayerKind.AI, Difficulty.MEDIUM, ControlScheme.MOUSE)
                )
        );
        state = GameFactory.create(config);

        // Contrôle souris pour joueur humain RED
        var ctrl = state.getControllers().get(TeamColor.RED);
        HumanPointerController mouseCtrl = (ctrl instanceof HumanPointerController h) ? h : null;

        canvas.addEventHandler(MouseEvent.MOUSE_MOVED, e -> {
            if (mouseCtrl == null) return;
            int x = (int) (e.getX() / CELL);
            int y = (int) (e.getY() / CELL);
            mouseCtrl.setDesiredTarget(new Point(x, y));
        });

        // --------- Création de la scène ---------
        scene = new Scene(root, 1300, 800);

        // Pause avec ESC
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                sceneManager.showPauseScene();
            }
        });

        startTime = System.currentTimeMillis();

        // --------- Animation timer et boucle de jeu ---------
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                GameLoop.tick(state);
                render(gc);
                updateTime();
                updateProgressBars();
            }
        };
        timer.start();
    }

    /** Dessine le fond et le cadre du Canvas */
    private void drawBackground(GraphicsContext gc) {
        gc.setFill(Color.rgb(15, 15, 15)); // fond sombre
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setStroke(Color.LIGHTGRAY); // cadre visible
        gc.setLineWidth(5);
        gc.strokeRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    /** Rendu des particules et cibles */
    private void render(GraphicsContext gc) {
        drawBackground(gc);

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

    /** Convertit TeamColor en couleur JavaFX */
    private Color colorOf(TeamColor c) {
        return switch (c) {
            case RED -> Color.RED;
            case BLUE -> Color.DODGERBLUE;
            case GREEN -> Color.LIMEGREEN;
            case YELLOW -> Color.GOLD;
        };
    }

    /** Met à jour le chrono affiché */
    private void updateTime() {
        long elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
        long minutes = elapsedSeconds / 60;
        long seconds = elapsedSeconds % 60;
        timeLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    /** Met à jour les barres de progression des joueurs */
    private void updateProgressBars() {
        int total = state.getPlayers().stream()
                .flatMap(p -> p.getTeam().stream())
                .toList().size();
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

    /** Crée une barre de progression pour un joueur */
    private ProgressBar createPlayerBar(Color color) {
        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(180);
        String cssColor = String.format(
                "#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255)
        );
        bar.setStyle("-fx-accent: " + cssColor + ";" +
                     "-fx-control-inner-background: #222;");
        return bar;
    }

    /** Retourne la scène de jeu */
    public Scene getScene() {
        return scene;
    }
}
