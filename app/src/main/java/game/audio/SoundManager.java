package game.audio;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * Gestionnaire centralisé de sons pour le jeu (Singleton).
 * <p>
 * Gère deux types de sons :
 * <ul>
 *   <li><b>Musiques</b> : fichiers longs, joués en boucle (menu, jeu)</li>
 *   <li><b>Effets sonores (SFX)</b> : sons courts (clics, conversions, victoire)</li>
 * </ul>
 * </p>
 * <p>
 * <b>Patron de conception</b> : Singleton
 * </p>
 */
public final class SoundManager {
    
    private static SoundManager instance;
    
    /** Lecteur de musique actuel */
    private MediaPlayer currentMusic;
    
    /** Sons courts pré-chargés */
    private AudioClip clickSound;
    private AudioClip conversionSound;
    private AudioClip victorySound;
    
    /** État global du son */
    private boolean enabled = true;
    
    /** Volume (0.0 à 1.0) */
    private double musicVolume = 0.3;
    private double sfxVolume = 0.3;
    
    /**
     * Constructeur privé (Singleton).
     * Charge tous les sons au démarrage.
     */
    private SoundManager() {
        try {
            // Charger les effets sonores (fichiers courts)
            clickSound = loadAudioClip("/sounds/sfx/click.wav");
            conversionSound = loadAudioClip("/sounds/sfx/convert.wav");
            victorySound = loadAudioClip("/sounds/sfx/victory.wav");
            
            System.out.println("SoundManager initialisé");
        } catch (Exception e) {
            System.err.println(" Erreur chargement sons : " + e.getMessage());
            System.err.println("   Le jeu continuera sans son.");
            enabled = false; 
        }
    }
    
    /**
     * Retourne l'instance unique du SoundManager.
     * 
     * @return instance singleton
     */
    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }
    
    /**
     * Charge un effet sonore court (AudioClip).
     * 
     * @param path chemin vers le fichier dans resources
     * @return AudioClip chargé
     * @throws RuntimeException si le fichier n'existe pas
     */
    private AudioClip loadAudioClip(String path) {
        try {
            String url = getClass().getResource(path).toExternalForm();
            return new AudioClip(url);
        } catch (Exception e) {
            throw new RuntimeException("Fichier audio introuvable : " + path, e);
        }
    }
    
    /**
     * Charge et joue une musique (MediaPlayer) en boucle.
     * 
     * @param path chemin vers le fichier dans resources
     */
    private void playMusic(String path) {
        if (!enabled) return;
        
        try {
            // Arrêter la musique précédente
            if (currentMusic != null) {
                currentMusic.stop();
                currentMusic.dispose();
            }
            
            // Charger et jouer la nouvelle musique
            String url = getClass().getResource(path).toExternalForm();
            Media media = new Media(url);
            currentMusic = new MediaPlayer(media);
            currentMusic.setVolume(musicVolume);
            currentMusic.setCycleCount(MediaPlayer.INDEFINITE); // Boucle infinie
            currentMusic.play();
            
        } catch (Exception e) {
            System.err.println("Erreur lecture musique : " + path + " - " + e.getMessage());
        }
    }
    
    
    /**
     * Joue la musique du menu principal en boucle.
     */
    public void playMenuMusic() {
        playMusic("/sounds/music/menu.wav");
    }
    
    /**
     * Joue la musique de jeu en boucle.
     */
    public void playGameMusic() {
        playMusic("/sounds/music/game.wav");
    }
    
    /**
     * Arrête la musique en cours.
     */
    public void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic.dispose();
            currentMusic = null;
        }
    }
    
    
    /**
     * Joue le son de clic de bouton.
     */
    public void playButtonClick() {
        if (enabled && clickSound != null) {
            clickSound.play(sfxVolume);
        }
    }
    
    /**
     * Joue le son de conversion de particule.
     */
    public void playConversion() {
        if (enabled && conversionSound != null) {
            conversionSound.play(sfxVolume);
        }
    }
    
    /**
     * Joue le son de victoire.
     */
    public void playVictory() {
        if (enabled && victorySound != null) {
            victorySound.play(sfxVolume);
        }
    }
    
    
    /**
     * Active ou désactive tous les sons.
     * 
     * @param enabled true pour activer, false pour désactiver
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            stopMusic();
        }
    }
    
    /**
     * Vérifie si le son est activé.
     * 
     * @return true si activé
     */
    public boolean isEnabled() {
        return enabled;
    }
    
    /**
     * Définit le volume de la musique (0.0 à 1.0).
     * 
     * @param volume niveau de volume (0.0 = muet, 1.0 = max)
     */
    public void setMusicVolume(double volume) {
        this.musicVolume = Math.max(0.0, Math.min(1.0, volume));
        if (currentMusic != null) {
            currentMusic.setVolume(musicVolume);
        }
    }
    
    /**
     * Définit le volume des effets sonores (0.0 à 1.0).
     * 
     * @param volume niveau de volume (0.0 = muet, 1.0 = max)
     */
    public void setSfxVolume(double volume) {
        this.sfxVolume = Math.max(0.0, Math.min(1.0, volume));
    }
}