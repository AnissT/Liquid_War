package game.model;

/**
 * Constantes et règles d'énergie du jeu.
 */
public final class GameRules {
    public static final int MIN_ENERGY = 1; // si l'energie d'une particule tombe en-dessous de ce seuil, elle est convertie
    public static final int MAX_ENERGY = 10;
    public static final int ATTACK_AMOUNT = 1; // énergie volée
    public static final int TRANSFER_AMOUNT = 1; // énergie donnée

    private GameRules() {}

    public static boolean canTransfer(Particule from, Particule to) {
        return from.getEnergy() > MIN_ENERGY && to.getEnergy() < MAX_ENERGY;
    }
}