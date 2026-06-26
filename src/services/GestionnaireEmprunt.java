package services;

import exceptions.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import models.*;

/**
 * Service responsable de la logique métier des emprunts et des retours.
 * <p>
 * Vérifie les règles avant chaque opération :
 * <ul>
 *   <li>Le média doit implémenter {@link models.Empruntable}</li>
 *   <li>Le média doit être disponible</li>
 *   <li>Le membre ne doit pas avoir atteint la limite de 5 emprunts</li>
 * </ul>
 */
public class GestionnaireEmprunt {

    // ----------------------------------------------------------------
    // Emprunter
    // ----------------------------------------------------------------

    /**
     * Effectue l'emprunt d'un média par un membre.
     *
     * @param media  le média à emprunter
     * @param membre le membre emprunteur
     * @return l'objet {@link models.Emprunt} créé
     * @throws BibliothequeException si le média n'est pas empruntable,
     *                               déjà emprunté, ou la limite du membre est atteinte
     */
    public Emprunt emprunter(Media media, Membre membre)
            throws BibliothequeException {

        if (media == null)
            throw new BibliothequeException("Le média est null.", 105);

        // Le média est-il empruntable ?
        if (!(media instanceof Empruntable))
            throw new BibliothequeException(
                "\"" + media.getTitre() + "\" n'est pas empruntable.", 106);

        Empruntable empruntable = (Empruntable) media;

        // Le média est-il disponible ?
        if (!empruntable.isEmpruntable()) {
            Membre emprunteurActuel = getEmprunteurActuel(media);
            throw new MediaDejaEmprunteException(media, emprunteurActuel);
        }

        // Créer l'emprunt côté membre (vérifie la limite de 5)
        Emprunt emprunt = membre.ajouterEmprunt(media, LocalDate.now());

        // Marquer le média comme indisponible
        empruntable.emprunter(membre, LocalDate.now());

        return emprunt;
    }

    // ----------------------------------------------------------------
    // Rendre
    // ----------------------------------------------------------------

    /**
     * Enregistre le retour d'un média par un membre.
     *
     * @param media  le média rendu
     * @param membre le membre qui restitue le média
     * @return l'objet {@link models.Emprunt} clôturé (avec éventuelle amende)
     * @throws BibliothequeException si le média ne peut pas être rendu
     */
    public Emprunt rendre(Media media, Membre membre)
            throws BibliothequeException {

        if (!(media instanceof Empruntable))
            throw new BibliothequeException("Ce média ne peut pas être rendu.", 107);

        // Clôturer l'emprunt côté membre
        Emprunt emprunt = membre.cloturerEmprunt(media, LocalDate.now());

        // Marquer le média comme disponible
        ((Empruntable) media).rendre(LocalDate.now());

        return emprunt;
    }

    // ----------------------------------------------------------------
    // Lister les emprunts en retard
    // ----------------------------------------------------------------

    public List<Emprunt> getEmpruntsEnRetard(List<Membre> membres) {
        return membres.stream()
            .flatMap(m -> m.getEmpruntsEnRetard().stream())
            .collect(Collectors.toList());
    }

    // ----------------------------------------------------------------
    // Utilitaire
    // ----------------------------------------------------------------

    private Membre getEmprunteurActuel(Media media) {
        if (media instanceof Livre    livre)   return livre.getMembreEmprunteur();
        if (media instanceof Magazine magazine) return magazine.getMembreEmprunteur();
        if (media instanceof CD       cd)       return cd.getMembreEmprunteur();
        return null;
    }
}