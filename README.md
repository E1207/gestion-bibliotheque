# Système de Gestion de Bibliothèque

Application Java en ligne de commande pour gérer le catalogue, les membres et les emprunts d'une bibliothèque.

---

## Prérequis

- **Java** 16 ou supérieur (`java -version`)
- Aucune dépendance externe — uniquement la bibliothèque standard Java

---

## Compilation

```bash
# Depuis la racine du projet
mkdir -p bin
javac -d bin -sourcepath src -cp src \
    src/exceptions/*.java \
    src/models/*.java \
    src/utils/*.java \
    src/services/*.java \
    src/ui/*.java \
    Main.java
```

---

## Exécution

```bash
java -cp "bin:src" Main
```

> Sur Windows, remplacez `:` par `;` dans le classpath.

---

## Fonctionnalités

### Gestion des médias
- Ajouter / supprimer / modifier des médias (Livre, Magazine, CD, DVD)
- Afficher le catalogue complet ou les médias disponibles / empruntés

### Gestion des membres
- Inscrire un membre (avec validation de l'email)
- Désactiver un compte membre
- Consulter le profil et l'historique d'un membre

### Emprunts / Retours
- Emprunter un média (Livre, Magazine, CD — limite : 5 emprunts simultanés)
- Rendre un média avec calcul automatique d'amende (1 €/jour de retard)
- Afficher les emprunts en retard

### Recherche
- Par titre (partiel, insensible à la casse)
- Par auteur
- Par type (Livre, Magazine, CD, DVD)
- Recherche avancée multi-critères (mot-clé + type + disponibilité)

### Persistance
- Sauvegarde manuelle ou automatique au format binaire (`bibliotheque.dat`)
- Restauration automatique au démarrage
- Écriture atomique avec rotation de sauvegarde (`.bak`)

---

## Structure du projet

```
Projet_Java/
├── Main.java                        # Point d'entrée
├── src/
│   ├── models/
│   │   ├── Media.java               # Classe abstraite de base
│   │   ├── Empruntable.java         # Interface : Livre, Magazine, CD
│   │   ├── Livre.java
│   │   ├── Magazine.java
│   │   ├── CD.java
│   │   ├── DVD.java                 # Non empruntable (consultation sur place)
│   │   ├── Membre.java
│   │   └── Emprunt.java
│   ├── services/
│   │   ├── Bibliotheque.java        # Façade principale (pattern Facade)
│   │   ├── GestionnaireEmprunt.java # Logique métier emprunts/retours
│   │   ├── PersistenceService.java  # Sérialisation / désérialisation
│   │   └── RechercheService.java    # Recherches optimisées avec index
│   ├── exceptions/
│   │   ├── BibliothequeException.java        # Exception racine
│   │   ├── InvalidMediaException.java
│   │   ├── MediaDejaEmprunteException.java
│   │   ├── MediaNonTrouveException.java
│   │   ├── MembreNonTrouveException.java
│   │   └── QuantiteInsuffisanteException.java
│   ├── ui/
│   │   └── Menu.java                # Interface TUI (Text User Interface)
│   └── utils/
│       ├── BibliothequeLogger.java  # Logger Singleton (INFO/WARN/ERROR/AUDIT)
│       └── ValidationUtils.java    # Validateurs statiques
├── uml/
│   └── BibliothequeUML.png          # Diagramme UML de classes
└── README.md
```

---

## Architecture et choix techniques

### Pattern Façade — `Bibliotheque`
La classe `Bibliotheque` est le seul point d'entrée pour le menu. Elle orchestre `GestionnaireEmprunt`, `RechercheService` et `PersistenceService` sans exposer leur complexité.

### Index secondaires — `HashMap`
Deux `HashMap<String, List<Media>>` maintiennent un index par titre et un index par type. Cela permet des recherches par type en O(1) au lieu de parcourir tout le catalogue.

### Interface `Empruntable` — Polymorphisme
`Livre`, `Magazine` et `CD` implémentent `Empruntable`. `GestionnaireEmprunt` utilise `instanceof` pour vérifier la capacité d'emprunt sans couplage fort aux sous-classes.

### Écriture atomique — `PersistenceService`
La sauvegarde écrit d'abord dans un fichier `.tmp`, copie le `.dat` existant en `.bak`, puis renomme `.tmp` → `.dat`. En cas de crash pendant l'écriture, le `.bak` est intact.

### Singleton — `BibliothequeLogger`
Une seule instance du logger est partagée par tous les services pour centraliser la journalisation console et fichier.

---

## Exceptions personnalisées

| Exception | Code | Déclencheur |
|---|---|---|
| `InvalidMediaException` | 104 | Titre vide, année invalide, email sans `@`… |
| `MediaNonTrouveException` | 101 | ID ou critère introuvable dans le catalogue |
| `MembreNonTrouveException` | 105 | ID ou nom introuvable dans le registre |
| `MediaDejaEmprunteException` | 102 | Tentative d'emprunt d'un média déjà pris |
| `QuantiteInsuffisanteException` | 103 | Limite de 5 emprunts simultanés atteinte |
| `BibliothequeException` | 106/107/201/202 | Cas génériques (non empruntable, compte désactivé…) |

---

## Fichiers générés à l'exécution

| Fichier | Description |
|---|---|
| `bibliotheque.dat` | Sauvegarde principale (binaire sérialisé) |
| `bibliotheque.dat.bak` | Sauvegarde de secours (rotation automatique) |
| `bibliotheque.log` | Journal de toutes les opérations |

---

## Données de démonstration

Au premier démarrage (aucune sauvegarde), le programme charge automatiquement :

**Membres :** Alice Dupont, Bob Martin, Clara Bernard  
**Médias :** Clean Code, Design Patterns, Refactoring (Livres) · Science & Vie (Magazine) · Thriller (CD) · Inception (DVD)

---

## Diagramme UML

![Diagramme UML](uml/BibliothequeUML.png)
