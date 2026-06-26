package models;

import exceptions.BibliothequeException;
import exceptions.QuantiteInsuffisanteException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Représente un membre inscrit à la bibliothèque.
 * <p>
 * Gère deux listes d'emprunts : les emprunts en cours (limités à
 * {@value #LIMITE_EMPRUNTS}) et l'historique des emprunts clôturés.
 * Implémente {@link java.io.Serializable} pour la persistance.
 */
public class Membre implements Serializable {
    private static final long serialVersionUID = 1L;

    private static int compteurId = 1;

    public static final int LIMITE_EMPRUNTS = 5;

    public static int getCompteurId()          { return compteurId; }
    public static void setCompteurId(int val)  { compteurId = val; }
    
    private final int       idMembre;
    private final String    nom;
    private final String    prenom;
    private String    email;
    private final LocalDate dateInscription;
    private boolean   actif;

    private final List<Emprunt> empruntsActuels;   // emprunts en cours
    private final List<Emprunt> historiqueEmprunts; // emprunts clôturés

    // ----------------------------------------------------------------
    // Constructeur
    // ----------------------------------------------------------------

    public Membre(String nom, String prenom, String email) {
        this.idMembre         = compteurId++;
        this.nom              = nom;
        this.prenom           = prenom;
        this.email            = email;
        this.dateInscription  = LocalDate.now();
        this.actif            = true;
        this.empruntsActuels  = new ArrayList<>();
        this.historiqueEmprunts = new ArrayList<>();
    }

    // ----------------------------------------------------------------
    // Gestion des emprunts
    // ----------------------------------------------------------------

    /**
     * Crée un emprunt et l'ajoute aux emprunts actifs du membre.
     * Vérifie que le compte est actif et que la limite de
     * {@value #LIMITE_EMPRUNTS} emprunts simultanés n'est pas atteinte.
     *
     * @param media       le média à emprunter
     * @param dateEmprunt la date d'emprunt
     * @return l'objet {@link Emprunt} créé
     * @throws exceptions.BibliothequeException si le compte est désactivé ou la limite atteinte
     */
    public Emprunt ajouterEmprunt(Media media, LocalDate dateEmprunt)
            throws BibliothequeException {

        if (!actif)
            throw new BibliothequeException(
                "Le compte de " + prenom + " " + nom + " est désactivé.", 201);

        if (empruntsActuels.size() >= LIMITE_EMPRUNTS)
            throw new QuantiteInsuffisanteException(
                "emprunts pour " + prenom + " " + nom,
                empruntsActuels.size() + 1,
                LIMITE_EMPRUNTS);

        Emprunt emprunt = new Emprunt(media, this, dateEmprunt);
        empruntsActuels.add(emprunt);
        return emprunt;
    }

    /**
     * Clôture l'emprunt actif correspondant au média donné,
     * le retire des emprunts actifs et l'ajoute à l'historique.
     *
     * @param media      le média rendu
     * @param dateRetour la date effective de retour
     * @return l'objet {@link Emprunt} clôturé
     * @throws exceptions.BibliothequeException si aucun emprunt actif ne correspond au média
     */
    public Emprunt cloturerEmprunt(Media media, LocalDate dateRetour)
            throws BibliothequeException {

        Emprunt emprunt = empruntsActuels.stream()
            .filter(e -> e.getMedia().getId() == media.getId())
            .findFirst()
            .orElseThrow(() -> new BibliothequeException(
                "Aucun emprunt actif trouvé pour le média : " + media.getTitre(), 202));

        emprunt.cloturer(dateRetour);
        empruntsActuels.remove(emprunt);
        historiqueEmprunts.add(emprunt);

        // Affichage amende si retard
        if (emprunt.getAmende() > 0) {
            System.out.printf("💰 Amende pour retard : %.2f € (%s)%n",
                emprunt.getAmende(), prenom + " " + nom);
        }

        return emprunt;
    }

    // ----------------------------------------------------------------
    // Statistiques
    // ----------------------------------------------------------------

    public int getNbEmpruntsActuels()     { return empruntsActuels.size(); }
    public int getNbEmpruntsDisponibles() { return LIMITE_EMPRUNTS - empruntsActuels.size(); }

    public double getTotalAmendes() {
        return historiqueEmprunts.stream()
            .mapToDouble(Emprunt::getAmende)
            .sum();
    }

    public double getAmendesCourantes() {
        return empruntsActuels.stream()
            .mapToDouble(Emprunt::getAmendeCourante)
            .sum();
    }

    public List<Emprunt> getEmpruntsEnRetard() {
        return empruntsActuels.stream()
            .filter(Emprunt::isEnRetard)
            .collect(Collectors.toList());
    }

    // ----------------------------------------------------------------
    // Affichage
    // ----------------------------------------------------------------

    public void afficherProfil() {
        System.out.println("👤 MEMBRE");
        System.out.println("   ID              : " + idMembre);
        System.out.println("   Nom             : " + prenom + " " + nom);
        System.out.println("   Email           : " + email);
        System.out.println("   Inscription     : " + dateInscription);
        System.out.println("   Statut          : " + (actif ? "✅ Actif" : "❌ Désactivé"));
        System.out.println("   Emprunts actifs : "
            + empruntsActuels.size() + " / " + LIMITE_EMPRUNTS);

        if (!empruntsActuels.isEmpty()) {
            System.out.println("\n   📋 Emprunts en cours :");
            empruntsActuels.forEach(Emprunt::afficher);
        }

        if (!historiqueEmprunts.isEmpty()) {
            System.out.println("\n   📜 Historique (" + historiqueEmprunts.size() + " emprunt(s)) :");
            historiqueEmprunts.forEach(Emprunt::afficher);
            System.out.printf("   💰 Total amendes payées : %.2f €%n", getTotalAmendes());
        }
    }

    // ----------------------------------------------------------------
    // Getters / Setters
    // ----------------------------------------------------------------

    public int       getIdMembre()              { return idMembre; }
    public String    getNom()                   { return nom; }
    public String    getPrenom()                { return prenom; }
    public String    getEmail()                 { return email; }
    public LocalDate getDateInscription()       { return dateInscription; }
    public boolean   isActif()                  { return actif; }
    public List<Emprunt> getEmpruntsActuels()   { return empruntsActuels; }
    public List<Emprunt> getHistoriqueEmprunts(){ return historiqueEmprunts; }

    public void setActif(boolean actif)         { this.actif = actif; }
    public void setEmail(String email)          { this.email = email; }

    @Override
    public String toString() {
        return String.format("[%d] %s %s (%s)", idMembre, prenom, nom, email);
    }
}