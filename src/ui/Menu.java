package ui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import models.*;
import services.Bibliotheque;
import utils.BibliothequeLogger;

/**
 * Interface utilisateur en ligne de commande (TUI — Text User Interface).
 * <p>
 * Orchestre la navigation entre les sous-menus et délègue toutes les
 * opérations métier à {@link services.Bibliotheque}. La saisie clavier
 * est centralisée dans des méthodes utilitaires privées pour éviter la
 * duplication de code de validation.
 */
public class Menu {

    private static final BibliothequeLogger LOG = BibliothequeLogger.getInstance();

    private final Bibliotheque bib;
    private final Scanner      scanner;
    private       boolean      running;

    // ================================================================
    // Constructeur
    // ================================================================

    public Menu(Bibliotheque bib) {
        this.bib     = bib;
        this.scanner = new Scanner(System.in);
        this.running = true;
    }

    // ================================================================
    // Boucle principale
    // ================================================================

    public void demarrer() {
        afficherBanniere();

        while (running) {
            afficherMenuPrincipal();
            int choix = lireEntierBorne("Votre choix", 0, 6);

            switch (choix) {
                case 1 -> menuMedias();
                case 2 -> menuMembres();
                case 3 -> menuEmprunts();
                case 4 -> menuRecherche();
                case 5 -> bib.afficherStatistiques();
                case 6 -> menuSauvegarde();
                case 0 -> quitter();
            }
        }
    }

    // ================================================================
    // MENU PRINCIPAL
    // ================================================================

    private void afficherMenuPrincipal() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║       BIBLIOTHÈQUE — MENU PRINCIPAL  ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. 📚 Gestion des médias            ║");
        System.out.println("║  2. 👥 Gestion des membres           ║");
        System.out.println("║  3. 🔄 Emprunts / Retours            ║");
        System.out.println("║  4. 🔍 Recherche                     ║");
        System.out.println("║  5. 📊 Statistiques                  ║");
        System.out.println("║  6. 💾 Sauvegarde / Restauration     ║");
        System.out.println("║  0. 🚪 Quitter                       ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    // ================================================================
    // MENU MÉDIAS
    // ================================================================

    private void menuMedias() {
        boolean retour = false;

        while (!retour) {
            System.out.println();
            System.out.println("┌──────────────────────────────────────┐");
            System.out.println("│         GESTION DES MÉDIAS           │");
            System.out.println("├──────────────────────────────────────┤");
            System.out.println("│  1. ➕ Ajouter un média              │");
            System.out.println("│  2. 📋 Voir tous les médias          │");
            System.out.println("│  3. ✏️  Modifier le titre d'un média │");
            System.out.println("│  4. 🗑️  Supprimer un média           │");
            System.out.println("│  5. ✅ Médias disponibles            │");
            System.out.println("│  6. 📤 Médias empruntés              │");
            System.out.println("│  0. ↩️  Retour                       │");
            System.out.println("└──────────────────────────────────────┘");

            int choix = lireEntierBorne("Votre choix", 0, 6);

            switch (choix) {
                case 1 -> ajouterMedia();
                case 2 -> bib.afficherCatalogue();
                case 3 -> modifierTitreMedia();
                case 4 -> supprimerMedia();
                case 5 -> bib.afficherMediasDisponibles();
                case 6 -> bib.afficherMediasEmpruntes();
                case 0 -> retour = true;
            }
        }
    }

    private void ajouterMedia() {
        System.out.println("\n── Quel type de média ? ──");
        System.out.println("  1. 📚 Livre");
        System.out.println("  2. 📰 Magazine");
        System.out.println("  3. 🎵 CD");
        System.out.println("  4. 🎬 DVD");
        System.out.println("  0. ↩️  Annuler");

        int type = lireEntierBorne("Type", 0, 4);
        if (type == 0) return;

        try {
            String titre  = lireChaine("Titre");
            String auteur = lireChaine("Auteur");
            int    annee  = lireEntierBorne("Année de publication", 1450,
                                LocalDate.now().getYear());

            switch (type) {
                case 1 -> {
                    int pages = lireEntierBorne("Nombre de pages", 1, 99999);
                    bib.ajouterMedia(new Livre(titre, auteur, annee, pages));
                }
                case 2 -> {
                    int       num      = lireEntierBorne("Numéro d'édition", 1, 9999);
                    LocalDate parution = lireDate("Date de parution (yyyy-mm-dd)");
                    bib.ajouterMedia(new Magazine(titre, auteur, annee, num, parution));
                }
                case 3 -> {
                    String artiste = lireChaine("Artiste");
                    int    duree   = lireEntierBorne("Durée (secondes)", 1, 99999);
                    bib.ajouterMedia(new CD(titre, auteur, annee, artiste, duree));
                }
                case 4 -> {
                    String real   = lireChaine("Réalisateur");
                    String format = lireChoixParmi("Format", "SD", "HD", "4K");
                    bib.ajouterMedia(new DVD(titre, auteur, annee, real, format));
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Erreur lors de l'ajout : " + e.getMessage());
            LOG.error("Ajout média annulé : " + e.getMessage());
        }
    }

    private void modifierTitreMedia() {
        bib.afficherMediasDisponibles();
        int    id          = lireEntierPositif("ID du média à modifier");
        String nouveauTitre = lireChaine("Nouveau titre");
        bib.modifierTitre(id, nouveauTitre);
    }

    private void supprimerMedia() {
        bib.afficherCatalogue();
        int id = lireEntierPositif("ID du média à supprimer");
        if (confirmer("Confirmer la suppression ?")) {
            bib.supprimerMedia(id);
        } else {
            System.out.println("↩️ Suppression annulée.");
        }
    }

    // ================================================================
    // MENU MEMBRES
    // ================================================================

    private void menuMembres() {
        boolean retour = false;

        while (!retour) {
            System.out.println();
            System.out.println("┌──────────────────────────────────────┐");
            System.out.println("│         GESTION DES MEMBRES          │");
            System.out.println("├──────────────────────────────────────┤");
            System.out.println("│  1. ➕ Inscrire un membre            │");
            System.out.println("│  2. 📋 Voir tous les membres         │");
            System.out.println("│  3. 📜 Historique d'un membre        │");
            System.out.println("│  4. ❌ Désactiver un membre          │");
            System.out.println("│  0. ↩️  Retour                       │");
            System.out.println("└──────────────────────────────────────┘");

            int choix = lireEntierBorne("Votre choix", 0, 4);

            switch (choix) {
                case 1 -> inscrireMembre();
                case 2 -> bib.afficherTousLesMembres();
                case 3 -> consulterHistorique();
                case 4 -> desactiverMembre();
                case 0 -> retour = true;
            }
        }
    }

    private void inscrireMembre() {
        try {
            String nom    = lireChaine("Nom");
            String prenom = lireChaine("Prénom");
            String email  = lireEmail("Email");
            bib.inscrireMembre(new Membre(nom, prenom, email));
        } catch (Exception e) {
            System.out.println("❌ Erreur inscription : " + e.getMessage());
        }
    }

    private void consulterHistorique() {
        int id = lireEntierPositif("ID du membre");
        bib.consulterHistoriqueMembre(id);
    }

    private void desactiverMembre() {
        bib.afficherTousLesMembres();
        int id = lireEntierPositif("ID du membre à désactiver");
        if (confirmer("Confirmer la désactivation ?")) {
            bib.desactiverMembre(id);
        } else {
            System.out.println("↩️ Désactivation annulée.");
        }
    }

    // ================================================================
    // MENU EMPRUNTS / RETOURS
    // ================================================================

    private void menuEmprunts() {
        boolean retour = false;

        while (!retour) {
            System.out.println();
            System.out.println("┌──────────────────────────────────────┐");
            System.out.println("│         EMPRUNTS / RETOURS           │");
            System.out.println("├──────────────────────────────────────┤");
            System.out.println("│  1. 📤 Emprunter un média            │");
            System.out.println("│  2. 📥 Rendre un média               │");
            System.out.println("│  3. 🔴 Voir les retards              │");
            System.out.println("│  0. ↩️  Retour                       │");
            System.out.println("└──────────────────────────────────────┘");

            int choix = lireEntierBorne("Votre choix", 0, 3);

            switch (choix) {
                case 1 -> emprunterMedia();
                case 2 -> rendreMedia();
                case 3 -> bib.afficherEmpruntsEnRetard();
                case 0 -> retour = true;
            }
        }
    }

    private void emprunterMedia() {
        System.out.println();
        bib.afficherMediasDisponibles();
        int mediaId  = lireEntierPositif("ID du média à emprunter");

        System.out.println();
        bib.afficherTousLesMembres();
        int membreId = lireEntierPositif("ID du membre emprunteur");

        bib.emprunterMedia(mediaId, membreId);
    }

    private void rendreMedia() {
        System.out.println();
        bib.afficherMediasEmpruntes();
        int mediaId  = lireEntierPositif("ID du média à rendre");

        System.out.println();
        bib.afficherTousLesMembres();
        int membreId = lireEntierPositif("ID du membre");

        bib.rendreMedia(mediaId, membreId);
    }

    // ================================================================
    // MENU RECHERCHE
    // ================================================================

    private void menuRecherche() {
        boolean retour = false;

        while (!retour) {
            System.out.println();
            System.out.println("┌──────────────────────────────────────┐");
            System.out.println("│             RECHERCHE                │");
            System.out.println("├──────────────────────────────────────┤");
            System.out.println("│  1. 🔤 Par titre                     │");
            System.out.println("│  2. ✍️  Par auteur                   │");
            System.out.println("│  3. 🗂️  Par catégorie (type)         │");
            System.out.println("│  4. 🔍 Recherche avancée             │");
            System.out.println("│  0. ↩️  Retour                       │");
            System.out.println("└──────────────────────────────────────┘");

            int choix = lireEntierBorne("Votre choix", 0, 4);

            switch (choix) {
                case 1 -> rechercherParTitre();
                case 2 -> rechercherParAuteur();
                case 3 -> rechercherParCategorie();
                case 4 -> rechercherAvancee();
                case 0 -> retour = true;
            }
        }
    }

    private void rechercherParTitre() {
        String titre = lireChaine("Titre (ou mot-clé)");
        List<Media> resultats = bib.rechercherParTitre(titre);
        afficherResultatsRecherche(resultats);
    }

    private void rechercherParAuteur() {
        String auteur = lireChaine("Auteur (ou mot-clé)");
        List<Media> resultats = bib.rechercherParAuteur(auteur);
        afficherResultatsRecherche(resultats);
    }

    private void rechercherParCategorie() {
        System.out.println("  1. 📚 Livres");
        System.out.println("  2. 📰 Magazines");
        System.out.println("  3. 🎵 CDs");
        System.out.println("  4. 🎬 DVDs");

        int choix = lireEntierBorne("Catégorie", 1, 4);
        Class<? extends Media> type = switch (choix) {
            case 1 -> Livre.class;
            case 2 -> Magazine.class;
            case 3 -> CD.class;
            case 4 -> DVD.class;
            default -> null;
        };

        if (type != null) {
            afficherResultatsRecherche(bib.rechercherParType(type));
        }
    }

    private void rechercherAvancee() {
        System.out.println("\n── Recherche avancée (laisser vide = ignorer) ──");

        String motCle = lireChaineOptionnelle("Mot-clé (titre ou auteur)");

        System.out.println("Type : 1=Livre  2=Magazine  3=CD  4=DVD  0=Tous");
        int t = lireEntierBorne("Type", 0, 4);
        Class<? extends Media> type = switch (t) {
            case 1 -> Livre.class;
            case 2 -> Magazine.class;
            case 3 -> CD.class;
            case 4 -> DVD.class;
            default -> null;
        };

        System.out.println("Disponibilité : 1=Disponible  2=Emprunté  0=Tous");
        int d = lireEntierBorne("Disponibilité", 0, 2);
        Boolean dispo = switch (d) {
            case 1 -> true;
            case 2 -> false;
            default -> null;
        };

        List<Media> resultats = bib.rechercherAvancee(
            motCle.isEmpty() ? null : motCle, type, dispo);
        afficherResultatsRecherche(resultats);
    }

    private void afficherResultatsRecherche(List<Media> resultats) {
        System.out.println("\n── " + resultats.size() + " résultat(s) ──");
        if (resultats.isEmpty()) {
            System.out.println("  Aucun média trouvé.");
            return;
        }
        resultats.forEach(m -> System.out.printf(
            "  [%d] %-30s %-12s %s%n",
            m.getId(),
            m.getTitre(),
            m.getClass().getSimpleName(),
            m.isDisponible() ? "✅" : "❌"));
    }

    // ================================================================
    // MENU SAUVEGARDE
    // ================================================================

    private void menuSauvegarde() {
        System.out.println();
        System.out.println("┌──────────────────────────────────────┐");
        System.out.println("│       SAUVEGARDE / RESTAURATION      │");
        System.out.println("├──────────────────────────────────────┤");
        System.out.println("│  1. 💾 Sauvegarder maintenant        │");
        System.out.println("│  2. 📂 Restaurer depuis fichier      │");
        System.out.println("│  3. 🗑️  Supprimer la sauvegarde      │");
        System.out.println("│  0. ↩️  Retour                       │");
        System.out.println("└──────────────────────────────────────┘");

        int choix = lireEntierBorne("Votre choix", 0, 3);

        switch (choix) {
            case 1 -> {
                bib.sauvegarder();
                System.out.println("💾 Sauvegarde effectuée.");
            }
            case 2 -> {
                if (confirmer("Restaurer écrasera l'état actuel. Continuer ?")) {
                    bib.restaurer();
                }
            }
            case 3 -> {
                if (confirmer("⚠️ Supprimer définitivement la sauvegarde ?")) {
                    bib.supprimerSauvegarde();
                }
            }
        }
    }

    // ================================================================
    // QUITTER
    // ================================================================

    private void quitter() {
        if (confirmer("Sauvegarder avant de quitter ?")) {
            bib.sauvegarder();
        }
        afficherAuRevoir();
        running = false;
        LOG.info("Application fermée proprement.");
    }

    // ================================================================
    // UTILITAIRES DE SAISIE
    // ================================================================

    /**
     * Lit un entier entre min et max inclus.
     * Redemande tant que la saisie est invalide.
     */
    private int lireEntierBorne(String label, int min, int max) {
        while (true) {
            System.out.print("  " + label + " [" + min + "-" + max + "] : ");
            String ligne = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(ligne);
                if (val >= min && val <= max) return val;
                System.out.println("  ⚠️ Valeur hors limites ("
                    + min + " à " + max + ").");
            } catch (NumberFormatException e) {
                System.out.println("  ⚠️ Entrez un nombre entier.");
            }
        }
    }

    /**
     * Lit un entier > 0 sans borne supérieure.
     */
    private int lireEntierPositif(String label) {
        while (true) {
            System.out.print("  " + label + " : ");
            String ligne = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(ligne);
                if (val > 0) return val;
                System.out.println("  ⚠️ La valeur doit être positive.");
            } catch (NumberFormatException e) {
                System.out.println("  ⚠️ Entrez un nombre entier.");
            }
        }
    }

    /**
     * Lit une chaîne non vide.
     */
    private String lireChaine(String label) {
        while (true) {
            System.out.print("  " + label + " : ");
            String val = scanner.nextLine().trim();
            if (!val.isEmpty()) return val;
            System.out.println("  ⚠️ Ce champ est obligatoire.");
        }
    }

    /**
     * Lit une chaîne optionnelle (peut être vide).
     */
    private String lireChaineOptionnelle(String label) {
        System.out.print("  " + label + " (optionnel) : ");
        return scanner.nextLine().trim();
    }

    /**
     * Lit et valide un email (doit contenir @ et un point).
     */
    private String lireEmail(String label) {
        while (true) {
            System.out.print("  " + label + " : ");
            String val = scanner.nextLine().trim();
            if (val.contains("@") && val.contains(".")) return val;
            System.out.println("  ⚠️ Email invalide (doit contenir @ et .).");
        }
    }

    /**
     * Lit une date au format yyyy-MM-dd.
     */
    private LocalDate lireDate(String label) {
        while (true) {
            System.out.print("  " + label + " : ");
            String val = scanner.nextLine().trim();
            try {
                return LocalDate.parse(val);
            } catch (DateTimeParseException e) {
                System.out.println("  ⚠️ Format attendu : yyyy-MM-dd (ex: 2024-03-15).");
            }
        }
    }

    /**
     * Propose un choix parmi des valeurs fixes.
     */
    private String lireChoixParmi(String label, String... options) {
        System.out.print("  " + label + " [");
        System.out.print(String.join("/", options));
        System.out.print("] : ");
        while (true) {
            String val = scanner.nextLine().trim().toUpperCase();
            for (String opt : options) {
                if (opt.equalsIgnoreCase(val)) return opt;
            }
            System.out.print("  ⚠️ Valeur invalide. Choisissez parmi ["
                + String.join("/", options) + "] : ");
        }
    }

    /**
     * Demande une confirmation oui/non.
     */
    private boolean confirmer(String message) {
        while (true) {
            System.out.print("  " + message + " [o/n] : ");
            String rep = scanner.nextLine().trim().toLowerCase();
            if (rep.equals("o") || rep.equals("oui")) return true;
            if (rep.equals("n") || rep.equals("non")) return false;
            System.out.println("  ⚠️ Répondez par 'o' (oui) ou 'n' (non).");
        }
    }

    // ================================================================
    // VISUELS
    // ================================================================

    private void afficherBanniere() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║                                          ║");
        System.out.println("║       📚  GESTION DE BIBLIOTHÈQUE  📚   ║");
        System.out.println("║                                          ║");
        System.out.println("║       Système de gestion v1.0            ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private void afficherAuRevoir() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   Merci d'avoir utilisé la bibliothèque  ║");
        System.out.println("║              À bientôt ! 👋              ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }
}