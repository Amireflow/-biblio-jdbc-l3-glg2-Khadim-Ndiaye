
package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {

    private static final String SELECT_LOANS = """
            SELECT
                l.id AS loan_id,
                l.loan_date,
                l.due_date,
                l.return_date,
                l.penalty,

                s.id AS student_id,
                s.student_number,
                s.last_name AS student_last_name,
                s.first_name AS student_first_name,
                s.email,
                s.program,
                s.level,

                b.id AS book_id,
                b.isbn,
                b.title,
                b.publication_year,
                b.publisher,
                b.page_count,
                b.total_copies,
                b.available_copies,

                c.id AS category_id,
                c.label AS category_label,

                a.id AS author_id,
                a.last_name AS author_last_name,
                a.first_name AS author_first_name,
                a.nationality

            FROM loan l
            JOIN student s ON l.student_id = s.id
            JOIN book b ON l.book_id = b.id
            JOIN category c ON b.category_id = c.id
            JOIN author a ON b.author_id = a.id
            """;

    private Loan mapRow(ResultSet rs) throws SQLException {

        Student student = new Student(
                rs.getInt("student_id"),
                rs.getString("student_number"),
                rs.getString("student_last_name"),
                rs.getString("student_first_name"),
                rs.getString("email"),
                rs.getString("program"),
                rs.getString("level")
        );

        Category category = new Category(
                rs.getInt("category_id"),
                rs.getString("category_label")
        );

        Author author = new Author(
                rs.getInt("author_id"),
                rs.getString("author_last_name"),
                rs.getString("author_first_name"),
                rs.getString("nationality")
        );

        Book book = new Book(
                rs.getInt("book_id"),
                rs.getString("isbn"),
                rs.getString("title"),
                rs.getInt("publication_year"),
                rs.getString("publisher"),
                rs.getInt("page_count"),
                rs.getInt("total_copies"),
                rs.getInt("available_copies"),
                category,
                author
        );

        Date returnSqlDate = rs.getDate("return_date");

        return new Loan(
                rs.getInt("loan_id"),
                student,
                book,
                rs.getDate("loan_date").toLocalDate(),
                rs.getDate("due_date").toLocalDate(),
                returnSqlDate == null
                        ? null
                        : returnSqlDate.toLocalDate(),
                rs.getInt("penalty")
        );
    }

    @Override
    public Loan save(Loan loan) {

        try (Connection cnx = DatabaseConnection.getConnection()) {
            return save(cnx, loan);

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'ajout de l'emprunt.", e);
        }
    }

    // Cette méthode reçoit la connexion du Service.
    // Elle participe donc à la transaction du Service.
    @Override
    public Loan save(Connection cnx, Loan loan) {

        String sql = """
                INSERT INTO loan(
                    student_id, book_id, loan_date, due_date, penalty
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement stmt = cnx.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, loan.getStudent().getId());
            stmt.setInt(2, loan.getBook().getId());
            stmt.setDate(3, Date.valueOf(loan.getLoanDate()));
            stmt.setDate(4, Date.valueOf(loan.getDueDate()));
            stmt.setInt(5, loan.getPenalty());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    loan.setId(rs.getInt(1));
                }
            }

            return loan;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'enregistrement de l'emprunt.", e);
        }
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'emprunt.", e);
        }
    }

    @Override
    public Optional<Loan> findById(Connection cnx, int id) {
        String sql = SELECT_LOANS + " WHERE l.id = ?";

        try (PreparedStatement stmt = cnx.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'emprunt.", e);
        }
    }

    @Override
    public int countActiveByStudent(Connection cnx, int studentId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL";

        try (PreparedStatement stmt = cnx.prepareStatement(sql)) {
            stmt.setInt(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors du comptage des emprunts en cours.", e);
        }
    }

    @Override
    public boolean hasOverdueByStudent(Connection cnx, int studentId) {
        String sql = """
                SELECT COUNT(*)
                FROM loan
                WHERE student_id = ?
                  AND return_date IS NULL
                  AND due_date < CURRENT_DATE
                """;

        try (PreparedStatement stmt = cnx.prepareStatement(sql)) {
            stmt.setInt(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la vérification des emprunts en retard.", e);
        }
    }

    @Override
    public List<Loan> findAll() {

        String sql = SELECT_LOANS + " ORDER BY l.loan_date DESC";
        List<Loan> loans = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                loans.add(mapRow(rs));
            }

            return loans;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des emprunts.", e);
        }
    }

    @Override
    public List<Loan> findActive() {

        String sql = SELECT_LOANS
                + " WHERE l.return_date IS NULL ORDER BY l.due_date";

        return findLoans(sql);
    }

    @Override
    public List<Loan> findOverdue() {

        String sql = SELECT_LOANS + """
                 WHERE l.return_date IS NULL
                   AND l.due_date < CURRENT_DATE
                 ORDER BY l.due_date
                """;

        return findLoans(sql);
    }

    @Override
    public List<Loan> findByStudentId(int studentId) {

        String sql = SELECT_LOANS
                + " WHERE l.student_id = ? ORDER BY l.loan_date DESC";

        List<Loan> loans = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapRow(rs));
                }
            }

            return loans;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la récupération de l'historique des emprunts.", e
            );
        }
    }

    private List<Loan> findLoans(String sql) {

        List<Loan> loans = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                loans.add(mapRow(rs));
            }

            return loans;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des emprunts.", e);
        }
    }

    @Override
    public boolean registerReturn(
            Connection cnx,
            int loanId,
            LocalDate returnDate,
            int penalty
    ) {

        String sql = """
                UPDATE loan
                SET return_date = ?, penalty = ?
                WHERE id = ? AND return_date IS NULL
                """;

        try (PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(returnDate));
            stmt.setInt(2, penalty);
            stmt.setInt(3, loanId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'enregistrement du retour.", e);
        }
    }

    @Override
    public boolean update(Loan loan) {

        String sql = """
                UPDATE loan
                SET student_id = ?, book_id = ?, loan_date = ?,
                    due_date = ?, return_date = ?, penalty = ?
                WHERE id = ?
                """;

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, loan.getStudent().getId());
            stmt.setInt(2, loan.getBook().getId());
            stmt.setDate(3, Date.valueOf(loan.getLoanDate()));
            stmt.setDate(4, Date.valueOf(loan.getDueDate()));

            if (loan.getReturnDate() == null) {
                stmt.setNull(5, Types.DATE);
            } else {
                stmt.setDate(5, Date.valueOf(loan.getReturnDate()));
            }

            stmt.setInt(6, loan.getPenalty());
            stmt.setInt(7, loan.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification de l'emprunt.", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {

        String sql = "DELETE FROM loan WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de l'emprunt.", e);
        }
    }
}
