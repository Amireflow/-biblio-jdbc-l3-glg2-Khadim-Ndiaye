package sn.isi.biblio.ui;

import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;
import sn.isi.biblio.service.LoanService;
import sn.isi.biblio.service.StatsService;
import sn.isi.biblio.service.StudentService;

import java.util.Scanner;

public class ConsoleApp {

    private final ConsoleInput input;
    private final CategoryService categoryService;
    private final CategoryMenu categoryMenu;
    private final AuthorMenu authorMenu;
    private final BookMenu bookMenu;
    private final StudentMenu studentMenu;
    private final LoanMenu loanMenu;
    private final StatsMenu statsMenu;

    public ConsoleApp(Scanner scanner) {
        this.input = new ConsoleInput(scanner);

        this.categoryService = new CategoryService();
        AuthorService authorService = new AuthorService();
        BookService bookService = new BookService();
        StudentService studentService = new StudentService();
        LoanService loanService = new LoanService();
        StatsService statsService = new StatsService();

        this.categoryMenu = new CategoryMenu(categoryService, input);
        this.authorMenu = new AuthorMenu(authorService, input);
        this.bookMenu = new BookMenu(bookService, categoryService, authorService, input);
        this.studentMenu = new StudentMenu(studentService, input);
        this.loanMenu = new LoanMenu(loanService, input);
        this.statsMenu = new StatsMenu(statsService, input);
    }

    public void run() {
        try {
            categoryService.listAll();
            System.out.println("Connexion à la base de données réussie.");
        } catch (DaoException | IllegalStateException e) {
            System.out.println("Impossible de se connecter à la base : " + e.getMessage());
            return;
        }

        boolean running = true;
        while (running) {
            System.out.println("\n==================================");
            System.out.println("   BIBLIO JDBC L3 - MENU PRINCIPAL");
            System.out.println("==================================");
            System.out.println("1. Gestion des catégories");
            System.out.println("2. Gestion des auteurs");
            System.out.println("3. Gestion des livres");
            System.out.println("4. Gestion des étudiants");
            System.out.println("5. Gestion des emprunts");
            System.out.println("6. Statistiques");
            System.out.println("0. Quitter");

            int choice = input.readInt("Votre choix : ");
            switch (choice) {
                case 1:
                    categoryMenu.show();
                    break;
                case 2:
                    authorMenu.show();
                    break;
                case 3:
                    bookMenu.show();
                    break;
                case 4:
                    studentMenu.show();
                    break;
                case 5:
                    loanMenu.show();
                    break;
                case 6:
                    statsMenu.show();
                    break;
                case 0:
                    System.out.println("Au revoir !");
                    running = false;
                    break;
                default:
                    System.out.println("Choix invalide.");
            }
        }
    }
}
