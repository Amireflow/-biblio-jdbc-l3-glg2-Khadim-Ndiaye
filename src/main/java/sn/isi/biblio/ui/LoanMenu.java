package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.service.LoanService;

import java.util.List;

public class LoanMenu {

    private final LoanService loanService;
    private final ConsoleInput input;

    public LoanMenu(LoanService loanService, ConsoleInput input) {
        this.loanService = loanService;
        this.input = input;
    }

    public void show() {
        while (true) {
            System.out.println("\n--- MODULE 5 : EMPRUNTS ---");
            System.out.println("1. Enregistrer un emprunt (+14 jours)");
            System.out.println("2. Enregistrer un retour");
            System.out.println("3. Lister les emprunts en cours");
            System.out.println("4. Lister les emprunts en retard");
            System.out.println("5. Lister tous les emprunts");
            System.out.println("0. Retour");

            int choice = input.readInt("Votre choix : ");
            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1:
                        borrowBook();
                        break;
                    case 2:
                        returnBook();
                        break;
                    case 3:
                        displayLoans(loanService.listActiveLoans(), false);
                        break;
                    case 4:
                        displayLoans(loanService.listOverdueLoans(), true);
                        break;
                    case 5:
                        displayLoans(loanService.listAllLoans(), false);
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (BusinessRuleException | DaoException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void borrowBook() {
        int studentId = input.readInt("ID de l'étudiant : ");
        int bookId = input.readInt("ID du livre : ");

        Loan loan = loanService.borrowBook(studentId, bookId);
        System.out.println("Emprunt #" + loan.getId() + " enregistré. Retour prévu le : " + loan.getDueDate());
    }

    private void returnBook() {
        displayLoans(loanService.listActiveLoans(), false);
        int loanId = input.readInt("ID de l'emprunt à retourner : ");

        Loan returned = loanService.returnBook(loanId);
        System.out.println("Retour enregistré le " + returned.getReturnDate() + ".");
        if (returned.getPenalty() > 0) {
            System.out.println("Pénalité de retard : " + returned.getPenalty() + " FCFA.");
        }
    }

    private void displayLoans(List<Loan> loans, boolean overdueOnly) {
        if (loans.isEmpty()) {
            System.out.println("Aucun emprunt trouvé.");
            return;
        }
        System.out.println();
        for (Loan l : loans) {
            String student = l.getStudent().getFirstName() + " " + l.getStudent().getLastName()
                    + " (" + l.getStudent().getStudentNumber() + ")";
            long overdueDays = loanService.getOverdueDays(l);
            if (overdueOnly) {
                long penalty = overdueDays * LoanService.PENALTY_PER_DAY;
                System.out.println("#" + l.getId()
                        + " | " + student
                        + " | " + l.getBook().getTitle()
                        + " | Échéance : " + l.getDueDate()
                        + " | Retard : " + overdueDays + " jour(s)"
                        + " | Pénalité : " + penalty + " FCFA");
            } else {
                String retour = l.getReturnDate() != null ? l.getReturnDate().toString() : "En cours";
                System.out.println("#" + l.getId()
                        + " | " + student
                        + " | " + l.getBook().getTitle()
                        + " | Emprunt : " + l.getLoanDate()
                        + " | Échéance : " + l.getDueDate()
                        + " | Retour : " + retour);
            }
        }
    }
}
