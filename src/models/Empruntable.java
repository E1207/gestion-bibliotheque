package models;

import java.time.LocalDate;

/**
 * Interface marquant les médias pouvant être empruntés.
 * <p>
 * Implémentée par {@link Livre}, {@link Magazine} et {@link CD}.
 * La durée d'emprunt standard est fixée à {@value #DUREE_EMPRUNT_JOURS} jours.
 * La méthode {@link #calculerDateRetourPrevue} est fournie par défaut.
 */
public interface Empruntable {

    /** Durée standard d'un emprunt, en jours. */
    int DUREE_EMPRUNT_JOURS = 14;

    /**
     * Enregistre l'emprunt du média par le membre à la date donnée.
     *
     * @param membre      le membre qui emprunte
     * @param dateEmprunt la date à laquelle l'emprunt est effectué
     * @return {@code true} si l'emprunt a réussi, {@code false} si le média n'est pas disponible
     */
    boolean emprunter(Membre membre, LocalDate dateEmprunt);

    /**
     * Enregistre le retour du média à la date donnée.
     *
     * @param dateRetour la date effective de retour
     * @return {@code true} si le retour a réussi
     */
    boolean rendre(LocalDate dateRetour);

    /**
     * Indique si le média peut être emprunté (c'est-à-dire s'il est disponible).
     *
     * @return {@code true} si disponible à l'emprunt
     */
    boolean isEmpruntable();

    /**
     * Calcule la date de retour prévue en ajoutant {@link #DUREE_EMPRUNT_JOURS}
     * à la date d'emprunt.
     *
     * @param dateEmprunt la date de début de l'emprunt
     * @return la date limite de retour
     */
    default LocalDate calculerDateRetourPrevue(LocalDate dateEmprunt) {
        return dateEmprunt.plusDays(DUREE_EMPRUNT_JOURS);
    }
}