package exceptions;

/**
 * Lancée lorsqu'un membre est introuvable dans le registre.
 * <p>
 * Supporte deux contextes :
 * <ul>
 *   <li>Recherche par identifiant numérique</li>
 *   <li>Recherche par nom ou email</li>
 * </ul>
 */
public class MembreNonTrouveException extends BibliothequeException {

    private int membreId;
    private String critere;

    // Par ID
    public MembreNonTrouveException(int membreId) {
        super("Aucun membre trouvé avec l'ID : " + membreId, 105);
        this.membreId = membreId;
    }

    // Par nom ou email
    public MembreNonTrouveException(String critere) {
        super("Aucun membre trouvé pour : \"" + critere + "\"", 105);
        this.critere = critere;
    }

    public int getMembreId() { return membreId; }
    public String getCritere() { return critere; }
}