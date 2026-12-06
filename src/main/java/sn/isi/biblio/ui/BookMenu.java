package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;

import java.util.List;
import java.util.Optional;

public class BookMenu {

    private final BookService bookService;
    private final CategoryService categoryService;
    private final AuthorService authorService;
    private final ConsoleInput input;

    public BookMenu(
            BookService bookService,
            CategoryService categoryService,
            AuthorService authorService,
            ConsoleInput input
    ) {
        this.bookService = bookService;
        this.categoryService = categoryService;
        this.authorService = authorService;
        this.input = input;
    }

    public void show() {
        while (true) {
            System.out.println("\n--- MODULE 3 : LIVRES ---");
            System.out.println("1. Lister les livres (10 par page)");
            System.out.println("2. Lister tous les livres");
            System.out.println("3. Afficher le détail d'un livre");
            System.out.println("4. Ajouter un livre");
            System.out.println("5. Modifier un livre");
            System.out.println("6. Supprimer un livre");
            System.out.println("7. Rechercher un livre");
            System.out.println("0. Retour");

            int choice = input.readInt("Votre choix : ");
            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1:
                        listBooksPaginated();
                        break;
                    case 2:
                        displayBooks(bookService.listAll());
                        break;
                    case 3:
                        showBookDetails();
                        break;
                    case 4:
                        createBook();
                        break;
                    case 5:
                        updateBook();
                        break;
                    case 6:
                        deleteBook();
                        break;
                    case 7:
                        searchBooks();
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (BusinessRuleException | DaoException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void listBooksPaginated() {
        int page = 1;
        while (true) {
            int total = bookService.countAll();
            int totalPages = bookService.getTotalPages();
            if (page > totalPages) {
                page = totalPages;
            }

            System.out.println("\n=== Livres (page " + page + " / " + totalPages + ", total : " + total + ") ===");
            displayBooks(bookService.listPage(page));

            if (totalPages <= 1) {
                return;
            }

            String nav = input.readLine("Navigation ([n] suivant, [p] précédent, [q] quitter) : ").toLowerCase();
            if (nav.equals("n") && page < totalPages) {
                page++;
            } else if (nav.equals("p") && page > 1) {
                page--;
            } else if (nav.equals("q") || (!nav.equals("n") && !nav.equals("p"))) {
                return;
            }
        }
    }

    private void displayBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("Aucun livre trouvé.");
            return;
        }
        System.out.println("\nID | ISBN | Titre | Auteur | Catégorie | Dispo/Total");
        System.out.println("------------------------------------------------------------------");
        for (Book b : books) {
            String authorName = formatAuthorName(b.getAuthor());
            System.out.println(b.getId()
                    + " | " + b.getIsbn()
                    + " | " + b.getTitle()
                    + " | " + authorName
                    + " | " + b.getCategory().getLabel()
                    + " | " + b.getAvailableCopies() + "/" + b.getTotalCopies());
        }
    }

    private void showBookDetails() {
        int id = input.readInt("ID du livre : ");
        Book b = bookService.getDetailsById(id);
        System.out.println("\n=== DÉTAIL DU LIVRE ===");
        System.out.println("ID : " + b.getId());
        System.out.println("ISBN : " + b.getIsbn());
        System.out.println("Titre : " + b.getTitle());
        System.out.println("Auteur : " + formatAuthorName(b.getAuthor()));
        System.out.println("Catégorie : " + b.getCategory().getLabel());
        System.out.println("Année : " + b.getPublicationYear());
        System.out.println("Éditeur : " + (b.getPublisher() != null ? b.getPublisher() : "-"));
        System.out.println("Pages : " + b.getPageCount());
        System.out.println("Exemplaires disponibles / total : " + b.getAvailableCopies() + " / " + b.getTotalCopies());
    }

    private void createBook() {
        String isbn = input.readRequiredString("ISBN : ");
        String title = input.readRequiredString("Titre : ");
        int year = input.readInt("Année de publication : ");
        String publisher = input.readOptionalString("Éditeur (optionnel) : ");
        int pageCount = input.readInt("Nombre de pages : ");
        int totalCopies = input.readInt("Nombre d'exemplaires total : ");

        printCategories();
        int categoryId = input.readInt("ID de la catégorie : ");

        printAuthors();
        int authorId = input.readInt("ID de l'auteur : ");

        Book created = bookService.createBook(
                isbn, title, year, publisher, pageCount, totalCopies, categoryId, authorId
        );
        System.out.println("Livre ajouté (ID : " + created.getId() + ").");
    }

    private void updateBook() {
        int id = input.readInt("ID du livre à modifier : ");
        Book existing = bookService.getDetailsById(id);

        String isbn = input.readStringOrKeep("ISBN", existing.getIsbn());
        String title = input.readStringOrKeep("Titre", existing.getTitle());
        int year = input.readIntOrKeep("Année", existing.getPublicationYear());
        String publisher = input.readStringOrKeep("Éditeur", existing.getPublisher());
        int pageCount = input.readIntOrKeep("Pages", existing.getPageCount());
        int totalCopies = input.readIntOrKeep("Total exemplaires", existing.getTotalCopies());

        printCategories();
        int categoryId = input.readIntOrKeep("ID catégorie", existing.getCategory().getId());

        printAuthors();
        int authorId = input.readIntOrKeep("ID auteur", existing.getAuthor().getId());

        bookService.updateBook(id, isbn, title, year, publisher, pageCount, totalCopies, categoryId, authorId);
        System.out.println("Livre modifié.");
    }

    private void deleteBook() {
        int id = input.readInt("ID du livre à supprimer : ");
        bookService.deleteBook(id);
        System.out.println("Livre supprimé.");
    }

    private void searchBooks() {
        System.out.println("Rechercher par : 1. Titre | 2. ISBN | 3. Auteur | 4. Catégorie");
        int mode = input.readInt("Votre choix : ");
        switch (mode) {
            case 1:
                displayBooks(bookService.searchByTitle(input.readRequiredString("Titre : ")));
                break;
            case 2:
                Optional<Book> found = bookService.searchByIsbn(input.readRequiredString("ISBN : "));
                if (found.isPresent()) {
                    displayBooks(List.of(found.get()));
                } else {
                    System.out.println("Aucun livre trouvé pour cet ISBN.");
                }
                break;
            case 3:
                displayBooks(bookService.searchByAuthorName(input.readRequiredString("Auteur : ")));
                break;
            case 4:
                displayBooks(bookService.searchByCategoryLabel(input.readRequiredString("Catégorie : ")));
                break;
            default:
                System.out.println("Critère invalide.");
        }
    }

    private void printCategories() {
        System.out.println("\nCatégories :");
        for (Category c : categoryService.listAll()) {
            System.out.println("  " + c.getId() + " - " + c.getLabel());
        }
    }

    private void printAuthors() {
        System.out.println("\nAuteurs :");
        for (Author a : authorService.listAll()) {
            System.out.println("  " + a.getId() + " - " + formatAuthorName(a));
        }
    }

    private String formatAuthorName(Author author) {
        if (author.getFirstName() != null) {
            return author.getFirstName() + " " + author.getLastName();
        }
        return author.getLastName();
    }
}
