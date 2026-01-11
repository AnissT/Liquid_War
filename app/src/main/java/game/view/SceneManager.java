package game.view;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.text.Font;
import game.logic.GameConfig;
import game.logic.GameConfig.ControlScheme;
import game.logic.GameConfig.Difficulty;
import game.logic.GameConfig.PlayerConfig;
import game.logic.GameConfig.PlayerKind;
import game.model.TeamColor;
import game.view.GameScene;
import javafx.scene.paint.Color;
import game.audio.SoundManager;


/**
 * Classe responsable de la création et de la gestion de toutes les scènes du jeu Liquid War.
 * <p>
 * Ce singleton centralise :
 * <ul>
 *     <li>l'interface principale</li>
 *     <li>le menu démarrage</li>
 *     <li>le menu options</li>
 *     <li>la scène aide/règles</li>
 *     <li>la scène pause</li>
 *     <li>la scène de fin de partie</li>
 * </ul>
 * Les transitions entre scènes se font via les méthodes de cette classe.
 * <p>
 * Patron de conception utilisé : <b>Singleton</b>. 
 * Cela garantit qu'il n'y a qu'une seule instance de gestionnaire de scènes,
 * et simplifie la coordination entre les différents contrôles et scènes du jeu.
 * </p>
 */
public class SceneManager {

    private static SceneManager instance;

    private Stage primaryStage;

    private Font retroFont;

    private GameScene currentGameScene;

    // Options persistantes (menu Options)
    private int cfgWidth = (int) (1008  / 8);;
    private int cfgHeight = (int) (780 / 8);
    private boolean cfgSoundEnabled = true;

    // Valeurs par défaut (tu peux les exposer plus tard dans l’UI)
    private int cfgParticlesPerPlayer = 650;
    private long cfgRandomSeed = 123L;  // ou System.nanoTime() si tu veux du “vrai random”
    private String cfgMapId = null;     // null = aléatoire


    /**
     * Constructeur privé pour respecter le patron Singleton.
     * 
     * @param stage Fenêtre principale passée depuis l'application JavaFX
     */
    private SceneManager(Stage stage) {
        this.primaryStage = stage;
        this.primaryStage.setResizable(false); 

        // Charger la police Orbitron depuis resources/fonts
        // Charger la police Orbitron depuis resources/fonts
        var url = getClass().getResource("/fonts/Orbitron-Regular.ttf");
        if (url != null) {
            retroFont = Font.loadFont(url.toExternalForm(), 24);
        }
        if (retroFont == null) {
            // Fallback si la font ne charge pas (très important)
            retroFont = Font.font("System", 24);
        }
    }

        private static TeamColor parseColor(String s) {
        return switch (s) {
            case "Rouge" -> TeamColor.RED;
            case "Bleu" -> TeamColor.BLUE;
            case "Vert" -> TeamColor.GREEN;
            case "Jaune" -> TeamColor.YELLOW;
            default -> throw new IllegalArgumentException("Couleur inconnue: " + s);
        };
    }

    private static Difficulty parseDifficulty(String s) {
        return switch (s) {
            case "Facile" -> Difficulty.EASY;
            case "Moyen" -> Difficulty.MEDIUM;
            case "Difficile" -> Difficulty.HARD;
            default -> throw new IllegalArgumentException("Difficulté inconnue: " + s);
        };
    }

    /**
     * Retourne l'instance unique de SceneManager.
     * Si elle n'existe pas encore, elle est créée.
     * 
     * @param stage Fenêtre principale du jeu
     * @return Instance de SceneManager
     */
    public static SceneManager getInstance(Stage stage) {
        if (instance == null) {
            instance = new SceneManager(stage);
        }
        return instance;
    }

    // Reprendre une partie existante (pause)
    public void showGameScene() {
        if (currentGameScene == null) {
            // si on n’a pas de partie, on renvoie au menu de start
            showStartMenu();
            return;
        }
        primaryStage.setScene(currentGameScene.getScene());
    }

    // Lancer une nouvelle partie avec une config
    public void showGameScene(GameConfig config) {
        currentGameScene = new GameScene(this, config);
        primaryStage.setScene(currentGameScene.getScene());
    }



    /**
     * Crée et retourne un bouton JavaFX avec un style néon rétro.
     * <p>
     * Le bouton utilise une police rétro, un fond transparent,
     * une bordure et un texte cyan, ainsi qu’un effet lumineux
     * jaune au survol de la souris.
     * <p>
     * Cette méthode centralise la création des boutons afin
     * d’assurer une cohérence visuelle dans toutes les scènes
     * du jeu.
     *
     * @param text le texte à afficher sur le bouton
     * @return un bouton stylisé prêt à être utilisé
     */
    private Button createNeonButton(String text) {
        Button btn = new Button(text);
        btn.setFont(retroFont != null ? retroFont : Font.font("System", 24));
        btn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: cyan;" +
            "-fx-border-color: cyan;" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 5;" +
            "-fx-padding: 10 20 10 20;"
        );

        // effet néon jaune au survol
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: yellow;" +
            "-fx-border-color: yellow;" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 5;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-effect: dropshadow(gaussian, yellow, 10, 0.5, 0, 0);"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: cyan;" +
            "-fx-border-color: cyan;" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 5;" +
            "-fx-padding: 10 20 10 20;"
        ));

        return btn;
    }


       /**
    * Applique un style "néon/rétro" à un ComboBox, quel que soit le type de ses éléments.
    * <p>
    * Ce style comprend :
    * <ul>
    *     <li>Police rétro/futuriste ("Courier New")</li>
    *     <li>Texte cyan</li>
    *     <li>Bordure cyan avec coins arrondis</li>
    *     <li>Fond noir</li>
    *     <li>Effet au survol : la bordure devient jaune</li>
    *     <li>Liste déroulante stylisée avec fond noir et texte cyan</li>
    * </ul>
    * <p>
    * Cette méthode est générique, ce qui permet de l'appliquer à un ComboBox contenant
    * n'importe quel type (String, Integer, etc.).
    * 
    * @param <T> Le type des éléments contenus dans le ComboBox
    * @param box Le ComboBox à styliser
    */
    private <T> void styleComboBox(ComboBox<T> box) {
       box.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 24px;" +
            "-fx-background-color: black;" +
            "-fx-border-color: cyan;" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 5;" +
            "-fx-text-fill: cyan;"
        );

        box.setOnMouseEntered(e -> box.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 24px;" +
            "-fx-background-color: black;" +
            "-fx-border-color: yellow;" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 5;" +
            "-fx-text-fill: cyan;"
        ));

        box.setOnMouseExited(e -> box.setStyle(
            "-fx-font-family: 'Courier New';" +
            "-fx-font-size: 24px;" +
            "-fx-background-color: black;" +
            "-fx-border-color: cyan;" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 5;" +
            "-fx-text-fill: cyan;"
        ));

        box.setCellFactory(lv -> new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
            
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    setTextFill(Color.CYAN);
                
                    // Style par défaut (jamais jaune)
                    setStyle(
                        "-fx-background-color: black;" +
                        "-fx-border-color: transparent;"
                    );
                
                    // Jaune UNIQUEMENT au survol
                    setOnMouseEntered(e -> setStyle(
                        "-fx-background-color: black;" +
                        "-fx-border-color: yellow;" +
                        "-fx-border-width: 2;"
                    ));
                
                    setOnMouseExited(e -> setStyle(
                        "-fx-background-color: black;" +
                        "-fx-border-color: transparent;"
                    ));
                }
            }
        });
 
        box.setButtonCell(box.getCellFactory().call(null));
    }


    /**
     * Affiche la scène principale du jeu Liquid War.
     *
     * <p>La scène comprend :</p>
     * <ul>
     *     <li>Un titre "Liquid War" en police rétro/futuriste et couleur violet moyen</li>
     *     <li>Quatre boutons verticaux stylisés néon :
     *         <ul>
     *             <li>"Jouer" : ouvre la scène de configuration de la partie</li>
     *             <li>"Options" : ouvre le menu des options</li>
     *             <li>"Aide" : affiche les règles du jeu</li>
     *             <li>"Quitter" : ferme le jeu</li>
     *         </ul>
     *     </li>
     * </ul>
     *
     * <p>La mise en page utilise un VBox centré avec un espacement vertical et un fond en dégradé noir.</p>
    */
    public void showMainMenu() {
        SoundManager.getInstance().playMenuMusic();
        VBox menuBox = new VBox(40);
        menuBox.setStyle("-fx-alignment: center; -fx-background-color: linear-gradient(to bottom, #000000ff, #000000ff); -fx-padding: 50;");

        Label title = new Label("Liquid War");
        title.setFont(Font.font("Orbitron", 80)); 
        title.setTextFill(Color.MEDIUMORCHID);

        Button playBtn = createNeonButton("Jouer");
        Button optionsBtn = createNeonButton("Options");
        Button helpBtn = createNeonButton("Aide");
        Button quitBtn = createNeonButton("Quitter");

        playBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
            showStartMenu();
        });
        
        optionsBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
            showOptionsMenu();
        });
        
        helpBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
            showHelpScene();
        });
        
        quitBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
            primaryStage.close();
        });

        menuBox.getChildren().addAll(title, playBtn, optionsBtn, helpBtn, quitBtn);

        Scene scene = new Scene(menuBox, 1300, 800);
        
        primaryStage.setScene(scene);
        primaryStage.show();
    }

       /**
    * Affiche la scène de configuration de la partie.
    *
    * Cette scène permet au joueur de :
    * <ul>
    *   <li>Choisir le nombre de joueurs (2, 3 ou 4)</li>
    *   <li>Activer ou non le mode Local (uniquement pour 2 joueurs)</li>
    *   <li>Configurer chaque joueur actif :
    *       <ul>
    *           <li>Couleur unique par joueur</li>
    *           <li>Indication visuelle du joueur local (étoile jaune)</li>
    *       </ul>
    *   </li>
    *   <li>Sélectionner la carte (Carte 1 à 4 ou Aléatoire)</li>
    *   <li>Sélectionner la difficulté (Facile, Moyen, Difficile)</li>
    *   <li>Démarrer la partie ou revenir au menu principal</li>
    * </ul>
    *
    * <p>
    * Comportements dynamiques :
    * <ul>
    *   <li>Le bouton "Local" est activable uniquement lorsque 2 joueurs sont sélectionnés</li>
    *   <li>Lorsque le mode Local est actif, le joueur 2 est marqué par une étoile jaune</li>
    *   <li>Les joueurs non utilisés sont automatiquement grisés et désactivés</li>
    *   <li>Chaque couleur choisie par un joueur devient indisponible pour les autres</li>
    * </ul>
    * 
    *
    * <p>
    * Cette scène utilise un style rétro/futuriste cohérent avec le reste du jeu
    * (police rétro, bordures cyan, survol jaune).
    * </p>
    */
    public void showStartMenu() {
        if (!SoundManager.getInstance().isEnabled()) {
            SoundManager.getInstance().playMenuMusic();
        }   
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #000000, #0a0a0a); -fx-padding: 30;");

        Label title = new Label("Configurer la partie");
        title.setFont(Font.font(retroFont.getFamily(), 60));
        title.setTextFill(Color.CYAN);
        title.setAlignment(Pos.CENTER);
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        VBox centerBox = new VBox(25);
        centerBox.setAlignment(Pos.CENTER);

        HBox playersRow = new HBox(20);
        playersRow.setAlignment(Pos.CENTER);

        Label playersLabel = new Label("Nombre de joueurs :");
        playersLabel.setFont(retroFont);
        playersLabel.setTextFill(Color.CYAN);

        ComboBox<Integer> numPlayersBox = new ComboBox<>();
        numPlayersBox.getItems().addAll(2, 3, 4);
        numPlayersBox.setValue(4);
        styleComboBox(numPlayersBox);

        Button localBtn = createNeonButton("Local");
        localBtn.setDisable(true); 
        numPlayersBox.setOnAction(e -> localBtn.setDisable(numPlayersBox.getValue() != 2));
        playersRow.getChildren().addAll(playersLabel, numPlayersBox, localBtn);

        VBox colorsBox = new VBox(10);
        colorsBox.setAlignment(Pos.CENTER);

        List<ComboBox<String>> playerColorBoxes = new ArrayList<>();
        List<Label> playerStars = new ArrayList<>();

        for (int i = 1; i <= 4; i++) {
            HBox row = new HBox(15);
            row.setAlignment(Pos.CENTER);

            Label starLabel = new Label(i == 1 ? "★ J1" : "  "); // étoile jaune pour joueur 1
            starLabel.setTextFill(i == 1 ? Color.YELLOW : Color.GRAY);
            starLabel.setFont(Font.font(retroFont.getName(), 24));

            Label nameLabel = new Label("Joueur " + i + " :");
            nameLabel.setFont(retroFont);
            nameLabel.setTextFill(Color.CYAN);

            ComboBox<String> colorBox = new ComboBox<>();
            colorBox.getItems().addAll("Rouge", "Bleu", "Vert", "Jaune");
            colorBox.setValue("Rouge");
            styleComboBox(colorBox);

            if (i > 2) {
                colorBox.setDisable(true); // inactif par défaut si moins de joueurs
            }

            playerStars.add(starLabel);
            playerColorBoxes.add(colorBox);
            row.getChildren().addAll(starLabel, nameLabel, colorBox);
            colorsBox.getChildren().add(row);
        }

            final boolean[] localEnabled = {false};



        localBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
            localEnabled[0] = !localEnabled[0];
        
            if (localEnabled[0]) {
                playerStars.get(1).setText("★ J2");          // étoile devant J2
                playerStars.get(1).setTextFill(Color.YELLOW);
                playerStars.get(1).setVisible(true);         // visible même si grisé
                playerStars.get(1).setOpacity(1.0);
            } else {
                playerStars.get(1).setVisible(false);        // cache l’étoile
            }
        });

        // Met à jour les étoiles et les menus couleur selon le nombre de joueurs et le mode local
        numPlayersBox.setOnAction(e -> {
            int numPlayers = numPlayersBox.getValue();

            for (int i = 0; i < 4; i++) {
                playerColorBoxes.get(i).setDisable(i >= numPlayers);
                playerStars.get(i).setTextFill(i == 0 || (localBtn.isDisable() == false && i == 1) ? Color.YELLOW : Color.GRAY);
            }
            localBtn.setDisable(numPlayers != 2);
        });

        HBox mapRow = new HBox(15);
        mapRow.setAlignment(Pos.CENTER);
        Label mapLabel = new Label("Carte :");
        mapLabel.setFont(retroFont);
        mapLabel.setTextFill(Color.CYAN);

        ComboBox<String> mapBox = new ComboBox<>();
        mapBox.getItems().addAll("Vide", "Labyrinthe", "Arène", "Symétrique","Artistique", "Aléatoire");
        mapBox.setValue("Aléatoire");
        styleComboBox(mapBox);

        mapRow.getChildren().addAll(mapLabel, mapBox);

        HBox difficultyRow = new HBox(15);
        difficultyRow.setAlignment(Pos.CENTER);
        Label difficultyLabel = new Label("Difficulté :");
        difficultyLabel.setFont(retroFont);
        difficultyLabel.setTextFill(Color.CYAN);

        ComboBox<String> difficultyBox = new ComboBox<>();
        difficultyBox.getItems().addAll("Facile", "Moyen", "Difficile");
        difficultyBox.setValue("Moyen");
        styleComboBox(difficultyBox);

        difficultyRow.getChildren().addAll(difficultyLabel, difficultyBox);

        centerBox.getChildren().addAll(playersRow, colorsBox, mapRow, difficultyRow);
        root.setCenter(centerBox);

        HBox bottomRow = new HBox(600); 
        bottomRow.setAlignment(Pos.CENTER);
        Button backBtn = createNeonButton("Retour");
        Button startBtn = createNeonButton("Démarrer");

        backBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
<<<<<<< HEAD
            showMainMenu();
        });
=======
            showMainMenu();});
>>>>>>> c3377574cf1aaf2916b9ffe32c58bbf79daa6dd7
        startBtn.setOnAction(e -> {
            int numPlayers = numPlayersBox.getValue();

            // local uniquement si 2 joueurs ET bouton local activé
            boolean local = (numPlayers == 2) && localEnabled[0];

            // mapId
            String mapChoice = mapBox.getValue();
            String mapId = "Aléatoire".equals(mapChoice) ? null : mapChoice;

            // difficulté globale pour les IA
            GameConfig.Difficulty aiDiff = parseDifficulty(difficultyBox.getValue());

            // Check couleurs uniques (sinon ton GameFactory va faire n’importe quoi côté controllers)
            Set<TeamColor> used = new HashSet<>();
            for (int i = 0; i < numPlayers; i++) {
                TeamColor c = parseColor(playerColorBoxes.get(i).getValue());
                if (!used.add(c)) {
                    Alert a = new Alert(Alert.AlertType.ERROR);
                    a.setTitle("Configuration invalide");
                    a.setHeaderText("Deux joueurs ont la même couleur");
                    a.setContentText("Chaque joueur doit avoir une couleur différente.");
                    a.showAndWait();
                    return;
                }
            }

            // ---- Build GameConfig via ton Builder ----
            List<GameConfig.PlayerConfig> pcs = new ArrayList<>();

            // J1 = humain souris (ton design actuel)
            TeamColor c1 = parseColor(playerColorBoxes.get(0).getValue());
            pcs.add(GameConfig.PlayerConfig.human(c1, GameConfig.ControlScheme.MOUSE));

            // J2..Jn
            for (int i = 2; i <= numPlayers; i++) {
                TeamColor ci = parseColor(playerColorBoxes.get(i - 1).getValue());

                if (i == 2 && local) {
                    // joueur 2 local = humain clavier
                    pcs.add(GameConfig.PlayerConfig.human(ci, GameConfig.ControlScheme.KEYS));
                } else {
                    // sinon IA
                    pcs.add(GameConfig.PlayerConfig.ai(ci, aiDiff));
                }
            }

            GameConfig config = GameConfig.builder()
                .width(cfgWidth)
                .height(cfgHeight)
                .mapId(mapId)
                .particlesPerPlayer(cfgParticlesPerPlayer)
                .randomSeed(cfgRandomSeed)
                .localMultiplayer(local)
                .soundEnabled(cfgSoundEnabled)
                .setPlayers(pcs)   // ← ton helper prévu pour “slots” J1..J4
                .build();
            SoundManager.getInstance().playButtonClick();
            SoundManager.getInstance().stopMusic();
            showGameScene(config);
            SoundManager.getInstance().playGameMusic(); 
        });


        bottomRow.getChildren().addAll(backBtn, startBtn);
        root.setBottom(bottomRow);

        Scene scene = new Scene(root, 1300, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }


        /**
     * Affiche le menu Options du jeu.
     * <p>
     * Cette scène permet au joueur de configurer :
     * <ul>
     *     <li>La taille de la carte : Petite, Moyenne ou Grande</li>
     *     <li>L'activation du son : Activer ou Désactiver</li>
     * </ul>
     * Le titre est affiché en haut de la scène, centré et en police rétro/futuriste.
     * Les ComboBox sont stylées pour correspondre aux boutons néon du jeu.
     * Les boutons "Appliquer" et "Retour" sont placés en bas, côte à côte et centrés.
     * Le bouton "Appliquer" devient grisé une fois cliqué pour indiquer que les paramètres ont été appliqués.
     */
    public void showOptionsMenu() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: black; -fx-padding: 20;");

        Label title = new Label("Options");
        title.setFont(Font.font(retroFont.getFamily(), 60));
        title.setTextFill(Color.CYAN);
        title.setAlignment(Pos.CENTER);
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        VBox centerBox = new VBox(30);
        centerBox.setAlignment(Pos.CENTER);

        HBox sizeRow = new HBox(20);
        sizeRow.setAlignment(Pos.CENTER);
        Label sizeLabel = new Label("Taille de la carte :");
        sizeLabel.setFont(retroFont);
        sizeLabel.setTextFill(Color.CYAN);

        ComboBox<String> sizeBox = new ComboBox<>();
        sizeBox.getItems().addAll("Petite", "Moyenne", "Grande");
        sizeBox.setValue("Grande");
        styleComboBox(sizeBox); 
        sizeRow.getChildren().addAll(sizeLabel, sizeBox);
        String sizeChoice = sizeBox.getValue();
        switch (sizeChoice) {
            case "Petite":
                currentGameScene.setCellSize(2); 
                break;
            case "Moyenne":
                currentGameScene.setCellSize(4);
                break;      
            case "Grande":
                currentGameScene.setCellSize(6);
                break;
        }
        HBox soundRow = new HBox(20);
        soundRow.setAlignment(Pos.CENTER);
        Label soundLabel = new Label("Son :");
        soundLabel.setFont(retroFont);
        soundLabel.setTextFill(Color.CYAN);

        ComboBox<String> soundBox = new ComboBox<>();
        soundBox.getItems().addAll("Activer", "Désactiver");
        soundBox.setValue("Activer");
        styleComboBox(soundBox);
        soundRow.getChildren().addAll(soundLabel, soundBox);

        centerBox.getChildren().addAll(sizeRow, soundRow);
        root.setCenter(centerBox);

        HBox bottomRow = new HBox(35);
        bottomRow.setAlignment(Pos.CENTER);

        Button applyBtn = createNeonButton("Appliquer");
        Button backBtn = createNeonButton("Retour");

        applyBtn.setOnAction(e -> {
            // Son
            cfgSoundEnabled = "Activer".equals(soundBox.getValue());

            SoundManager.getInstance().playButtonClick();
            
            String soundChoice = soundBox.getValue();
            boolean soundEnabled = soundChoice.equals("Activer");
            SoundManager.getInstance().setEnabled(soundEnabled);

            applyBtn.setDisable(true);
        });

        backBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
            showMainMenu();
        });

        bottomRow.getChildren().addAll(applyBtn, backBtn);
        root.setBottom(bottomRow);

        Scene scene = new Scene(root, 1300, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Affiche la scène Aide/Règles du jeu.
     *
     * <p>La scène contient :</p>
     * <ul>
     *     <li>Un titre "Règles du jeu" centré et en police rétro/futuriste</li>
     *     <li>Le texte explicatif du jeu et des conseils stratégiques</li>
     *     <li>Un bouton "Retour" pour revenir au menu principal</li>
     * </ul>
     *
     * <p>Le fond est noir, le texte est gris clair et le bouton utilise le style néon du jeu.</p>
     */
    public void showHelpScene() {
        VBox root = new VBox(90);
        root.setStyle("-fx-background-color: black; -fx-padding: 20;");
        root.setAlignment(Pos.CENTER);


        Label title = new Label("Règles du jeu");
        title.setFont(Font.font(retroFont.getFamily(), 60));
        title.setTextFill(Color.CYAN);

        Label rules = new Label(
        "Liqui War est un jeu stratégique et rapide où chaque joueur contrôle une armée de particules colorées.\n" +
        "L'objectif est de conquérir toutes les particules adverses en utilisant des tactiques intelligentes et des mouvements rapides.\n\n" +
        "Comment jouer :\n" +
        "1. Choisir le nombre de joueurs : une partie peut se jouer seul ou à deux joueurs en local.\n" +
        "2. Sélectionner les couleurs : chaque joueur choisit une couleur pour ses particules.\n" +
        "3. Choisir la carte : sélectionnez une carte spécifique ou laissez le jeu choisir aléatoirement.\n" +
        "4. Déplacement des particules : elles se déplacent automatiquement vers les cibles de leur équipe.\n" +
        "5. Combat : les particules attaquent automatiquement les ennemis proches. Concentrez vos forces pour submerger l’adversaire.\n" +
        "6. Fin de la partie : la partie se termine lorsqu’une équipe contrôle toutes les particules. Le vainqueur est affiché avec sa couleur et le temps écoulé.\n\n" +
        "Astuce stratégique : surveillez la répartition de vos particules et adaptez vos mouvements selon la carte et les positions ennemies.\n" +
        "Utilisez le menu Options pour ajuster la taille de la carte ou le son selon vos préférences."
        );
        rules.setFont(retroFont);
        rules.setTextFill(Color.LIGHTGRAY);
        rules.setWrapText(true);

        Button backBtn = createNeonButton("Retour");
        backBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
            showMainMenu();
        });

        root.getChildren().addAll(title, rules, backBtn);

        Scene scene = new Scene(root, 1300, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

        /**
     * Affiche la scène de pause du jeu.
     *
     * <p>La scène contient :</p>
     * <ul>
     *     <li>Un fond noir et un espacement autour des éléments</li>
     *     <li>Deux boutons néon centrés horizontalement :
     *         <ul>
     *             <li>"Reprendre" : pour reprendre la partie (action à définir)</li>
     *             <li>"Retour au menu" : pour revenir au menu principal</li>
     *         </ul>
     *     </li>
     * </ul>
     *
     * <p>Les boutons sont espacés de 20 pixels et utilisent le style néon/rétro du jeu.</p>
     */
    public void showPauseScene() {
        HBox root = new HBox(20);
        root.setStyle("-fx-background-color: black; -fx-padding: 20;");
        root.setAlignment(javafx.geometry.Pos.CENTER);

        Button resumeBtn = createNeonButton("Reprendre");
        Button menuBtn = createNeonButton("Retour au menu");

            // Reprendre la partie en cours
        resumeBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
            currentGameScene.resumeSimulation();
            primaryStage.setScene(currentGameScene.getScene());
        });
        
        menuBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
            SoundManager.getInstance().stopMusic(); // ← Arrêter musique jeu
            currentGameScene = null;
            showMainMenu();
        });

        root.getChildren().addAll(resumeBtn, menuBtn);

        Scene scene = new Scene(root, 1300, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

     /**
     * Affiche la scène de fin de partie.
     *
     * <p>La scène affiche :</p>
     * <ul>
     *     <li>Un titre "Partie terminée"</li>
     *     <li>Le nom du joueur vainqueur avec sa couleur</li>
     *     <li>Le temps écoulé de la partie</li>
     *     <li>Deux boutons : "Retour au menu" et "Rejouer"</li>
     * </ul>
     *
     * <p>Le fond est noir, le texte est coloré selon le thème néon/rétro du jeu.</p>
     *
     * @param winner Nom du joueur vainqueur
     * @param color Couleur associée au vainqueur
     * @param time Temps écoulé affiché sous forme de chaîne
     */
    public void showEndGameScene(String winner, Color color, String time) {
        VBox root = new VBox(10);
        root.setStyle("-fx-background-color: black; -fx-padding: 20;");
        root.setAlignment(javafx.geometry.Pos.CENTER);

        Label title = new Label("Partie terminée");
        title.setFont(Font.font(retroFont.getName(), 36));
        title.setTextFill(Color.CYAN);

        Label winnerLabel = new Label("Vainqueur : " + winner);
        winnerLabel.setFont(Font.font(retroFont.getName(), 24));
        winnerLabel.setTextFill(color);

        Label timeLabel = new Label("Temps : " + time);
        timeLabel.setFont(Font.font(retroFont.getName(), 18));
        timeLabel.setTextFill(Color.LIGHTGRAY);

        HBox buttonsRow = new HBox(10);
        buttonsRow.setAlignment(javafx.geometry.Pos.CENTER);
        Button backBtn = createNeonButton("Retour au menu");
        Button replayBtn = createNeonButton("Rejouer");
        backBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
            showMainMenu();
        });
        
        replayBtn.setOnAction(e -> {
            SoundManager.getInstance().playButtonClick();
            showStartMenu();
        });
        buttonsRow.getChildren().addAll(backBtn, replayBtn);

        root.getChildren().addAll(title, winnerLabel, timeLabel, buttonsRow);

        Scene scene = new Scene(root, 1300, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
