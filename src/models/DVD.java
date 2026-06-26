package models;

/**
 * DVD de la bibliothèque.
 * <p>
 * <strong>Note :</strong> le DVD n'implémente pas {@link Empruntable} dans
 * la version actuelle ; il est destiné à la consultation sur place.
 * Attributs spécifiques : réalisateur et format ({@code "4K"}, {@code "HD"}…).
 */
public class DVD extends Media {

    private String realisateur;
    private String format; // ex: "4K", "HD", "SD"

    public DVD(String titre, String auteur, int anneePublication,
               String realisateur, String format) {
        super(titre, auteur, anneePublication);
        this.realisateur = realisateur;
        this.format      = format;
    }

    public String getRealisateur()          { return realisateur; }
    public String getFormat()               { return format; }
    public void setRealisateur(String r)    { this.realisateur = r; }
    public void setFormat(String format)    { this.format = format; }

    @Override
    public void afficherDetails() {
        System.out.println("🎬 DVD");
        System.out.println("   ID           : " + getId());
        System.out.println("   Titre        : " + getTitre());
        System.out.println("   Auteur       : " + getAuteur());
        System.out.println("   Année        : " + getAnneePublication());
        System.out.println("   Réalisateur  : " + realisateur);
        System.out.println("   Format       : " + format);
        System.out.println("   Statut       : " + (isDisponible() ? "✅ Disponible" : "❌ Emprunté"));
    }
}