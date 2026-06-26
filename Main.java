import java.time.LocalDate;
import models.*;
import services.Bibliotheque;
import ui.Menu;

/**
 * Point d'entrée de l'application de gestion de bibliothèque.
 * <p>
 * Initialise la {@link services.Bibliotheque}, tente une restauration depuis
 * le fichier de sauvegarde {@code bibliotheque.dat}, charge des données de
 * démonstration au premier démarrage si aucune sauvegarde n'existe,
 * puis lance le menu interactif.
 */
public class Main {
    public static void main(String[] args) {

        Bibliotheque bib = new Bibliotheque();

        // Restauration automatique au démarrage
        boolean restaure = bib.restaurer();

        // Si aucune sauvegarde, on charge des données de démo
        if (!restaure) {
            System.out.println("🆕 Premier démarrage — chargement des données de démonstration.");

            bib.inscrireMembre(new Membre("Dupont",  "Alice", "alice@mail.com"));
            bib.inscrireMembre(new Membre("Martin",  "Bob",   "bob@mail.com"));
            bib.inscrireMembre(new Membre("Bernard", "Clara", "clara@mail.com"));

            bib.ajouterMedia(new Livre("Clean Code",       "R. Martin", 2008, 431));
            bib.ajouterMedia(new Livre("Design Patterns",  "GoF",       1994, 395));
            bib.ajouterMedia(new Livre("Refactoring",      "M. Fowler", 1999, 448));
            bib.ajouterMedia(new Magazine("Science & Vie", "Collectif", 2024,
                              42, LocalDate.of(2024, 3, 1)));
            bib.ajouterMedia(new CD("Thriller", "Sony", 1982,
                              "Michael Jackson", 2520));
            bib.ajouterMedia(new DVD("Inception", "Warner", 2010,
                              "Christopher Nolan", "4K"));
        }

        // Lancement du menu
        new Menu(bib).demarrer();
    }
}