package sn.isi.biblio.service;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class LoanService {

    public static final int LOAN_DAYS = 14;
    public static final int MAX_ACTIVE_LOANS = 3;
    public static final int PENALTY_PER_DAY = 100;

    private final LoanDao loanDao;
    private final BookDao bookDao;
    private final StudentDao studentDao;

    public LoanService() {
        this.loanDao = new LoanDaoImpl();
        this.bookDao = new BookDaoImpl();
        this.studentDao = new StudentDaoImpl();
    }

    public LoanService(LoanDao loanDao, BookDao bookDao, StudentDao studentDao) {
        this.loanDao = loanDao;
        this.bookDao = bookDao;
        this.studentDao = studentDao;
    }

    public Loan borrowBook(int studentId, int bookId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                Student student = studentDao.findById(cnx, studentId)
                        .orElseThrow(() -> new BusinessRuleException("Étudiant introuvable (ID : " + studentId + ")."));
                Book book = bookDao.findById(cnx, bookId)
                        .orElseThrow(() -> new BusinessRuleException("Livre introuvable (ID : " + bookId + ")."));

                checkBusinessRules(cnx, student, book);

                LocalDate today = LocalDate.now();
                Loan loan = new Loan(student, book, today, today.plusDays(LOAN_DAYS));
                loanDao.save(cnx, loan);

                if (!bookDao.decrementAvailableCopies(cnx, bookId)) {
                    throw new BusinessRuleException("Aucun exemplaire disponible pour ce livre.");
                }

                cnx.commit();
                book.setAvailableCopies(book.getAvailableCopies() - 1);
                return loan;
            } catch (Exception ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Emprunt impossible.", ex);
        }
    }

    public Loan returnBook(int loanId) {
        return returnBook(loanId, LocalDate.now());
    }

    public Loan returnBook(int loanId, LocalDate returnDate) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                Loan loan = loanDao.findById(cnx, loanId)
                        .orElseThrow(() -> new BusinessRuleException("Emprunt introuvable (ID : " + loanId + ")."));

                if (loan.getReturnDate() != null) {
                    throw new BusinessRuleException("Ce livre a déjà été retourné le " + loan.getReturnDate() + ".");
                }

                int penalty = calculatePenalty(loan.getDueDate(), returnDate);

                if (!loanDao.registerReturn(cnx, loanId, returnDate, penalty)) {
                    throw new BusinessRuleException("Impossible d'enregistrer le retour.");
                }
                if (!bookDao.incrementAvailableCopies(cnx, loan.getBook().getId())) {
                    throw new BusinessRuleException("Impossible de mettre à jour le stock du livre.");
                }

                cnx.commit();
                loan.setReturnDate(returnDate);
                loan.setPenalty(penalty);
                return loan;
            } catch (Exception ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Retour impossible.", ex);
        }
    }

    public List<Loan> listActiveLoans() {
        return loanDao.findActive();
    }

    public List<Loan> listOverdueLoans() {
        return loanDao.findOverdue();
    }

    public List<Loan> listAllLoans() {
        return loanDao.findAll();
    }

    public long getOverdueDays(Loan loan) {
        if (loan.getReturnDate() != null || !LocalDate.now().isAfter(loan.getDueDate())) {
            return 0;
        }
        return ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now());
    }

    public int calculatePenalty(LocalDate dueDate, LocalDate returnDate) {
        if (!returnDate.isAfter(dueDate)) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(dueDate, returnDate);
        return (int) (days * PENALTY_PER_DAY);
    }

    private void checkBusinessRules(Connection cnx, Student student, Book book) {
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("Emprunt refusé : aucun exemplaire disponible.");
        }
        if (loanDao.countActiveByStudent(cnx, student.getId()) >= MAX_ACTIVE_LOANS) {
            throw new BusinessRuleException("Emprunt refusé : l'étudiant a déjà 3 emprunts en cours.");
        }
        if (loanDao.hasOverdueByStudent(cnx, student.getId())) {
            throw new BusinessRuleException("Emprunt refusé : l'étudiant a un emprunt en retard.");
        }
    }
}
