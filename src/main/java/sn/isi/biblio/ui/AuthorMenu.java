package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.service.AuthorService;

import java.util.List;

public class AuthorMenu {

    private final AuthorService authorService;
    private final ConsoleInput input;

    public AuthorMenu(AuthorService authorService, ConsoleInput input) {
        this.authorService = authorService;
        this.input = input;
    }

    public void show() {
        while (true) {
            System.out.println("\n--- MODULE 2 : AUTEURS ---");
            System.out.println("1. Lister les auteurs");
            System.out.println("2. Ajouter un auteur");
            System.out.println("3. Modifier un auteur");
            System.out.println("4. Supprimer un auteur");
            System.out.println("5. Rechercher un auteur par nom");
            System.out.println("6. Afficher les livres d'un auteur");
            System.out.println("0. Retour");

            int choice = input.readInt("Votre choix : ");
            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1:
                        displayAuthors(authorService.listAll());
                        break;
                    case 2:
                        createAuthor();
                        break;
                    case 3:
                        updateAuthor();
                        break;
                    case 4:
                        deleteAuthor();
                        break;
                    case 5:
                        searchAuthors();
                        break;
                    case 6:
                        listBooksByAuthor();
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (BusinessRuleException | DaoException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void displayAuthors(List<Author> authors) {
        if (authors.isEmpty()) {
            System.out.println("Aucun auteur trouvé.");
            return;
        }
        System.out.println("\nID | Nom | Prénom | Nationalité");
        System.out.println("------------------------------------------");
        for (Author a : authors) {
            System.out.println(a.getId()
                    + " | " + a.getLastName()
                    + " | " + (a.getFirstName() != null ? a.getFirstName() : "-")
                    + " | " + (a.getNationality() != null ? a.getNationality() : "-"));
        }
    }

    private void createAuthor() {
        String lastName = input.readRequiredString("Nom : ");
        String firstName = input.readOptionalString("Prénom (optionnel) : ");
        String nationality = input.readOptionalString("Nationalité (optionnel) : ");
        Author created = authorService.createAuthor(lastName, firstName, nationality);
        System.out.println("Auteur ajouté (ID : " + created.getId() + ").");
    }

    private void updateAuthor() {
        displayAuthors(authorService.listAll());
        int id = input.readInt("ID de l'auteur à modifier : ");
        Author existing = authorService.getById(id);

        String lastName = input.readStringOrKeep("Nom", existing.getLastName());
        String firstName = input.readStringOrKeep("Prénom", existing.getFirstName());
        String nationality = input.readStringOrKeep("Nationalité", existing.getNationality());

        authorService.updateAuthor(id, lastName, firstName, nationality);
        System.out.println("Auteur modifié.");
    }

    private void deleteAuthor() {
        displayAuthors(authorService.listAll());
        int id = input.readInt("ID de l'auteur à supprimer : ");
        authorService.deleteAuthor(id);
        System.out.println("Auteur supprimé.");
    }

    private void searchAuthors() {
        String keyword = input.readRequiredString("Nom à rechercher : ");
        displayAuthors(authorService.searchByName(keyword));
    }

    private void listBooksByAuthor() {
        displayAuthors(authorService.listAll());
        int authorId = input.readInt("ID de l'auteur : ");
        List<Book> books = authorService.listBooksByAuthor(authorId);
        if (books.isEmpty()) {
            System.out.println("Aucun livre pour cet auteur.");
            return;
        }
        for (Book b : books) {
            System.out.println(b.getId() + " | " + b.getIsbn() + " | " + b.getTitle()
                    + " | " + b.getCategory().getLabel()
                    + " | Dispo : " + b.getAvailableCopies() + "/" + b.getTotalCopies());
        }
    }
}
