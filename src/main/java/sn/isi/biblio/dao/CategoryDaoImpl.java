
package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CategoryDaoImpl implements CategoryDao {

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(
                rs.getInt("id"),
                rs.getString("label")
        );
    }

    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO category(label) VALUES (?)";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, category.getLabel());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    category.setId(rs.getInt(1));
                }
            }

            return category;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'ajout de la catégorie.", e);
        }
    }

    @Override
    public Optional<Category> findById(Integer id) {
        String sql = "SELECT * FROM category WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de la catégorie.", e);
        }
    }

    @Override
    public Optional<Category> findByLabel(String label) {
        String sql = "SELECT * FROM category WHERE LOWER(label) = LOWER(?)";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setString(1, label);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche par libellé.", e);
        }
    }

    @Override
    public List<Category> findAll() {
        String sql = "SELECT * FROM category ORDER BY label";
        List<Category> categories = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                categories.add(mapRow(rs));
            }

            return categories;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des catégories.", e);
        }
    }

    @Override
    public boolean update(Category category) {
        String sql = "UPDATE category SET label = ? WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setString(1, category.getLabel());
            stmt.setInt(2, category.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification de la catégorie.", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM category WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de la catégorie.", e);
        }
    }

    @Override
    public boolean hasBooks(int categoryId) {
        String sql = "SELECT COUNT(*) FROM book WHERE category_id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la vérification des livres.", e);
        }
    }

    @Override
    public Map<Category, Integer> findAllWithBookCount() {
        String sql = """
                SELECT c.id, c.label, COUNT(b.id) AS book_count
                FROM category c
                LEFT JOIN book b ON b.category_id = c.id
                GROUP BY c.id, c.label
                ORDER BY c.label
                """;
        Map<Category, Integer> result = new LinkedHashMap<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                result.put(mapRow(rs), rs.getInt("book_count"));
            }

            return result;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des catégories avec comptage.", e);
        }
    }
}
