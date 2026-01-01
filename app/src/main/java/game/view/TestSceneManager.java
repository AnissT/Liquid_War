package game.view;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Classe de test pour SceneManager.
 * Lance la fenêtre principale et affiche le menu principal.
 */
public class TestSceneManager extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Récupère l'instance du SceneManager et affiche le menu principal
        SceneManager manager = SceneManager.getInstance(primaryStage);
        manager.showMainMenu();
    }

    public static void main(String[] args) {
        launch(args);
    }
}