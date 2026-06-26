package exceptions;

/**
 * Lancée lorsque la limite d'emprunts simultanés d'un membre est atteinte,
 * ou que tout autre contrainte de quantité est violée.
 * <p>
 * Contient le titre du média concerné, la quantité demandée et la quantité
 * disponible pour un message d'erreur précis.
 */
public class QuantiteInsuffisanteException extends BibliothequeException {

    private final String titreMedia;
    private final int quantiteDemandee;
    private final int quantiteDisponible;

    public QuantiteInsuffisanteException(String titreMedia,
                                          int quantiteDemandee,
                                          int quantiteDisponible) {
        super("Stock insuffisant pour \"" + titreMedia + "\" : "
            + quantiteDisponible + " disponible(s) sur "
            + quantiteDemandee + " demandé(s).", 103);
        this.titreMedia          = titreMedia;
        this.quantiteDemandee    = quantiteDemandee;
        this.quantiteDisponible  = quantiteDisponible;
    }

    public String getTitreMedia()        { return titreMedia; }
    public int getQuantiteDemandee()     { return quantiteDemandee; }
    public int getQuantiteDisponible()   { return quantiteDisponible; }
}