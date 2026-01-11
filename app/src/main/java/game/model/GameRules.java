package game.model;

/**
 * Regroupe les constantes et règles liées à l'énergie dans le jeu Liquid War.
 * <p>
 * Cette classe centralise les paramètres (minimum/maximum, quantités d'attaque et de transfert)
 * afin de rendre la logique de jeu cohérente et facilement ajustable.
 * </p>
 */
public final class GameRules {
    /**
     * Énergie minimale d'une particule.
     * <p>
     * Si l'énergie d'une particule devient strictement inférieure à cette valeur après une attaque,
     * la particule est convertie vers l'équipe de l'attaquant.
     * </p>
     */
    public static final int MIN_ENERGY = 50;
    /**
     * Énergie maximale d'une particule (seuil utilisé pour limiter les transferts).
     */
    public static final int MAX_ENERGY = 100;
    /**
     * Quantité d'énergie volée lors d'une attaque.
     */
    public static final int ATTACK_AMOUNT = 25 ;       
    /**
     * Quantité d'énergie donnée lors d'un transfert entre alliés.
     */
    public static final int TRANSFER_AMOUNT = 15;

    private GameRules() {}

    /**
     * Indique si un transfert d'énergie de {@code from} vers {@code to} est autorisé.
     * <p>
     * Convention utilisée :
     * <ul>
     *   <li>le donneur ne transfère que s'il reste au-dessus de {@link #MIN_ENERGY} ;</li>
     *   <li>le receveur ne dépasse pas {@link #MAX_ENERGY}.</li>
     * </ul>
     *
     * @param from particule donneuse
     * @param to particule receveuse
     * @return {@code true} si le transfert peut être effectué, {@code false} sinon
     */
    public static boolean canTransfer(Particule from, Particule to) {
        return from.getEnergy() > MIN_ENERGY + TRANSFER_AMOUNT
        && to.getEnergy() < MAX_ENERGY
        && from.getTeam() == to.getTeam();  
    }
}