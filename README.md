# NANTHAGOPALAN-TALBI-projet-cpoo5-25-26

# Liquid War — Projet L3 Informatique

**Année universitaire** : 2025-2026  
**Langage** : Java 21  
**Framework graphique** : JavaFX  
**Build system** :  Gradle

## Auteurs : TALBI ANIS - Nanthagopalan Thanus 
Projet réalisé en **binôme**.


##  Table des matières

- [Description](#description)
- [Structure du projet](#structure-du-projet)
- [Installation et compilation](#installation-et-compilation)
- [Fonctionnalités implémentées](#fonctionnalités-implémentées)
- [Choix techniques](#choix-techniques)
- [Problèmes connus et limitations](#difficultées-rencontrées)
- [Amélioration futures](#amélioration-futures)

##  Description

Liquid War est un jeu de stratégie en temps réel où chaque joueur contrôle une armée de particules "fluides" qui se déplacent automatiquement vers un curseur contrôlé par le joueur. Les particules suivent un algorithme de plus court chemin par gradient et peuvent attaquer les particules ennemies ou partager leur énergie avec leurs alliées.

Le but du jeu est de convertir toutes les particules adverses à sa couleur en les attaquant jusqu'à épuisement de leur énergie.
**Caractéristiques principales :**
- Simulation physique fluide avec gradient de champ
- Support de 2 à 4 joueurs simultanés (local)
- IA configurables (aléatoire, statique)
- Calcul parallèle des gradients (threads virtuels Java 21)
- Interface graphique JavaFX avec effets sonores

---

## Structure du projet 
anis@PcAnis:~/Bureau/nanthagopalan-talbi-projet-cpoo5-25-26$ tree
```bash
.
├── app
│   ├── build
│   │   ├── classes
│   │   │   └── java
│   │   │       └── main
│   │   │           └── game
│   │   │               ├── audio
│   │   │               │   └── SoundManager.class
│   │   │               ├── controller
│   │   │               │   ├── FixedTargetAI.class
│   │   │               │   ├── HumanPointerController.class
│   │   │               │   ├── HunterTargetAI.class
│   │   │               │   ├── KeyboardTargetController$1.class
│   │   │               │   ├── KeyboardTargetController.class
│   │   │               │   ├── RandomTargetAI.class
│   │   │               │   └── TargetController.class
│   │   │               ├── logic
│   │   │               │   ├── GameConfig$Builder.class
│   │   │               │   ├── GameConfig$ControlScheme.class
│   │   │               │   ├── GameConfig$Difficulty.class
│   │   │               │   ├── GameConfig$PlayerConfig.class
│   │   │               │   ├── GameConfig$PlayerKind.class
│   │   │               │   ├── GameConfig.class
│   │   │               │   ├── GameFactory$1.class
│   │   │               │   ├── GameFactory.class
│   │   │               │   ├── GameLoop.class
│   │   │               │   ├── GameState.class
│   │   │               │   ├── GameStep.class
│   │   │               │   ├── MapFactory$MapPreset.class
│   │   │               │   └── MapFactory.class
│   │   │               ├── model
│   │   │               │   ├── GameMap.class
│   │   │               │   ├── GameRules.class
│   │   │               │   ├── GradientCalculator.class
│   │   │               │   ├── Particule.class
│   │   │               │   ├── Player.class
│   │   │               │   ├── TeamColor.class
│   │   │               │   ├── Tile.class
│   │   │               │   └── TileType.class
│   │   │               └── view
│   │   │                   ├── GameScene$1.class
│   │   │                   ├── GameScene$2.class
│   │   │                   ├── GameScene.class
│   │   │                   ├── Main.class
│   │   │                   ├── SceneManager$1.class
│   │   │                   └── SceneManager.class
│   │   ├── generated
│   │   │   └── sources
│   │   │       ├── annotationProcessor
│   │   │       │   └── java
│   │   │       │       └── main
│   │   │       └── headers
│   │   │           └── java
│   │   │               └── main
│   │   ├── resources
│   │   │   └── main
│   │   │       ├── fonts
│   │   │       │   └── Orbitron-Regular.ttf
│   │   │       └── sounds
│   │   │           ├── music
│   │   │           │   ├── game.wav
│   │   │           │   ├── menuGOF.wav
│   │   │           │   └── menu.wav
│   │   │           └── sfx
│   │   │               ├── click.wav
│   │   │               ├── convert.wav
│   │   │               └── victory.wav
│   │   └── tmp
│   │       └── compileJava
│   │           ├── compileTransaction
│   │           │   ├── backup-dir
│   │           │   └── stash-dir
│   │           │       ├── GameFactory$1.class.uniqueId1
│   │           │       ├── GameFactory.class.uniqueId4
│   │           │       ├── GameLoop.class.uniqueId3
│   │           │       ├── GameRules.class.uniqueId2
│   │           │       ├── GameStep$AttackPlan.class.uniqueId0
│   │           │       └── GameStep.class.uniqueId5
│   │           └── previous-compilation-data.bin
│   ├── build.gradle
│   └── src
│       ├── main
│       │   ├── java
│       │   │   └── game
│       │   │       ├── audio
│       │   │       │   └── SoundManager.java
│       │   │       ├── controller
│       │   │       │   ├── FixedTargetAI.java
│       │   │       │   ├── HumanPointerController.java
│       │   │       │   ├── HunterTargetAI.java
│       │   │       │   ├── KeyboardTargetController.java
│       │   │       │   ├── RandomTargetAI.java
│       │   │       │   └── TargetController.java
│       │   │       ├── logic
│       │   │       │   ├── GameConfig.java
│       │   │       │   ├── GameFactory.java
│       │   │       │   ├── GameLoop.java
│       │   │       │   ├── GameState.java
│       │   │       │   ├── GameStep.java
│       │   │       │   └── MapFactory.java
│       │   │       ├── model
│       │   │       │   ├── GameMap.java
│       │   │       │   ├── GameRules.java
│       │   │       │   ├── GradientCalculator.java
│       │   │       │   ├── Particule.java
│       │   │       │   ├── Player.java
│       │   │       │   ├── TeamColor.java
│       │   │       │   ├── Tile.java
│       │   │       │   └── TileType.java
│       │   │       └── view
│       │   │           ├── GameScene.java
│       │   │           ├── Main.java
│       │   │           └── SceneManager.java
│       │   └── resources
│       │       ├── fonts
│       │       │   └── Orbitron-Regular.ttf
│       │       └── sounds
│       │           ├── music
│       │           │   ├── game.wav
│       │           │   ├── menuGOF.wav
│       │           │   └── menu.wav
│       │           └── sfx
│       │               ├── click.wav
│       │               ├── convert.wav
│       │               └── victory.wav
│       └── test
│           ├── java
│           │   └── game
│           │       ├── controller
│           │       ├── logic
│           │       │   ├── GameFactoryTest.java
│           │       │   ├── GameLoopTest.java
│           │       │   └── GameStepTest.java
│           │       ├── model
│           │       │   ├── GameMapTest.java
│           │       │   ├── GradientCalculatorTest.java
│           │       │   ├── ParticuleTest.java
│           │       │   ├── PlayerTest.java
│           │       │   └── TileTest.java
│           │       └── view
│           └── resources
├── build
│   └── reports
│       ├── configuration-cache
│       │   ├── 12t9qs9xjw1kxs8ybx860nalh
│       │   │   └── 11igpzqsehxibyvebs7s64iey
│       │   │       └── configuration-cache-report.html
│       │   ├── 3vie9qnczdrtgzpkpzlak86bv
│       │   │   ├── 3p32lxhkxgyp2gatbunkad3tc
│       │   │   │   └── configuration-cache-report.html
│       │   │   ├── 5j4av05ljwuc3dxej2xy03qfe
│       │   │   │   └── configuration-cache-report.html
│       │   │   ├── 90a8uqdq59uanmy5qm5qms11k
│       │   │   │   └── configuration-cache-report.html
│       │   │   └── ew2n76botm3r5cdsp2f7qx8xl
│       │   │       └── configuration-cache-report.html
│       │   ├── 4cpdvri27woicjqx6hn1afazy
│       │   │   ├── 6fuvt3nkr2mjmpg1ljh010j2l
│       │   │   │   └── configuration-cache-report.html
│       │   │   └── 8u9q40vps9y3h0hk8g5nmlgwi
│       │   │       └── configuration-cache-report.html
│       │   ├── 8xa4b6f02gyfibotljtupm072
│       │   │   └── 91rf8knfd9i4x9fgfwhc6b9nl
│       │   │       └── configuration-cache-report.html
│       │   ├── b2pnb29pkhvcby4gvy14tei2i
│       │   │   └── 8c0cst6vrvj05tkpdrziauk98
│       │   │       └── configuration-cache-report.html
│       │   ├── bh7l5upggl54pzkfx2iebsp72
│       │   │   └── 287y4hmwwstdb62wxxibyagk7
│       │   │       └── configuration-cache-report.html
│       │   ├── ci970i4w2pr17zth51wvybx52
│       │   │   └── 3doen0mvp28abebapni41e0r5
│       │   │       └── configuration-cache-report.html
│       │   └── e80ymbj0uw9ehebnjkwxqc62l
│       │       ├── 4an3z109v2ivb8uo0zfwy28s6
│       │       │   └── configuration-cache-report.html
│       │       ├── 67xkhn3lnq9smofqgeyl8s9p3
│       │       │   └── configuration-cache-report.html
│       │       ├── 9air7jralxjxuarsyovp8nk7x
│       │       │   └── configuration-cache-report.html
│       │       └── bmia3jw2uf6v89zqwerki56yt
│       │           └── configuration-cache-report.html
│       └── problems
│           └── problems-report.html
├── gradle
│   ├── libs.versions.toml
│   └── wrapper
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── gradle.properties
├── gradlew
├── gradlew.bat
├── mon_projet.bundle
├── README.md
└── settings.gradle

82 directories, 114 files
```
---

## Installation et compilation  

Avant de commencer, assurez-vous d'avoir installé :

- **Java JDK 21** ou supérieur
  - Vérification : `java -version` et `javac -version`
- **Git** pour cloner le projet
  - Vérification : `git --version`
- **Gradle 8.0+** (optionnel, le wrapper Gradle est inclus)
  - Le projet inclut `gradlew` (Linux/Mac) et `gradlew.bat` (Windows)

### Cloner le projet depuis GitLab : 

- Cloner avec SSH : 
git clone git@moule.informatique.univ-paris-diderot.fr:bin-me-26/nanthagopalan-talbi-projet-cpoo5-25-26.git

- Ou avec HTTPS  : 
git clone  https://moule.informatique.univ-paris-diderot.fr/bin-me-26/nanthagopalan-talbi-projet-cpoo5-25-26.git

- Entrer dans le répertoire du projet
cd ./nanthagopalan-talbi-projet-cpoo5-25-26

### Compilation du projet : 

- Le projet utilise **Gradle** avec le wrapper inclus (`gradlew`), ce qui signifie que vous n'avez **pas besoin d'installer Gradle** manuellement.

##### **Sur Linux / macOS**

```bash
# Compiler le projet
./gradlew build

# Compiler sans exécuter les tests (plus rapide)
./gradlew build -x test

# Nettoyer et recompiler
./gradlew clean build

# Générer la javadoc : 
./gradlew  javadoc
xdg-open app/build/docs/javadoc/index.html

```

##### **Sur Windows**

 Compiler le projet : 
gradlew.bat build

 Compiler sans exécuter les tests : 
gradlew.bat build -x test

 Nettoyer et recompiler :
gradlew.bat clean build

> **Sortie attendue** : La compilation réussie affiche `BUILD SUCCESSFUL` et génère les fichiers compilés dans `build/classes/`.


###  Exécution du jeu

#### **Lancer le jeu avec Gradle**

##### **Linux / macOS**
```bash
./gradlew run
```

##### **Windows**
```cmd
gradlew.bat run
```

####

---
##  Fonctionnalités implémentées

### Priorité 1-3 (Fonctionnalités de base) 

-  **Algorithme de calcul du gradient** (`GradientCalculator.java`)
  - Implémentation BFS (Breadth-First Search) conforme à l'énoncé
  - Calcul des distances depuis la cible de chaque équipe

-  **Application des règles de déplacement** (`GameStep.java`)
  - Respect strict des 7 règles de l'énoncé :
    1. Direction principale libre → déplacement
    2. Bonne direction libre → déplacement
    3. Direction acceptable libre → déplacement
    4. Direction principale ennemie → attaque
    5. Bonne direction ennemie → attaque
    6. Direction principale alliée → transfert d'énergie
    7. Sinon → rien
  - Ordre déterministe des particules (tri par position) pour stabilité des tests ( peut être problématique sur l'execution de l'algorithme)
  - Conservation garantie : nombre de particules constant, énergie totale conservée

-  **Interface graphique complète** (JavaFX)
  - Contrôle du curseur à la souris
  - Affichage en temps réel à 60 FPS
  - Effets sonores : musique de fond, son de victoire, son de conversion
  - Support de cartes personnalisées avec obstacles

### Priorité 4-5 (IA et multijoueur) 

-  **Joueurs contrôlés par IA**
  - `RandomAIController` : Déplacement aléatoire de la cible
  - `StaticController` : Cible fixe (utile pour les tests)

-  **Multi-joueur local**
  - 2 à 4 joueurs simultanés
  - Contrôles configurables :
    - Joueur 1 : Souris
    - Joueur 2 : Flèches directionnelles (↑↓←→)
    - Joueur 3 : ordinateur
    - Joueur 4 : ordinateur 

### Priorité 6 (Optimisations multithreadées) 

-  **Calcul parallèle des gradients**
  - Utilisation de threads virtuels Java 21 (`Executors.newVirtualThreadPerTaskExecutor()`)
  - Chaque gradient est calculé dans son propre thread
  - `ConcurrentHashMap` pour stockage thread-safe des résultats
  - Gain de performance mesuré : ~2-4× plus rapide selon le nombre de joueurs
  - Aucun conflit de données (chaque gradient travaille sur sa propre matrice)

-  **Séparation simulation / rendu**
  - Thread de simulation indépendant : 60 ticks par seconde (logique du jeu)
  - `AnimationTimer` JavaFX : 60 FPS (affichage)
  - Synchronisation via `synchronized(stateLock)` pour accès concurrent à `GameState`
  - Thread virtuel pour la boucle de simulation

### Priorité 7-9 (Fonctionnalités avancées) 

-  **Calcul de gradient optimisé** (méthode des mailles) - Non implémenté
-  **Multi-joueur en réseau** - Non implémenté
-  **Options de Liquid War 6** - Non implémenté

---

##  Choix techniques 

### Patrons de conception utilisés



**Fabrique statique (MapFactory)** 
```java
GameMap map = MapFactory.createMap(MapPreset.MAZE, 80, 60);
``` 
Utilité :
Centralise la création de toutes les cartes possibles.
Permet de créer des cartes prédéfinies (EMPTY, MAZE, ARENA, SYMMETRIC) ou aléatoires (RANDOM, ARTISTIC) sans exposer la logique interne.
Facilite l’ajout de nouveaux types de cartes sans modifier le code client.



**Builder (GameConfig.Builder)** 
```java
GameConfig config = GameConfig.builder()
    .width(80)
    .height(60)
    .addPlayer(PlayerConfig.human(TeamColor.RED, ControlScheme.KEYS))
    .particlesPerPlayer(650)
    .build();
```
Utilité : 
Permet de construire des objets complexes (GameConfig) de manière lisible et sûre.
Assure la validité des paramètres avant la création.
Facilite la configuration de la partie avec de nombreuses options (dimensions, joueurs, cartes, graine aléatoire, etc.).



**Singleton implicite (SoundManager)** 

Centralise la gestion du son (ex: conversion d’une particule) et garantit qu’une seule instance est utilisée dans tout le projet.



**MVC (Model-View-Controller)** 

    Modèle (Model) : GameState, Player, Particule, GameMap
                     Contient l’état de la partie et les règles du jeu.
    Vue (View) : indépendante du moteur 
    Contrôleur (Controller) : TargetController, KeyboardTargetController, HumanPointerController, IA 
    
Bénéfice :
Séparation claire entre logique et interface.
Facilite l’extension (ajout de nouvelles vues ou IA) sans impacter le moteur.
 


**Immutabilité** 

    Les configurations de jeu et de joueur (GameConfig, PlayerConfig) sont immuables :
    Listes et maps internes copiées (List.copyOf, Map.copyOf).
    Garantit que la configuration initiale ne peut pas être modifiée après création.
    Les états des objets du modèle (particules, joueurs) restent modifiables, mais la structure globale du jeu (nombre de joueurs, taille de carte) est protégée.
    Avantage : réduit les effets de bord et facilite le raisonnement sur l’état du jeu lors de la simulation.



**Gestion multithreading**  
```java
ExecutorService gradientExecutor = Executors.newVirtualThreadPerTaskExecutor();
```

   Chaque gradient est indépendant et calculé dans un thread virtuel, permettant :
   Gain de performance (2-4x selon le nombre de joueurs).
   Simplicité de synchronisation (pas de conflits entre threads car chaque gradient écrit dans sa propre matrice).
   Les actions des particules restent séquentielles afin de préserver les invariants du jeu (énergie totale, nombre de particules).

**Séparation simulation/rendu**

- Thread de simulation : 60 ticks/seconde (logique du jeu)
- AnimationTimer JavaFX : 60 FPS (affichage)
- Synchronisation : `synchronized(stateLock)` pour accès concurrent

Avantage : La simulation reste stable même si le rendu ralentit.


---
## Problèmes connus et limitations
    
    **Pas de méthode des mailles** : Le gradient est calculé pixel par pixel (pas d'optimisation par blocs)
    **StartPanel mal implémentée** : le panel qui configure la partie contient certains beugs qui n'ont pas pù être courrigé, exemple : affichage d'une couleur déjà selectionnée dans les choix potentiels.
    **Encapsulation partielle et optimisation incomplète** : Certaines classes sont encapsulées mais pas toujours de manière optimale, ce  qui   peut provoquer des accès non sécurisés ou inefficaces dans certaines situations , Exemple : GameConfig avec certains attributs de GameScence ( taille de Cell non modulable )

---
  
##  Amélioration futures 

1. **Optimisation du gradient** : Implémenter la méthode des mailles (cf. énoncé §7)
2. **IA avancée** : Stratégies basées sur l'analyse du gradient ennemi
3. **Multijoueur réseau** : Sockets TCP avec synchronisation
4. **Effets visuels** : Trails, explosions de conversion, shake screen
5. **Éditeur de cartes** : Créer des maps personnalisées
