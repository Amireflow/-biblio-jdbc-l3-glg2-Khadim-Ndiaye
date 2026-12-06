package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class StatsDaoImpl implements StatsDao {

    @Override
    public Map<String, Integer> findTopBorrowedBooks(int limit) {
        String sql = """
                SELECT b.title, COUNT(l.id) AS loan_count
                FROM book b
                LEFT JOIN loan l ON l.book_id = b.id
                GROUP BY b.id, b.title
                ORDER BY loan_count DESC, b.title ASC
                LIMIT ?
                """;
        Map<String, Integer> stats = new LinkedHashMap<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    stats.put(rs.getString("title"), rs.getInt("loan_count"));
                }
            }

            return stats;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors du calcul des livres les plus empruntés.", e);
        }
    }

    @Override
    public Map<String, Integer> findLoanCountByCategory() {
        String sql = """
                SELECT c.label, COUNT(l.id) AS loan_count
                FROM category c
                LEFT JOIN book b ON b.category_id = c.id
                LEFT JOIN loan l ON l.book_id = b.id
                GROUP BY c.id, c.label
                ORDER BY loan_count DESC, c.label ASC
                """;
        Map<String, Integer> stats = new LinkedHashMap<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                stats.put(rs.getString("label"), rs.getInt("loan_count"));
            }

            return stats;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors du calcul des emprunts par catégorie.", e);
        }
    }

    @Override
    public Map<String, Integer> findTopActiveStudents(int limit) {
        String sql = """
                SELECT s.student_number, s.first_name, s.last_name, COUNT(l.id) AS loan_count
                FROM student s
                LEFT JOIN loan l ON l.student_id = s.id
                GROUP BY s.id, s.student_number, s.first_name, s.last_name
                ORDER BY loan_count DESC, s.last_name ASC, s.first_name ASC
                LIMIT ?
                """;
        Map<String, Integer> stats = new LinkedHashMap<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String label = rs.getString("first_name") + " "
                            + rs.getString("last_name") + " ("
                            + rs.getString("student_number") + ")";
                    stats.put(label, rs.getInt("loan_count"));
                }
            }

            return stats;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors du calcul des étudiants les plus actifs.", e);
        }
    }

    @Override
    public double findOccupancyRate() {
        String sql = """
                SELECT
                    CASE
                        WHEN COALESCE(SUM(total_copies), 0) = 0 THEN 0.0
                        ELSE ROUND((SUM(total_copies - available_copies) * 100.0) / SUM(total_copies), 2)
                    END AS occupancy_rate
                FROM book
                """;

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("occupancy_rate");
            }

            return 0.0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors du calcul du taux d'occupation du fonds.", e);
        }
    }
}
