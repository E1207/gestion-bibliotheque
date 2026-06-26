package services;

import exceptions.*;
import java.util.*;
import java.util.stream.Collectors;
import models.*;
import utils.BibliothequeLogger;
import utils.ValidationUtils;

/**
 * Façade principale du système de gestion de bibliothèque.
 * <p>
 * Orchestre tous les services (emprunts, recherches, persistance) et maintient
 * deux index secondaires en mémoire pour des recherches optimisées O(1) :
 * un index par titre (clé : titre en minuscules) et un index par type de média.
 * <p>
 * Pattern utilisé : <strong>Façade</strong> — les clients (Menu) interagissent
 * uniquement avec cette classe sans connaître les détails des sous-systèmes.
 */
public class Bibliotheque {

    private static final BibliothequeLogger LOG = BibliothequeLogger.getInstance();
    private final PersistenceService persistenceService;

    // ── Méthode de reconstruction des index (après restauration) ────
public void reconstruireIndex() {
    indexParTitre.clear();
    indexParType.clear();

    for (Media media : medias.values()) {
        indexParTitre
            .computeIfAbsent(media.getTitre().toLowerCase(),
                k -> new ArrayList<>())
            .add(media);
        indexParType
            .computeIfAbsent(media.getClass().getSimpleName(),
                k -> new ArrayList<>())
            .add(media);
    }
    LOG.info("Index reconstruits (" + medias.size() + " médias).");
}

// ── Sauvegarde manuelle ─────────────────────────────────────────
public void sauvegarder() {
    persistenceService.sauvegarder(this);
}

// ── Restauration ────────────────────────────────────────────────
public boolean restaurer() {
    return persistenceService.restaurer(this);
}
    // ── Stockage principal ──────────────────────────────────────────
    private final HashMap<Integer, Media>        medias;
    private final LinkedHashMap<Integer, Membre> membres;
    private final ArrayList<Emprunt>             historiqueGlobal;

    // ── Index secondaires ───────────────────────────────────────────
    private final HashMap<String, List<Media>>   indexParTitre;
    private final HashMap<String, List<Media>>   indexParType;

    // ── Services délégués ───────────────────────────────────────────
    private final GestionnaireEmprunt gestionnaireEmprunt;
    private final RechercheService    rechercheService;

    // ────────────────────────────────────────────────────────────────
    public Bibliotheque() {
        this.persistenceService  = new PersistenceService();
        this.medias           = new HashMap<>();
        this.membres          = new LinkedHashMap<>();
        this.historiqueGlobal = new ArrayList<>();
        this.indexParTitre    = new HashMap<>();
        this.indexParType     = new HashMap<>();

        this.gestionnaireEmprunt = new GestionnaireEmprunt();
        this.rechercheService    = new RechercheService(
            medias, indexParTitre, indexParType);

        LOG.info("Bibliothèque initialisée.");
    }

    // ================================================================
    // MÉDIAS — Ajout / Suppression / Modification
    // ================================================================

    /**
     * Ajoute un média au catalogue après validation du titre et de l'année.
     * Met à jour les deux index secondaires.
     *
     * @param media le média à ajouter (ne doit pas être {@code null})
     */
    public void ajouterMedia(Media media) {
        try {
            ValidationUtils.validerTitre(media.getTitre());
            ValidationUtils.validerAnnee(media.getAnneePublication());

            medias.put(media.getId(), media);
            indexParTitre
                .computeIfAbsent(media.getTitre().toLowerCase(),
                    k -> new ArrayList<>())
                .add(media);
            indexParType
                .computeIfAbsent(media.getClass().getSimpleName(),
                    k -> new ArrayList<>())
                .add(media);

            LOG.audit("AJOUT média | ID=" + media.getId()
                + " | type=" + media.getClass().getSimpleName()
                + " | titre=" + media.getTitre());

        } catch (InvalidMediaException e) {
            LOG.error("Échec ajout média : " + e.getMessage());
        }
    }

    /**
     * Supprime un média du catalogue par son identifiant.
     * Refuse la suppression si le média est actuellement emprunté.
     *
     * @param id l'identifiant du média à supprimer
     */
    public void supprimerMedia(int id) {
        try {
            Media media = rechercheService.rechercherParId(id);

            if (!media.isDisponible()) {
                LOG.warn("Suppression refusée — média emprunté : "
                    + media.getTitre());
                System.out.println("⚠️ Impossible : ce média est actuellement emprunté.");
                return;
            }

            medias.remove(id);
            nettoyerIndex(media);

            LOG.audit("SUPPRESSION média | ID=" + id
                + " | titre=" + media.getTitre());

        } catch (MediaNonTrouveException e) {
            LOG.error("Suppression impossible : " + e.getMessage());
        }
    }

    public void modifierTitre(int id, String nouveauTitre) {
        try {
            ValidationUtils.validerTitre(nouveauTitre);
            Media media = rechercheService.rechercherParId(id);

            String ancienTitre = media.getTitre();

            // Mise à jour index titre
            nettoyerIndexTitre(media);
            media.setTitre(nouveauTitre);
            indexParTitre
                .computeIfAbsent(nouveauTitre.toLowerCase(),
                    k -> new ArrayList<>())
                .add(media);

            LOG.audit("MODIFICATION titre | ID=" + id
                + " | \"" + ancienTitre + "\" → \"" + nouveauTitre + "\"");

        } catch (InvalidMediaException | MediaNonTrouveException e) {
            LOG.error("Modification échouée : " + e.getMessage());
        }
    }

    // ================================================================
    // MEMBRES — Inscription / Désactivation / Consultation
    // ================================================================

    /**
     * Inscrit un nouveau membre après validation de l'adresse email.
     *
     * @param membre le membre à inscrire
     */
    public void inscrireMembre(Membre membre) {
        try {
            ValidationUtils.validerEmail(membre.getEmail());
            membres.put(membre.getIdMembre(), membre);

            LOG.audit("INSCRIPTION membre | ID=" + membre.getIdMembre()
                + " | " + membre.getPrenom() + " " + membre.getNom());

        } catch (InvalidMediaException e) {
            LOG.error("Inscription échouée : " + e.getMessage());
        }
    }

    public void desactiverMembre(int id) {
        try {
            Membre membre = rechercherMembreParId(id);

            if (!membre.getEmpruntsActuels().isEmpty()) {
                LOG.warn("Désactivation refusée — emprunts en cours : "
                    + membre.getPrenom());
                System.out.println("⚠️ Ce membre a "
                    + membre.getNbEmpruntsActuels()
                    + " emprunt(s) en cours.");
                return;
            }

            membre.setActif(false);
            LOG.audit("DÉSACTIVATION membre | ID=" + id
                + " | " + membre.getPrenom() + " " + membre.getNom());

        } catch (MembreNonTrouveException e) {
            LOG.error(e.getMessage());
        }
    }

    public void consulterHistoriqueMembre(int membreId) {
        try {
            Membre membre = rechercherMembreParId(membreId);
            membre.afficherProfil();
            LOG.info("Consultation historique | membre ID=" + membreId);
        } catch (MembreNonTrouveException e) {
            LOG.error(e.getMessage());
        }
    }

    // ================================================================
    // EMPRUNT
    // ================================================================

    /**
     * Effectue l'emprunt d'un média par un membre.
     * Délègue la logique métier à {@link GestionnaireEmprunt}.
     *
     * @param mediaId  l'identifiant du média à emprunter
     * @param membreId l'identifiant du membre emprunteur
     */
    public void emprunterMedia(int mediaId, int membreId) {
        try {
            Media  media  = rechercheService.rechercherParId(mediaId);
            Membre membre = rechercherMembreParId(membreId);

            Emprunt emprunt = gestionnaireEmprunt.emprunter(media, membre);
            historiqueGlobal.add(emprunt);

            LOG.audit("EMPRUNT | media=\"" + media.getTitre()
                + "\" | membre=" + membre.getPrenom() + " " + membre.getNom()
                + " | retour prévu=" + emprunt.getDateRetourPrevue());

        } catch (MediaNonTrouveException e) {
            LOG.error("Emprunt échoué — média introuvable : " + e.getMessage());
        } catch (MembreNonTrouveException e) {
            LOG.error("Emprunt échoué — membre introuvable : " + e.getMessage());
        } catch (MediaDejaEmprunteException e) {
            LOG.warn("Emprunt refusé — déjà emprunté : " + e.getMessage());
            System.out.println("❌ " + e.getMessage());
        } catch (BibliothequeException e) {
            LOG.warn("Emprunt refusé : " + e.getMessage());
            System.out.println("❌ " + e.getMessage());
        }
    }

    // ================================================================
    // RETOUR
    // ================================================================

    /**
     * Enregistre le retour d'un média par un membre et calcule l'éventuelle amende.
     *
     * @param mediaId  l'identifiant du média rendu
     * @param membreId l'identifiant du membre qui rend le média
     */
    public void rendreMedia(int mediaId, int membreId) {
        try {
            Media  media  = rechercheService.rechercherParId(mediaId);
            Membre membre = rechercherMembreParId(membreId);

            Emprunt emprunt = gestionnaireEmprunt.rendre(media, membre);

            String logMsg = "RETOUR | media=\"" + media.getTitre()
                + "\" | membre=" + membre.getPrenom() + " " + membre.getNom();

            if (emprunt.getAmende() > 0) {
                logMsg += String.format(" | amende=%.2f€ (%d j. de retard)",
                    emprunt.getAmende(),
                    (int)(emprunt.getAmende()
                        / Emprunt.AMENDE_PAR_JOUR));
                LOG.audit(logMsg);
                System.out.printf("💰 Amende : %.2f € à régler.%n",
                    emprunt.getAmende());
            } else {
                LOG.audit(logMsg);
            }

        } catch (MediaNonTrouveException | MembreNonTrouveException e) {
            LOG.error("Retour échoué : " + e.getMessage());
        } catch (BibliothequeException e) {
            LOG.warn("Retour échoué : " + e.getMessage());
            System.out.println("❌ " + e.getMessage());
        }
    }

    // ================================================================
    // RECHERCHES — délégation au RechercheService
    // ================================================================

    public List<Media> rechercherParTitre(String titre) {
        LOG.info("Recherche par titre : \"" + titre + "\"");
        List<Media> r = rechercheService.rechercherParTitrePartiel(titre);
        if (r.isEmpty()) LOG.warn("Aucun résultat pour : \"" + titre + "\"");
        return r;
    }

    public List<Media> rechercherParAuteur(String auteur) {
        LOG.info("Recherche par auteur : \"" + auteur + "\"");
        return rechercheService.rechercherParAuteur(auteur);
    }

    public List<Media> rechercherParType(Class<? extends Media> type) {
        LOG.info("Recherche par type : " + type.getSimpleName());
        return rechercheService.rechercherParType(type);
    }

    public List<Media> rechercherAvancee(String motCle,
                                          Class<? extends Media> type,
                                          Boolean disponible) {
        LOG.info("Recherche avancée | motCle=" + motCle
            + " | type=" + (type != null ? type.getSimpleName() : "*")
            + " | disponible=" + disponible);
        return rechercheService.rechercherAvancee(motCle, type, disponible);
    }

    // ================================================================
    // AFFICHAGE
    // ================================================================

    public void afficherCatalogue() {
        System.out.println("\n══════════════════════════════════════════");
        System.out.println("  CATALOGUE — " + medias.size() + " média(s)");
        System.out.println("══════════════════════════════════════════");
        if (medias.isEmpty()) {
            System.out.println("  (vide)");
            return;
        }
        medias.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(e -> {
                e.getValue().afficherDetails();
                System.out.println("──────────────────────────────────────────");
            });
    }

    public void afficherMediasDisponibles() {
        List<Media> dispo = rechercheService.rechercherDisponibles();
        System.out.println("\n✅ DISPONIBLES : " + dispo.size());
        dispo.forEach(m -> System.out.println(
            "   [" + m.getId() + "] " + m.getTitre()
            + " — " + m.getClass().getSimpleName()));
    }

    public void afficherMediasEmpruntes() {
        List<Media> empruntes = rechercheService.rechercherEmpruntes();
        System.out.println("\n📤 EMPRUNTÉS : " + empruntes.size());
        empruntes.forEach(m -> System.out.println(
            "   [" + m.getId() + "] " + m.getTitre()
            + " — " + m.getClass().getSimpleName()));
    }

    public void afficherEmpruntsEnRetard() {
        List<Emprunt> retards = membres.values().stream()
            .flatMap(m -> m.getEmpruntsEnRetard().stream())
            .collect(Collectors.toList());

        System.out.println("\n🔴 EN RETARD : " + retards.size());
        if (retards.isEmpty()) {
            System.out.println("   Aucun retard ✅");
            return;
        }
        retards.forEach(e -> System.out.printf(
            "   → %s %s | \"%s\" | amende : %.2f €%n",
            e.getMembre().getPrenom(),
            e.getMembre().getNom(),
            e.getMedia().getTitre(),
            e.getAmendeCourante()));
    }

    public void afficherStatistiques() {
        long nbLivres    = rechercheService.rechercherParType(Livre.class).size();
        long nbMagazines = rechercheService.rechercherParType(Magazine.class).size();
        long nbCDs       = rechercheService.rechercherParType(CD.class).size();
        long nbDVDs      = rechercheService.rechercherParType(DVD.class).size();
        long nbDispo     = rechercheService.rechercherDisponibles().size();
        long nbEmpruntes = rechercheService.rechercherEmpruntes().size();

        System.out.println("\n📊 STATISTIQUES");
        System.out.println("   Total médias     : " + medias.size());
        System.out.printf ("   📚 Livres        : %d%n", nbLivres);
        System.out.printf ("   📰 Magazines     : %d%n", nbMagazines);
        System.out.printf ("   🎵 CDs           : %d%n", nbCDs);
        System.out.printf ("   🎬 DVDs          : %d%n", nbDVDs);
        System.out.println("   ─────────────────────");
        System.out.println("   ✅ Disponibles   : " + nbDispo);
        System.out.println("   📤 Empruntés     : " + nbEmpruntes);
        System.out.println("   👥 Membres       : " + membres.size());
        System.out.println("   📋 Emprunts total: " + historiqueGlobal.size());
    }

    // ================================================================
    // UTILITAIRES PRIVÉS
    // ================================================================

    private Membre rechercherMembreParId(int id) throws MembreNonTrouveException {
        Membre m = membres.get(id);
        if (m == null) throw new MembreNonTrouveException(id);
        return m;
    }

    private void nettoyerIndex(Media media) {
        nettoyerIndexTitre(media);
        String type = media.getClass().getSimpleName();
        List<Media> parType = indexParType.get(type);
        if (parType != null) {
            parType.remove(media);
            if (parType.isEmpty()) indexParType.remove(type);
        }
    }

    private void nettoyerIndexTitre(Media media) {
        String cle = media.getTitre().toLowerCase();
        List<Media> parTitre = indexParTitre.get(cle);
        if (parTitre != null) {
            parTitre.remove(media);
            if (parTitre.isEmpty()) indexParTitre.remove(cle);
        }
    }

    // Getters
    public HashMap<Integer, Media>        getMedias()          { return medias; }
    public LinkedHashMap<Integer, Membre> getMembres()         { return membres; }
    public ArrayList<Emprunt>             getHistoriqueGlobal(){ return historiqueGlobal; }

    public void afficherTousLesMembres() {
        System.out.println("\n══════════════════════════════════════════");
        System.out.println("  MEMBRES — " + membres.size() + " membre(s)");
        System.out.println("══════════════════════════════════════════");
        if (membres.isEmpty()) {
            System.out.println("  (aucun membre)");
            return;
        }
        membres.values().forEach(m -> System.out.printf(
            "  [%d] %-20s %-20s %s %s%n",
            m.getIdMembre(),
            m.getPrenom() + " " + m.getNom(),
            m.getEmail(),
            m.isActif() ? "✅" : "❌",
            m.getNbEmpruntsActuels() > 0
                ? "(" + m.getNbEmpruntsActuels() + " emprunt(s))" : ""));
    }

    public void supprimerSauvegarde() {
        persistenceService.supprimerSauvegarde();
    }

}