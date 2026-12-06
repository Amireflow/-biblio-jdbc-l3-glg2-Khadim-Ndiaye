
package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("student_number"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("email"),
                rs.getString("program"),
                rs.getString("level")
        );
    }

    @Override
    public Student save(Student student) {
        String sql = """
                INSERT INTO student(
                    student_number, last_name, first_name,
                    email, program, level
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, student.getStudentNumber());
            stmt.setString(2, student.getLastName());
            stmt.setString(3, student.getFirstName());
            stmt.setString(4, student.getEmail());
            stmt.setString(5, student.getProgram());
            stmt.setString(6, student.getLevel());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    student.setId(rs.getInt(1));
                }
            }

            return student;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'ajout de l'étudiant.", e);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'étudiant.", e);
        }
    }

    @Override
    public Optional<Student> findById(Connection cnx, int id) {
        String sql = "SELECT * FROM student WHERE id = ?";

        try (PreparedStatement stmt = cnx.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de l'étudiant.", e);
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = "SELECT * FROM student ORDER BY last_name";
        List<Student> students = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                students.add(mapRow(rs));
            }

            return students;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la récupération des étudiants.", e);
        }
    }

    @Override
    public Optional<Student> findByStudentNumber(String studentNumber) {
        String sql = "SELECT * FROM student WHERE LOWER(student_number) = LOWER(?)";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setString(1, studentNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche par matricule.", e);
        }
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        String sql = "SELECT * FROM student WHERE LOWER(email) = LOWER(?)";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche par email.", e);
        }
    }

    @Override
    public List<Student> findByName(String keyword) {
        String sql = """
                SELECT * FROM student
                WHERE LOWER(last_name) LIKE LOWER(?)
                   OR LOWER(first_name) LIKE LOWER(?)
                ORDER BY last_name
                """;

        List<Student> students = new ArrayList<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }

            return students;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche des étudiants.", e);
        }
    }

    @Override
    public boolean update(Student student) {
        String sql = """
                UPDATE student
                SET student_number = ?, last_name = ?, first_name = ?,
                    email = ?, program = ?, level = ?
                WHERE id = ?
                """;

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setString(1, student.getStudentNumber());
            stmt.setString(2, student.getLastName());
            stmt.setString(3, student.getFirstName());
            stmt.setString(4, student.getEmail());
            stmt.setString(5, student.getProgram());
            stmt.setString(6, student.getLevel());
            stmt.setInt(7, student.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification de l'étudiant.", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM student WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression de l'étudiant.", e);
        }
    }

    @Override
    public boolean hasLoans(int studentId) {
        return hasLoanMatching(studentId, "SELECT COUNT(*) FROM loan WHERE student_id = ?");
    }

    @Override
    public boolean hasActiveLoans(int studentId) {
        return hasLoanMatching(studentId, "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL");
    }

    private boolean hasLoanMatching(int studentId, String sql) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement stmt = cnx.prepareStatement(sql)) {

            stmt.setInt(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la vérification des emprunts de l'étudiant.", e);
        }
    }
}
