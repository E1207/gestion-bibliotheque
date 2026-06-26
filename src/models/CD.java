package models;

import java.time.LocalDate;

/**
 * CD audio empruntable de la bibliothèque.
 * <p>
 * Stocke l'artiste et la durée totale en secondes.
 * Implémente {@link Empruntable} : durée d'emprunt de 14 jours.
 */
public class CD extends Media implements Empruntable {

    private final String artiste;
    private final int duree;

    // Données d'emprunt
    private Membre membreEmprunteur;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective;

    public CD(String titre, String auteur, int anneePublication,
              String artiste, int duree) {
        super(titre, auteur, anneePublication);
        this.artiste = artiste;
        this.duree   = duree;
    }

    @Override
    public boolean emprunter(Membre membre, LocalDate dateEmprunt) {
        if (!isEmpruntable()) return false;

        this.membreEmprunteur = membre;
        this.dateEmprunt      = dateEmprunt;
        this.dateRetourPrevue = calculerDateRetourPrevue(dateEmprunt);
        this.dateRetourEffective = null;
        setDisponible(false);

        System.out.println("✅ CD \"" + getTitre() + "\" emprunté par "
            + membre + " jusqu'au " + dateRetourPrevue);
        return true;
    }

    @Override
    public boolean rendre(LocalDate dateRetour) {
        if (isDisponible()) {
            System.out.println("⚠️ Ce CD n'est pas emprunté.");
            return false;
        }

        this.dateRetourEffective = dateRetour;
        setDisponible(true);

        if (dateRetour.isAfter(dateRetourPrevue)) {
            long joursRetard = java.time.temporal.ChronoUnit.DAYS.between(dateRetourPrevue, dateRetour);
            System.out.println("⚠️ Retour en retard de " + joursRetard + " jour(s) !");
        } else {
            System.out.println("✅ CD \"" + getTitre() + "\" rendu le " + dateRetour);
        }

        this.membreEmprunteur = null;
        return true;
    }

    @Override
    public boolean isEmpruntable() {
        return isDisponible();
    }

    private String formatDuree() {
        return String.format("%d min %02d sec", duree / 60, duree % 60);
    }

    public String getArtiste()             { return artiste; }
    public int getDuree()                  { return duree; }
    public Membre getMembreEmprunteur()        { return membreEmprunteur; }
    public LocalDate getDateEmprunt()           { return dateEmprunt; }
    public LocalDate getDateRetourPrevue()      { return dateRetourPrevue; }
    public LocalDate getDateRetourEffective()   { return dateRetourEffective; }

    @Override
    public void afficherDetails() {
        System.out.println("🎵 CD");
        System.out.println("   ID       : " + getId());
        System.out.println("   Titre    : " + getTitre());
        System.out.println("   Auteur   : " + getAuteur());
        System.out.println("   Année    : " + getAnneePublication());
        System.out.println("   Artiste  : " + artiste);
        System.out.println("   Durée    : " + formatDuree());
        System.out.println("   Statut   : " + (isDisponible() ? "✅ Disponible" : "❌ Emprunté"));
        if (!isDisponible() && membreEmprunteur != null) {
            System.out.println("   Emprunté par : " + membreEmprunteur);
            System.out.println("   Retour prévu : " + dateRetourPrevue);
        }
    }
}