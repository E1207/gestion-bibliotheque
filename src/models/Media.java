package models;
import java.io.Serializable;

/**
 * Classe abstraite représentant tout type de média de la bibliothèque.
 * <p>
 * Gère la génération automatique d'identifiants uniques via un compteur statique
 * et implémente {@link java.io.Serializable} pour la persistance.
 * <p>
 * Sous-classes concrètes : {@link Livre}, {@link Magazine}, {@link CD}, {@link DVD}.
 */
    public abstract class Media implements Serializable {
    private static final long serialVersionUID = 1L;

    public static int getCompteurId()          { return compteurId; }
    public static void setCompteurId(int val)  { compteurId = val; }

    // Attributs
    private static int compteurId = 1; // pour générer des IDs uniques
    private final int id;
    private String titre;
    private String auteur;
    private int anneePublication;
    private boolean disponible;

    // Constructeur
    public Media(String titre, String auteur, int anneePublication) {
        this.id = compteurId++;
        this.titre = titre;
        this.auteur = auteur;
        this.anneePublication = anneePublication;
        this.disponible = true; // disponible par défaut
    }

    // Méthode abstraite — chaque sous-classe l'implémente à sa façon
    public abstract void afficherDetails();

    // Getters
    public int getId()               { return id; }
    public String getTitre()         { return titre; }
    public String getAuteur()        { return auteur; }
    public int getAnneePublication() { return anneePublication; }
    public boolean isDisponible()    { return disponible; }

    // Setters
    public void setTitre(String titre)               { this.titre = titre; }
    public void setAuteur(String auteur)             { this.auteur = auteur; }
    public void setAnneePublication(int annee)       { this.anneePublication = annee; }
    public void setDisponible(boolean disponible)    { this.disponible = disponible; }

    // Méthode utilitaire commune à tous les médias
    @Override
    public String toString() {
        return String.format("[%d] %s - %s (%d) | %s",
            id, titre, auteur, anneePublication,
            disponible ? "Disponible" : "Emprunté");
    }
}