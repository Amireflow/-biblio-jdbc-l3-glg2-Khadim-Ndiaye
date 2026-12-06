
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

public class AuthorDaoImpl implements AuthorDao {

    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(
                rs.getInt("id"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("nationality")
        );
    }

    private Book mapBookRow(ResultSet rs) throws SQLException {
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
    public Author save(Author author) {
        String sql = """
                INSERT INTO author(last_name, first_name, nationality)
                VALUES (?, ?, ?)
                """;

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, author.getLastName());
            stmt.setString(2, author.getFirstName());
            stmt.setString(3, author.getNationality());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    author.setId(rs.getInt(1));
                }
            }

            return author;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'ajout de l'auteur.", e);
        }
    }

    @Override
    public Optional<Author> findById(Integer id) {
        String sql = "SELECT * FROM author WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'auteur.", e);
        }
    }

    @Override
    public List<Author> findAll() {
        String sql = "SELECT * FROM author ORDER BY last_name";
        List<Author> authors = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                authors.add(mapRow(rs));
            }

            return authors;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des auteurs.", e);
        }
    }

    @Override
    public List<Author> findByName(String keyword) {
        String sql = """
                SELECT * FROM author
                WHERE LOWER(last_name) LIKE LOWER(?)
                   OR LOWER(first_name) LIKE LOWER(?)
                ORDER BY last_name, first_name
                """;

        List<Author> authors = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    authors.add(mapRow(rs));
                }
            }

            return authors;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche des auteurs.", e);
        }
    }

    @Override
    public List<Book> findBooksByAuthor(int authorId) {
        String sql = """
                SELECT b.*,
                       c.label AS category_label,
                       a.id AS author_id,
                       a.last_name AS author_last_name,
                       a.first_name AS author_first_name,
                       a.nationality AS author_nationality
                FROM book b
                JOIN category c ON b.category_id = c.id
                JOIN author a ON b.author_id = a.id
                WHERE a.id = ?
                ORDER BY b.title
                """;

        List<Book> books = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, authorId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(mapBookRow(rs));
                }
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des livres de l'auteur.", e);
        }
    }

    @Override
    public boolean update(Author author) {
        String sql = """
                UPDATE author
                SET last_name = ?, first_name = ?, nationality = ?
                WHERE id = ?
                """;

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setString(1, author.getLastName());
            stmt.setString(2, author.getFirstName());
            stmt.setString(3, author.getNationality());
            stmt.setInt(4, author.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification de l'auteur.", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM author WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de l'auteur.", e);
        }
    }

    @Override
    public boolean hasBooks(int authorId) {
        String sql = "SELECT COUNT(*) FROM book WHERE author_id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, authorId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la vérification des livres de l'auteur.", e);
        }
    }
}
