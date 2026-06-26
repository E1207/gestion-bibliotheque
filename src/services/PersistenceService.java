package services;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import models.*;
import utils.BibliothequeLogger;

/**
 * Service de persistance par sérialisation Java.
 * <p>
 * Stratégie d'écriture <strong>atomique</strong> : les données sont écrites
 * dans un fichier temporaire ({@code .tmp}), puis renommées sur le fichier
 * principal, évitant toute corruption en cas de crash.
 * Une rotation automatique ({@code .bak}) protège contre la perte de la
 * dernière sauvegarde valide.
 * <p>
 * Fichiers gérés :
 * <ul>
 *   <li>{@code bibliotheque.dat} – sauvegarde principale</li>
 *   <li>{@code bibliotheque.dat.bak} – sauvegarde de secours</li>
 *   <li>{@code bibliotheque.dat.tmp} – écriture atomique</li>
 * </ul>
 */
public class PersistenceService {

    /*
     * ================================================================
     * STRATÉGIE DE PERSISTANCE
     * ================================================================
     * On sérialise un objet snapshot (BibliothèqueSnapshot) qui
     * contient les deux maps + l'historique global + les compteurs
     * d'ID statiques.
     *
     * Fichiers :
     *   bibliotheque.dat       → sauvegarde principale
     *   bibliotheque.dat.bak   → sauvegarde de secours (rotation)
     *   bibliotheque.dat.tmp   → écriture atomique (renommé après)
     *
     * Écriture atomique : on écrit dans .tmp puis on renomme,
     * pour éviter de corrompre le .dat en cas de crash pendant l'écriture.
     * ================================================================
     */

    private static final String FICHIER_PRINCIPAL = "bibliotheque.dat";
    private static final String FICHIER_BACKUP    = "bibliotheque.dat.bak";
    private static final String FICHIER_TMP       = "bibliotheque.dat.tmp";

    private static final BibliothequeLogger LOG =
        BibliothequeLogger.getInstance();

    // ================================================================
    // Snapshot — objet sérialisé
    // ================================================================

    /**
     * Contient tout l'état à sauvegarder.
     * Classe interne statique pour garder PersistenceService propre.
     */
    public static class BibliothequeSnapshot implements Serializable {

        private static final long serialVersionUID = 1L;

        public final HashMap<Integer, Media>        medias;
        public final LinkedHashMap<Integer, Membre> membres;
        public final ArrayList<Emprunt>             historiqueGlobal;

        // Compteurs statiques — on les sauvegarde pour que les IDs
        // reprennent là où ils s'étaient arrêtés
        public final int compteurIdMedia;
        public final int compteurIdMembre;
        public final int compteurIdEmprunt;

        public final String horodatage;

        public BibliothequeSnapshot(
                HashMap<Integer, Media>        medias,
                LinkedHashMap<Integer, Membre> membres,
                ArrayList<Emprunt>             historiqueGlobal,
                int compteurIdMedia,
                int compteurIdMembre,
                int compteurIdEmprunt) {

            this.medias           = medias;
            this.membres          = membres;
            this.historiqueGlobal = historiqueGlobal;
            this.compteurIdMedia  = compteurIdMedia;
            this.compteurIdMembre = compteurIdMembre;
            this.compteurIdEmprunt = compteurIdEmprunt;
            this.horodatage = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
    }

    // ================================================================
    // SAUVEGARDE
    // ================================================================

    public void sauvegarder(Bibliotheque bib) {
        LOG.info("Sauvegarde en cours...");

        BibliothequeSnapshot snapshot = new BibliothequeSnapshot(
            bib.getMedias(),
            bib.getMembres(),
            bib.getHistoriqueGlobal(),
            Media.getCompteurId(),
            Membre.getCompteurId(),
            Emprunt.getCompteurId()
        );

        try {
            // 1. Écriture dans le fichier temporaire
            ecrireSnapshot(snapshot, FICHIER_TMP);

            // 2. Rotation : principal → backup
            Path principal = Paths.get(FICHIER_PRINCIPAL);
            Path backup    = Paths.get(FICHIER_BACKUP);
            Path tmp       = Paths.get(FICHIER_TMP);

            if (Files.exists(principal)) {
                Files.copy(principal, backup,
                    StandardCopyOption.REPLACE_EXISTING);
            }

            // 3. Renommage atomique : tmp → principal
            Files.move(tmp, principal,
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE);

            LOG.audit("SAUVEGARDE OK | médias=" + bib.getMedias().size()
                + " | membres=" + bib.getMembres().size()
                + " | historique=" + bib.getHistoriqueGlobal().size()
                + " | horodatage=" + snapshot.horodatage);

        } catch (NotSerializableException e) {
            LOG.error("Objet non sérialisable : " + e.getMessage());
        } catch (IOException e) {
            LOG.error("Erreur I/O sauvegarde : " + e.getMessage());
            // Tentative de restauration du backup
            tentativeRestaurationBackup();
        }
    }

    private void ecrireSnapshot(BibliothequeSnapshot snapshot, String fichier)
            throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(
                    new FileOutputStream(fichier)))) {
            oos.writeObject(snapshot);
            oos.flush();
        }
    }

    // ================================================================
    // CHARGEMENT
    // ================================================================

    public Optional<BibliothequeSnapshot> charger() {
        // Essai fichier principal
        Optional<BibliothequeSnapshot> snapshot = chargerDepuis(FICHIER_PRINCIPAL);

        // Si raté, essai backup
        if (snapshot.isEmpty()) {
            LOG.warn("Fichier principal illisible, tentative sur le backup...");
            snapshot = chargerDepuis(FICHIER_BACKUP);
        }

        return snapshot;
    }

    private Optional<BibliothequeSnapshot> chargerDepuis(String fichier) {
        Path path = Paths.get(fichier);

        if (!Files.exists(path)) {
            LOG.info("Fichier introuvable : " + fichier);
            return Optional.empty();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(
                    new FileInputStream(fichier)))) {

            BibliothequeSnapshot snapshot =
                (BibliothequeSnapshot) ois.readObject();

            LOG.audit("CHARGEMENT OK | fichier=" + fichier
                + " | horodatage snapshot=" + snapshot.horodatage
                + " | médias=" + snapshot.medias.size()
                + " | membres=" + snapshot.membres.size());

            return Optional.of(snapshot);

        } catch (InvalidClassException e) {
            LOG.error("Version incompatible (serialVersionUID) : "
                + e.getMessage());
        } catch (ClassNotFoundException e) {
            LOG.error("Classe introuvable lors de la désérialisation : "
                + e.getMessage());
        } catch (EOFException e) {
            LOG.error("Fichier corrompu ou tronqué : " + fichier);
        } catch (IOException e) {
            LOG.error("Erreur I/O chargement [" + fichier + "] : "
                + e.getMessage());
        }

        return Optional.empty();
    }

    // ================================================================
    // RESTAURATION dans une Bibliotheque
    // ================================================================

    public boolean restaurer(Bibliotheque bib) {
        Optional<BibliothequeSnapshot> opt = charger();

        if (opt.isEmpty()) {
            LOG.warn("Aucune sauvegarde disponible — démarrage à vide.");
            return false;
        }

        BibliothequeSnapshot snapshot = opt.get();

        try {
            // Restaurer les maps
            bib.getMedias().clear();
            bib.getMedias().putAll(snapshot.medias);

            bib.getMembres().clear();
            bib.getMembres().putAll(snapshot.membres);

            bib.getHistoriqueGlobal().clear();
            bib.getHistoriqueGlobal().addAll(snapshot.historiqueGlobal);

            // Restaurer aussi les index secondaires
            bib.reconstruireIndex();

            // Restaurer les compteurs statiques
            Media.setCompteurId(snapshot.compteurIdMedia);
            Membre.setCompteurId(snapshot.compteurIdMembre);
            Emprunt.setCompteurId(snapshot.compteurIdEmprunt);

            LOG.audit("RESTAURATION OK | "
                + snapshot.medias.size() + " médias, "
                + snapshot.membres.size() + " membres restaurés.");

            System.out.println("✅ État restauré depuis la sauvegarde du "
                + snapshot.horodatage);
            return true;

        } catch (Exception e) {
            LOG.error("Erreur lors de la restauration : " + e.getMessage());
            return false;
        }
    }

    // ================================================================
    // UTILITAIRES
    // ================================================================

    private void tentativeRestaurationBackup() {
        Path backup = Paths.get(FICHIER_BACKUP);
        Path principal = Paths.get(FICHIER_PRINCIPAL);
        if (Files.exists(backup)) {
            try {
                Files.copy(backup, principal,
                    StandardCopyOption.REPLACE_EXISTING);
                LOG.warn("Backup restauré comme fichier principal.");
            } catch (IOException ex) {
                LOG.error("Impossible de restaurer le backup : "
                    + ex.getMessage());
            }
        }
    }

    public boolean sauvegardeExiste() {
        return Files.exists(Paths.get(FICHIER_PRINCIPAL))
            || Files.exists(Paths.get(FICHIER_BACKUP));
    }

    public void supprimerSauvegarde() {
        try {
            Files.deleteIfExists(Paths.get(FICHIER_PRINCIPAL));
            Files.deleteIfExists(Paths.get(FICHIER_BACKUP));
            Files.deleteIfExists(Paths.get(FICHIER_TMP));
            LOG.warn("Fichiers de sauvegarde supprimés.");
        } catch (IOException e) {
            LOG.error("Erreur suppression sauvegarde : " + e.getMessage());
        }
    }
}