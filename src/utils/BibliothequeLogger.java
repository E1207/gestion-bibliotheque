package utils;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Logger Singleton du système de bibliothèque.
 * <p>
 * Supporte 4 niveaux de journalisation :
 * <ul>
 *   <li>{@code INFO} – opération normale</li>
 *   <li>{@code WARN} – situation anormale mais récupérable</li>
 *   <li>{@code ERROR} – erreur métier ou technique</li>
 *   <li>{@code AUDIT} – traçabilité des actions sensibles (emprunt, retour, amende)</li>
 * </ul>
 * Chaque message est horodaté, affiché sur la console et écrit dans
 * {@code bibliotheque.log}. Pattern <strong>Singleton</strong> pour garantir
 * une instance unique partagée par tous les services.
 */
public class BibliothequeLogger {

    /*
     * Niveaux de log :
     * INFO  → opération normale
     * WARN  → situation anormale mais récupérable
     * ERROR → erreur métier ou technique
     * AUDIT → traçabilité des actions sensibles (emprunt, retour, amende)
     */

    public enum Niveau { INFO, WARN, ERROR, AUDIT }

    private static final String FICHIER_LOG = "bibliotheque.log";
    private static final DateTimeFormatter FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static BibliothequeLogger instance;
    private boolean                    afficherConsole = true;
    private boolean                    ecrireFichier   = true;

    // Singleton
    private BibliothequeLogger() {}

    public static BibliothequeLogger getInstance() {
        if (instance == null) instance = new BibliothequeLogger();
        return instance;
    }

    // ----------------------------------------------------------------
    // Méthodes publiques
    // ----------------------------------------------------------------

    public void info(String message)  { log(Niveau.INFO,  message); }
    public void warn(String message)  { log(Niveau.WARN,  message); }
    public void error(String message) { log(Niveau.ERROR, message); }
    public void audit(String message) { log(Niveau.AUDIT, message); }

    // ----------------------------------------------------------------
    // Méthode centrale
    // ----------------------------------------------------------------

    private void log(Niveau niveau, String message) {
        String horodatage = LocalDateTime.now().format(FORMAT);
        String ligne = String.format("[%s] [%-5s] %s", horodatage, niveau, message);

        if (afficherConsole) afficherConsole(niveau, ligne);
        if (ecrireFichier)   ecrireFichier(ligne);
    }

    private void afficherConsole(Niveau niveau, String ligne) {
        switch (niveau) {
            case INFO  -> System.out.println("ℹ️  " + ligne);
            case WARN  -> System.out.println("⚠️  " + ligne);
            case ERROR -> System.out.println("❌  " + ligne);
            case AUDIT -> System.out.println("📋  " + ligne);
        }
    }

    private void ecrireFichier(String ligne) {
        try (PrintWriter pw = new PrintWriter(
                new FileWriter(FICHIER_LOG, true))) {
            pw.println(ligne);
        } catch (IOException e) {
            System.err.println("Impossible d'écrire dans le fichier log : "
                + e.getMessage());
        }
    }

    public void setAfficherConsole(boolean v) { this.afficherConsole = v; }
    public void setEcrireFichier(boolean v)   { this.ecrireFichier   = v; }
}