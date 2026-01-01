package game.ui;

import game.logic.*;
import game.logic.GameConfig.*;
import game.logic.controller.HumanPointerController;
import game.model.TeamColor;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.awt.Point;
import java.util.List;

public class GameApp extends Application {

    private static final int CELL = 8; // taille d'une case en pixels

    @Override
    public void start(Stage stage) {
        // Config "hardcodée" juste pour voir quelque chose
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

        GameState state = GameFactory.create(config);

        Canvas canvas = new Canvas(config.width() * CELL, config.height() * CELL);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Brancher la souris sur le joueur RED (si controller humain souris)
        var ctrl = state.getControllers().get(TeamColor.RED);
        HumanPointerController mouseCtrl = (ctrl instanceof HumanPointerController h) ? h : null;

        canvas.addEventHandler(MouseEvent.MOUSE_MOVED, e -> {
            if (mouseCtrl == null) return;
            int x = (int) (e.getX() / CELL);
            int y = (int) (e.getY() / CELL);
            mouseCtrl.setDesiredTarget(new Point(x, y));
        });

        new AnimationTimer() {
            @Override public void handle(long now) {
                GameLoop.tick(state);
                render(gc, state);
            }
        }.start();

        stage.setTitle("Liquid War - prototype");
        stage.setScene(new Scene(new StackPane(canvas)));
        stage.show();
    }

    private void render(GraphicsContext gc, GameState state) {
        int w = state.getMap().getWidth();
        int h = state.getMap().getHeight();

        gc.clearRect(0, 0, w * CELL, h * CELL);

        for (var player : state.getPlayers()) {
            // cible
            int tx = player.getTarget().x;
            int ty = player.getTarget().y;
            gc.setStroke(Color.WHITE);
            gc.strokeRect(tx * CELL, ty * CELL, CELL, CELL);

            // particules
            for (var part : player.getTeam()) {
                int x = part.getCurrentPosition().x;
                int y = part.getCurrentPosition().y;
                gc.setFill(colorOf(part.getTeam()));
                gc.fillRect(x * CELL, y * CELL, CELL, CELL);
            }
        }
    }

    private Color colorOf(TeamColor c) {
        return switch (c) {
            case RED -> Color.RED;
            case BLUE -> Color.DODGERBLUE;
            case GREEN -> Color.LIMEGREEN;
            case YELLOW -> Color.GOLD;
        };
    }

    public static void main(String[] args) {
        launch(args);
    }
}