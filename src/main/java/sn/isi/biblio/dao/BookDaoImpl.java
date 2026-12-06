
package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    private static final String SELECT_BOOKS = """
            SELECT b.*,
                   c.label AS category_label,
                   a.last_name AS author_last_name,
                   a.first_name AS author_first_name,
                   a.nationality AS author_nationality
            FROM book b
            JOIN category c ON b.category_id = c.id
            JOIN author a ON b.author_id = a.id
            """;

    private Book mapRow(ResultSet rs) throws SQLException {
        Category category = new Category(
                rs.getInt("category_id"),
                rs.getString("category_label")
        );

        Author author = new Author(
                rs.getInt("author_id"),
                rs.getString("author_last_name"),
                rs.getString("author_first_name"),
                rs.getString("author_nationality")
        );

        return new Book(
                rs.getInt("id"),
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
    }

    @Override
    public Book save(Book book) {
        String sql = """
                INSERT INTO book(
                    isbn, title, publication_year, publisher,
                    page_count, total_copies, available_copies,
                    category_id, author_id
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setInt(3, book.getPublicationYear());
            stmt.setString(4, book.getPublisher());
            stmt.setInt(5, book.getPageCount());
            stmt.setInt(6, book.getTotalCopies());
            stmt.setInt(7, book.getAvailableCopies());
            stmt.setInt(8, book.getCategory().getId());
            stmt.setInt(9, book.getAuthor().getId());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    book.setId(rs.getInt(1));
                }
            }

            return book;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'ajout du livre.", e);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche du livre.", e);
        }
    }

    @Override
    public Optional<Book> findById(Connection cnx, int id) {
        String sql = SELECT_BOOKS + " WHERE b.id = ?";

        try (PreparedStatement stmt = cnx.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche du livre.", e);
        }
    }

    @Override
    public Optional<Book> findDetailsById(Integer id) {
        return findById(id);
    }

    @Override
    public List<Book> findAll() {
        String sql = SELECT_BOOKS + " ORDER BY b.title";
        List<Book> books = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                books.add(mapRow(rs));
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des livres.", e);
        }
    }

    @Override
    public List<Book> findAll(int limit, int offset) {
        String sql = SELECT_BOOKS + " ORDER BY b.title LIMIT ? OFFSET ?";
        List<Book> books = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            stmt.setInt(2, offset);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération paginée des livres.", e);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM book";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors du comptage des livres.", e);
        }
    }

    @Override
    public List<Book> findByTitle(String keyword) {
        return findByCondition(
                "LOWER(b.title) LIKE LOWER(?)",
                "%" + keyword + "%"
        );
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        String sql = SELECT_BOOKS + " WHERE b.isbn = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setString(1, isbn);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche par ISBN.", e);
        }
    }

    @Override
    public List<Book> findByAuthor(int authorId) {
        return findByCondition("b.author_id = ?", authorId);
    }

    @Override
    public List<Book> findByAuthorName(String keyword) {
        String sql = SELECT_BOOKS + """
                WHERE LOWER(a.last_name) LIKE LOWER(?)
                   OR LOWER(a.first_name) LIKE LOWER(?)
                ORDER BY b.title
                """;
        List<Book> books = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche des livres par auteur.", e);
        }
    }

    @Override
    public List<Book> findByCategory(int categoryId) {
        return findByCondition("b.category_id = ?", categoryId);
    }

    @Override
    public List<Book> findByCategoryLabel(String keyword) {
        return findByCondition("LOWER(c.label) LIKE LOWER(?)", "%" + keyword + "%");
    }

    private List<Book> findByCondition(String condition, Object value) {
        String sql = SELECT_BOOKS + " WHERE " + condition + " ORDER BY b.title";
        List<Book> books = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            if (value instanceof String) {
                stmt.setString(1, (String) value);
            } else {
                stmt.setInt(1, (Integer) value);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche des livres.", e);
        }
    }

    @Override
    public boolean update(Book book) {
        String sql = """
                UPDATE book
                SET isbn = ?, title = ?, publication_year = ?,
                    publisher = ?, page_count = ?, total_copies = ?,
                    available_copies = ?, category_id = ?, author_id = ?
                WHERE id = ?
                """;

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setInt(3, book.getPublicationYear());
            stmt.setString(4, book.getPublisher());
            stmt.setInt(5, book.getPageCount());
            stmt.setInt(6, book.getTotalCopies());
            stmt.setInt(7, book.getAvailableCopies());
            stmt.setInt(8, book.getCategory().getId());
            stmt.setInt(9, book.getAuthor().getId());
            stmt.setInt(10, book.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification du livre.", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM book WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression du livre.", e);
        }
    }

    @Override
    public boolean hasActiveLoans(int bookId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE book_id = ? AND return_date IS NULL";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la vérification des emprunts.", e);
        }
    }

    @Override
    public boolean hasLoans(int bookId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE book_id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la vérification de l'historique des emprunts.", e);
        }
    }

    @Override
    public boolean decrementAvailableCopies(Connection cnx, int bookId) {
        String sql = """
                UPDATE book
                SET available_copies = available_copies - 1
                WHERE id = ? AND available_copies > 0
                """;

        try (PreparedStatement stmt = cnx.prepareStatement(sql)) {
            stmt.setInt(1, bookId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la diminution du stock.", e);
        }
    }

    @Override
    public boolean incrementAvailableCopies(Connection cnx, int bookId) {
        String sql = """
                UPDATE book
                SET available_copies = available_copies + 1
                WHERE id = ? AND available_copies < total_copies
                """;

        try (PreparedStatement stmt = cnx.prepareStatement(sql)) {
            stmt.setInt(1, bookId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'augmentation du stock.", e);
        }
    }
}
