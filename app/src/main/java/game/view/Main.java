package game.view;

import game.view.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Point d'entrée principal du jeu Liquid War.
 * <p>
 * Cette classe initialise JavaFX et affiche le menu principal
 * via SceneManager.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneManager manager = SceneManager.getInstance(primaryStage);
        manager.showMainMenu();
    }

    /**
     * Lance l'application JavaFX.
     *
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
