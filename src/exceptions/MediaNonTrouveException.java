package exceptions;

/**
 * Lancée lorsqu'un média est introuvable dans le catalogue.
 * <p>
 * Supporte deux contextes :
 * <ul>
 *   <li>Recherche par identifiant numérique</li>
 *   <li>Recherche par critère textuel (titre, auteur…)</li>
 * </ul>
 */
public class MediaNonTrouveException extends BibliothequeException {

    private int mediaId;
    private String critereRecherche;

    // Recherche par ID
    public MediaNonTrouveException(int mediaId) {
        super("Aucun média trouvé avec l'ID : " + mediaId, 101);
        this.mediaId = mediaId;
    }

    // Recherche par titre ou autre critère
    public MediaNonTrouveException(String critere) {
        super("Aucun média trouvé pour le critère : \"" + critere + "\"", 101);
        this.critereRecherche = critere;
    }

    public int getMediaId()             { return mediaId; }
    public String getCritereRecherche() { return critereRecherche; }
}