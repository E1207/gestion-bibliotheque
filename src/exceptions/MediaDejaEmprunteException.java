package exceptions;

import models.Media;
import models.Membre;

/**
 * Lancée lorsqu'on tente d'emprunter un média déjà en cours d'emprunt.
 * <p>
 * Fournit une référence au média concerné et au membre qui le détient
 * afin de construire un message d'erreur informatif pour l'utilisateur.
 */
public class MediaDejaEmprunteException extends BibliothequeException {

    private final Media media;
    private final Membre emprunteurActuel;

    public MediaDejaEmprunteException(Media media, Membre emprunteurActuel) {
        super("Le média \"" + media.getTitre() + "\" est déjà emprunté par "
            + emprunteurActuel.getPrenom() + " " + emprunteurActuel.getNom(), 102);
        this.media            = media;
        this.emprunteurActuel = emprunteurActuel;
    }

    public Media getMedia()              { return media; }
    public Membre getEmprunteurActuel()  { return emprunteurActuel; }
}