
package sn.isi.biblio.dao;

import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanDao extends GenericDao<Loan, Integer> {

    Optional<Loan> findById(Connection cnx, int id);

    Loan save(Connection cnx, Loan loan);

    int countActiveByStudent(Connection cnx, int studentId);

    boolean hasOverdueByStudent(Connection cnx, int studentId);

    List<Loan> findActive();

    List<Loan> findOverdue();

    List<Loan> findByStudentId(int studentId);

    boolean registerReturn(
            Connection cnx,
            int loanId,
            LocalDate returnDate,
            int penalty
    );
}
