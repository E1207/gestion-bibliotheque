package models;

import java.time.LocalDate;

/**
 * Livre empruntable de la bibliothèque.
 * <p>
 * Implémente {@link Empruntable} : durée d'emprunt de 14 jours.
 * Conserve l'emprunteur courant et les dates d'emprunt pour le suivi des retards.
 */
public class Livre extends Media implements Empruntable {

    private final int nbPages;

    // Données d'emprunt
    private Membre membreEmprunteur;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective;

    public Livre(String titre, String auteur, int anneePublication, int nbPages) {
        super(titre, auteur, anneePublication);
        this.nbPages = nbPages;
    }

    // ----------------------------------------------------------------
    // Implémentation de Empruntable
    // ----------------------------------------------------------------

    @Override
    public boolean emprunter(Membre membre, LocalDate dateEmprunt) {
        if (!isEmpruntable()) return false;

        this.membreEmprunteur  = membre;
        this.dateEmprunt       = dateEmprunt;
        this.dateRetourPrevue  = calculerDateRetourPrevue(dateEmprunt);
        this.dateRetourEffective = null;
        setDisponible(false);

        System.out.println("✅ Livre \"" + getTitre() + "\" emprunté par "
            + membre + " jusqu'au " + dateRetourPrevue);
        return true;
    }

    @Override
    public boolean rendre(LocalDate dateRetour) {
        if (isDisponible()) {
            System.out.println("⚠️ Ce livre n'est pas emprunté.");
            return false;
        }

        this.dateRetourEffective = dateRetour;
        setDisponible(true);

        // Vérification retard
        if (dateRetour.isAfter(dateRetourPrevue)) {
            long joursRetard = java.time.temporal.ChronoUnit.DAYS.between(dateRetourPrevue, dateRetour);
            System.out.println("⚠️ Retour en retard de " + joursRetard + " jour(s) !");
        } else {
            System.out.println("✅ Livre \"" + getTitre() + "\" rendu le " + dateRetour);
        }

        this.membreEmprunteur = null;
        return true;
    }

    @Override
    public boolean isEmpruntable() {
        return isDisponible();
    }

    // ----------------------------------------------------------------
    // Getters emprunt
    // ----------------------------------------------------------------

    public Membre getMembreEmprunteur()        { return membreEmprunteur; }
    public LocalDate getDateEmprunt()          { return dateEmprunt; }
    public LocalDate getDateRetourPrevue()     { return dateRetourPrevue; }
    public LocalDate getDateRetourEffective()  { return dateRetourEffective; }
    public int getNbPages()                    { return nbPages; }

    // ----------------------------------------------------------------
    // afficherDetails
    // ----------------------------------------------------------------

    @Override
    public void afficherDetails() {
        System.out.println("📚 LIVRE");
        System.out.println("   ID         : " + getId());
        System.out.println("   Titre      : " + getTitre());
        System.out.println("   Auteur     : " + getAuteur());
        System.out.println("   Année      : " + getAnneePublication());
        System.out.println("   Pages      : " + nbPages);
        System.out.println("   Statut     : " + (isDisponible() ? "✅ Disponible" : "❌ Emprunté"));
        if (!isDisponible() && membreEmprunteur != null) {
            System.out.println("   Emprunté par  : " + membreEmprunteur);
            System.out.println("   Retour prévu  : " + dateRetourPrevue);
        }
    }
}