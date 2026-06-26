package exceptions;

/**
 * Lancée lorsqu'un champ d'un média ou d'un membre ne respecte pas
 * les contraintes de validation.
 * <p>
 * Exemples : titre vide ou nul, année de publication hors bornes [1450, année courante],
 * email sans {@code @}, nombre de pages négatif, durée invalide.
 *
 * @see utils.ValidationUtils
 */
public class InvalidMediaException extends BibliothequeException {

    private final String champ;
    private final Object valeurInvalide;

    public InvalidMediaException(String champ, Object valeurInvalide) {
        super("Valeur invalide pour le champ \"" + champ
            + "\" : " + valeurInvalide, 104);
        this.champ          = champ;
        this.valeurInvalide = valeurInvalide;
    }

    public String getChamp()          { return champ; }
    public Object getValeurInvalide() { return valeurInvalide; }
}