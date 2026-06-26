package utils;

import exceptions.InvalidMediaException;

/**
 * Classe utilitaire de validation des données d'entrée.
 * <p>
 * Toutes les méthodes sont statiques. Chacune lance
 * {@link exceptions.InvalidMediaException} si la valeur fournie ne respecte
 * pas les contraintes définies.
 */
public class ValidationUtils {

    /**
     * Vérifie que le titre n'est pas nul ni vide.
     *
     * @param titre le titre à valider
     * @throws exceptions.InvalidMediaException si le titre est nul ou vide
     */
    public static void validerTitre(String titre) throws InvalidMediaException {
        if (titre == null || titre.trim().isEmpty())
            throw new InvalidMediaException("titre", titre);
    }

    /**
     * Vérifie que l'année de publication est comprise entre 1450
     * (invention de l'imprimerie) et l'année courante.
     *
     * @param annee l'année à valider
     * @throws exceptions.InvalidMediaException si l'année est hors bornes
     */
    public static void validerAnnee(int annee) throws InvalidMediaException {
        int anneeActuelle = java.time.LocalDate.now().getYear();
        if (annee < 1450 || annee > anneeActuelle)
            throw new InvalidMediaException("anneePublication", annee);
    }

    /**
     * Vérifie que le nombre de pages est strictement positif.
     *
     * @param nbPages le nombre de pages à valider
     * @throws exceptions.InvalidMediaException si {@code nbPages <= 0}
     */
    public static void validerNbPages(int nbPages) throws InvalidMediaException {
        if (nbPages <= 0)
            throw new InvalidMediaException("nbPages", nbPages);
    }

    /**
     * Vérifie que l'adresse email contient au moins un symbole {@code @}.
     *
     * @param email l'email à valider
     * @throws exceptions.InvalidMediaException si l'email est nul ou ne contient pas {@code @}
     */
    public static void validerEmail(String email) throws InvalidMediaException {
        if (email == null || !email.contains("@"))
            throw new InvalidMediaException("email", email);
    }

    /**
     * Vérifie que la durée (en secondes) est strictement positive.
     *
     * @param duree la durée à valider
     * @throws exceptions.InvalidMediaException si {@code duree <= 0}
     */
    public static void validerDuree(int duree) throws InvalidMediaException {
        if (duree <= 0)
            throw new InvalidMediaException("duree", duree);
    }
}