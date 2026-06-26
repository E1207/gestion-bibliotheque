package models;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Représente une transaction d'emprunt entre un {@link Membre} et un {@link Media}.
 * <p>
 * Calcule automatiquement la date de retour prévue et l'amende en cas de retard
 * (tarif : {@value #AMENDE_PAR_JOUR}€ par jour). Un emprunt passe de l'état
 * <em>en cours</em> à <em>clôturé</em> via la méthode {@link #cloturer}.
 */
public class Emprunt implements Serializable {
    private static final long serialVersionUID = 1L;

    private static int compteurId = 1;

    public static int getCompteurId()          { return compteurId; }
    public static void setCompteurId(int val)  { compteurId = val; }
    
    private final int       id;
    private final Media     media;
    private final Membre    membre;
    private final LocalDate dateEmprunt;
    private final LocalDate dateRetourPrevue;
    private LocalDate dateRetourReelle;
    private double    amende;
    private boolean   clos;

    public static final double AMENDE_PAR_JOUR = 1.0; // 1€ par jour de retard

    // ----------------------------------------------------------------
    // Constructeur
    // ----------------------------------------------------------------

    public Emprunt(Media media, Membre membre, LocalDate dateEmprunt) {
        this.id               = compteurId++;
        this.media            = media;
        this.membre           = membre;
        this.dateEmprunt      = dateEmprunt;
        this.dateRetourPrevue = dateEmprunt.plusDays(Empruntable.DUREE_EMPRUNT_JOURS);
        this.amende           = 0.0;
        this.clos             = false;
    }

    // ----------------------------------------------------------------
    // Clôture de l'emprunt (retour)
    // ----------------------------------------------------------------

    /**
     * Clôture l'emprunt en enregistrant la date de retour réelle
     * et en calculant l'éventuelle amende.
     *
     * @param dateRetourReelle la date à laquelle le média est effectivement rendu
     */
    public void cloturer(LocalDate dateRetourReelle) {
        this.dateRetourReelle = dateRetourReelle;
        this.clos             = true;
        this.amende           = calculerAmende(dateRetourReelle);
    }

    // ----------------------------------------------------------------
    // Calcul de l'amende
    // ----------------------------------------------------------------

    /**
     * Calcule le montant de l'amende pour un retour à la date donnée.
     * L'amende est de {@value #AMENDE_PAR_JOUR}€ par jour de retard.
     *
     * @param dateRetour la date de retour à évaluer
     * @return le montant de l'amende (0.0 si pas de retard)
     */
    public double calculerAmende(LocalDate dateRetour) {
        if (dateRetour.isAfter(dateRetourPrevue)) {
            long joursRetard = ChronoUnit.DAYS.between(dateRetourPrevue, dateRetour);
            return joursRetard * AMENDE_PAR_JOUR;
        }
        return 0.0;
    }

    // Amende courante (si emprunt encore en cours)
    public double getAmendeCourante() {
        if (clos) return amende;
        return calculerAmende(LocalDate.now());
    }

    public boolean isEnRetard() {
        if (clos) return amende > 0;
        return LocalDate.now().isAfter(dateRetourPrevue);
    }

    public long getJoursRestants() {
        if (clos) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), dateRetourPrevue);
    }

    // ----------------------------------------------------------------
    // Affichage
    // ----------------------------------------------------------------

    public void afficher() {
        System.out.println("   ┌─ Emprunt #" + id);
        System.out.println("   │  Média         : " + media.getTitre()
                           + " (" + media.getClass().getSimpleName() + ")");
        System.out.println("   │  Date emprunt  : " + dateEmprunt);
        System.out.println("   │  Retour prévu  : " + dateRetourPrevue);

        if (clos) {
            System.out.println("   │  Retour réel   : " + dateRetourReelle);
            System.out.println("   │  Amende        : " + String.format("%.2f €", amende));
            System.out.println("   └─ Statut        : ✅ Clôturé");
        } else {
            long jours = getJoursRestants();
            if (jours >= 0) {
                System.out.println("   │  Jours restants: " + jours + " jour(s)");
                System.out.println("   └─ Statut        : 🟡 En cours");
            } else {
                System.out.println("   │  Retard        : " + Math.abs(jours) + " jour(s)");
                System.out.println("   │  Amende actuelle: "
                    + String.format("%.2f €", getAmendeCourante()));
                System.out.println("   └─ Statut        : 🔴 En retard");
            }
        }
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    public int       getId()                { return id; }
    public Media     getMedia()             { return media; }
    public Membre    getMembre()            { return membre; }
    public LocalDate getDateEmprunt()       { return dateEmprunt; }
    public LocalDate getDateRetourPrevue()  { return dateRetourPrevue; }
    public LocalDate getDateRetourReelle()  { return dateRetourReelle; }
    public double    getAmende()            { return amende; }
    public boolean   isClos()              { return clos; }
}