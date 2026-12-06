
package sn.isi.biblio.dao;

import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface StudentDao extends GenericDao<Student, Integer> {

    Optional<Student> findById(Connection cnx, int id);

    Optional<Student> findByStudentNumber(String studentNumber);

    Optional<Student> findByEmail(String email);

    List<Student> findByName(String keyword);

    boolean hasLoans(int studentId);

    boolean hasActiveLoans(int studentId);
}
