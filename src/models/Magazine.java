package models;

import java.time.LocalDate;

/**
 * Magazine empruntable de la bibliothèque.
 * <p>
 * Possède un numéro d'édition et une date de parution en plus des attributs
 * communs. Implémente {@link Empruntable} : durée d'emprunt de 14 jours.
 */
public class Magazine extends Media implements Empruntable {

    private final int numeroEdition;
    private final LocalDate dateParution;

    // Données d'emprunt
    private Membre membreEmprunteur;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective;

    public Magazine(String titre, String auteur, int anneePublication,
                    int numeroEdition, LocalDate dateParution) {
        super(titre, auteur, anneePublication);
        this.numeroEdition = numeroEdition;
        this.dateParution  = dateParution;
    }

    @Override
    public boolean emprunter(Membre membre, LocalDate dateEmprunt) {
        if (!isEmpruntable()) return false;

        this.membreEmprunteur = membre;
        this.dateEmprunt      = dateEmprunt;
        this.dateRetourPrevue = calculerDateRetourPrevue(dateEmprunt);
        this.dateRetourEffective = null;
        setDisponible(false);

        System.out.println("✅ Magazine \"" + getTitre() + "\" emprunté par "
            + membre + " jusqu'au " + dateRetourPrevue);
        return true;
    }

    @Override
    public boolean rendre(LocalDate dateRetour) {
        if (isDisponible()) {
            System.out.println("⚠️ Ce magazine n'est pas emprunté.");
            return false;
        }

        this.dateRetourEffective = dateRetour;
        setDisponible(true);

        if (dateRetour.isAfter(dateRetourPrevue)) {
            long joursRetard = java.time.temporal.ChronoUnit.DAYS.between(dateRetourPrevue, dateRetour);
            System.out.println("⚠️ Retour en retard de " + joursRetard + " jour(s) !");
        } else {
            System.out.println("✅ Magazine \"" + getTitre() + "\" rendu le " + dateRetour);
        }

        this.membreEmprunteur = null;
        return true;
    }

    @Override
    public boolean isEmpruntable() {
        return isDisponible();
    }

    public int getNumeroEdition()              { return numeroEdition; }
    public LocalDate getDateParution()         { return dateParution; }
    public Membre getMembreEmprunteur()        { return membreEmprunteur; }
    public LocalDate getDateEmprunt()          { return dateEmprunt; }
    public LocalDate getDateRetourPrevue()     { return dateRetourPrevue; }
    public LocalDate getDateRetourEffective()  { return dateRetourEffective; }

    @Override
    public void afficherDetails() {
        System.out.println("📰 MAGAZINE");
        System.out.println("   ID          : " + getId());
        System.out.println("   Titre       : " + getTitre());
        System.out.println("   Auteur      : " + getAuteur());
        System.out.println("   Année       : " + getAnneePublication());
        System.out.println("   Édition n°  : " + numeroEdition);
        System.out.println("   Parution    : " + dateParution);
        System.out.println("   Statut      : " + (isDisponible() ? "✅ Disponible" : "❌ Emprunté"));
        if (!isDisponible() && membreEmprunteur != null) {
            System.out.println("   Emprunté par : " + membreEmprunteur);
            System.out.println("   Retour prévu : " + dateRetourPrevue);
        }
    }
}