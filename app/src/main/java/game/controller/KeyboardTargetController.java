package game.controller;

import game.logic.GameState;
import game.model.GameMap;
import game.model.Player;
import javafx.scene.input.KeyCode;

import java.awt.Point;

public final class KeyboardTargetController implements TargetController {
    private final Point target = new Point(0,0);

    private boolean up, down, left, right;

    // vitesse en cases par tick
    private int speed = 2;

    public void setSpeed(int speed) {
        this.speed = Math.max(1, speed);
    }

    public void keyDown(KeyCode code) {
        switch (code) {
            case UP, W -> up = true;
            case DOWN, S -> down = true;
            case LEFT, A -> left = true;
            case RIGHT, D -> right = true;
        }
    }

    public void keyUp(KeyCode code) {
        switch (code) {
            case UP, W -> up = false;
            case DOWN, S -> down = false;
            case LEFT, A -> left = false;
            case RIGHT, D -> right = false;
        }
    }

    public void setTarget(Point p) {
        if (p != null) {
            target.x = p.x;
            target.y = p.y;
        }
    }

    public void move(int dx, int dy) {
        target.translate(dx, dy);
    }

    @Override
    public void updateTarget(GameState state, Player player) {
        int dx = 0, dy = 0;
        if (left) {
            dx--;
        }
        if (right) {
            dx++;
        }
        if (up) {
            dy--;
        }
        if (down) {
            dy++;
        }
        if (dx != 0 || dy != 0) {
            target.translate(dx * speed, dy * speed);
        }
        GameMap map = state.getMap();
        if (target.x < 0) {
            target.x = 0;
        }
        if (target.y < 0) {
            target.y = 0;
        }
        if (target.x >= map.getWidth()) {
            target.x = map.getWidth() - 1;
        }
        if (target.y >= map.getHeight()) {
            target.y = map.getHeight() - 1;
        }
        player.setTarget(new Point(target));
    }
}
