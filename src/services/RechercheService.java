package services;

import exceptions.MediaNonTrouveException;
import java.util.*;
import java.util.stream.Collectors;
import models.*;

/**
 * Service de recherche optimisé pour les médias de la bibliothèque.
 * <p>
 * Exploite deux index {@link java.util.HashMap} maintenus par {@link Bibliotheque}
 * pour obtenir des performances O(1) sur les lookups par ID, titre exact et type.
 * Les autres recherches (titre partiel, auteur, année) opèrent en O(n).
 * Supporte également une recherche multi-critères combinée.
 */
public class RechercheService {

    private final Map<Integer, Media>      medias;
    private final Map<String, List<Media>> indexParTitre;
    private final Map<String, List<Media>> indexParType;

    public RechercheService(Map<Integer, Media>      medias,
                            Map<String, List<Media>> indexParTitre,
                            Map<String, List<Media>> indexParType) {
        this.medias        = medias;
        this.indexParTitre = indexParTitre;
        this.indexParType  = indexParType;
    }

    /**
     * Recherche un média par son identifiant unique. Complexité O(1).
     *
     * @param id l'identifiant du média
     * @return le média correspondant
     * @throws MediaNonTrouveException si aucun média ne possède cet identifiant
     */
    public Media rechercherParId(int id) throws MediaNonTrouveException {
        Media m = medias.get(id);
        if (m == null) throw new MediaNonTrouveException(id);
        return m;
    }

    // O(1) — index titre exact
    public List<Media> rechercherParTitreExact(String titre) {
        return indexParTitre.getOrDefault(
            titre.toLowerCase(), Collections.emptyList());
    }

    /**
     * Recherche des médias dont le titre contient le mot-clé (insensible à la casse).
     * Complexité O(n). Résultats triés par ordre alphabétique.
     *
     * @param motCle le mot-clé à rechercher dans les titres
     * @return liste des médias correspondants, vide si aucun résultat
     */
    public List<Media> rechercherParTitrePartiel(String motCle) {
        String mc = motCle.toLowerCase();
        return medias.values().stream()
            .filter(m -> m.getTitre().toLowerCase().contains(mc))
            .sorted(Comparator.comparing(Media::getTitre))
            .collect(Collectors.toList());
    }

    // O(n) — auteur
    public List<Media> rechercherParAuteur(String auteur) {
        String a = auteur.toLowerCase();
        return medias.values().stream()
            .filter(m -> m.getAuteur().toLowerCase().contains(a))
            .sorted(Comparator.comparing(Media::getAuteur))
            .collect(Collectors.toList());
    }

    /**
     * Recherche tous les médias d'un type donné via l'index secondaire.
     * Complexité O(1). Retourne une copie de la liste pour éviter les modifications externes.
     *
     * @param type la classe du type de média ({@code Livre.class}, {@code CD.class}…)
     * @return liste des médias du type demandé
     */
    public List<Media> rechercherParType(Class<? extends Media> type) {
        return new ArrayList<>(indexParType.getOrDefault(
            type.getSimpleName(), Collections.emptyList()));
    }

    /**
     * Recherche des médias publiés lors d'une année donnée. Complexité O(n).
     *
     * @param annee l'année de publication à rechercher
     * @return liste des médias correspondants
     */
    public List<Media> rechercherParAnnee(int annee) {
        return medias.values().stream()
            .filter(m -> m.getAnneePublication() == annee)
            .collect(Collectors.toList());
    }

    /**
     * Retourne la liste de tous les médias disponibles à l'emprunt, triés par titre.
     *
     * @return liste des médias disponibles
     */
    public List<Media> rechercherDisponibles() {
        return medias.values().stream()
            .filter(Media::isDisponible)
            .sorted(Comparator.comparing(Media::getTitre))
            .collect(Collectors.toList());
    }

    /**
     * Retourne la liste de tous les médias actuellement empruntés, triés par titre.
     *
     * @return liste des médias empruntés
     */
    public List<Media> rechercherEmpruntes() {
        return medias.values().stream()
            .filter(m -> !m.isDisponible())
            .sorted(Comparator.comparing(Media::getTitre))
            .collect(Collectors.toList());
    }

    /**
     * Recherche multi-critères combinée : mot-clé, type et disponibilité.
     * Chaque critère est optionnel ({@code null} = ignoré).
     * Résultats triés par titre.
     *
     * @param motCle     mot-clé à chercher dans le titre ou l'auteur (peut être {@code null})
     * @param type       type de média à filtrer (peut être {@code null})
     * @param disponible filtre de disponibilité : {@code true}, {@code false} ou {@code null}
     * @return liste des médias correspondant à tous les critères actifs
     */
    public List<Media> rechercherAvancee(String motCle,
                                          Class<? extends Media> type,
                                          Boolean disponible) {
        return medias.values().stream()
            .filter(m -> motCle == null || 
                m.getTitre().toLowerCase().contains(motCle.toLowerCase()) ||
                m.getAuteur().toLowerCase().contains(motCle.toLowerCase()))
            .filter(m -> type == null || 
                m.getClass().getSimpleName().equals(type.getSimpleName()))
            .filter(m -> disponible == null || 
                m.isDisponible() == disponible)
            .sorted(Comparator.comparing(Media::getTitre))
            .collect(Collectors.toList());
    }
}