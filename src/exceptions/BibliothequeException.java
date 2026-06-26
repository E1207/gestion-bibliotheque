package exceptions;

/**
 * Exception racine du système de gestion de bibliothèque.
 * <p>
 * Toutes les exceptions métier héritent de cette classe.
 * Chaque instance porte un code numérique identifiant la nature de l'erreur :
 * <ul>
 *   <li>{@code 101} – Média introuvable</li>
 *   <li>{@code 102} – Média déjà emprunté</li>
 *   <li>{@code 103} – Quantité / limite dépassée</li>
 *   <li>{@code 104} – Champ invalide (titre, email, année…)</li>
 *   <li>{@code 105} – Membre introuvable</li>
 *   <li>{@code 106} – Média non empruntable</li>
 *   <li>{@code 107} – Média non rendable</li>
 *   <li>{@code 201} – Compte membre désactivé</li>
 *   <li>{@code 202} – Emprunt actif introuvable</li>
 * </ul>
 */
public class BibliothequeException extends Exception {

    private int code;

    public BibliothequeException(String message) {
        super(message);
    }

    public BibliothequeException(String message, int code) {
        super(message);
        this.code = code;
    }

    // Pour enchaîner avec une cause originale
    public BibliothequeException(String message, Throwable cause) {
        super(message, cause);
    }

    public int getCode() { return code; }

    @Override
    public String toString() {
        return String.format("[ERREUR-%d] %s", code, getMessage());
    }
}