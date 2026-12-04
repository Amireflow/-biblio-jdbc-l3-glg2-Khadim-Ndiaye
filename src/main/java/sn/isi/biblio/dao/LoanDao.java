package sn.isi.biblio.dao;

import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Loan;

import java.util.List;
import java.util.Optional;

public interface LoanDao extends GenericDao<Loan,Integer> {
    Loan save(Loan loan);
    Optional<Loan> findById(int id);
    List<Loan> findAll();
    Boolean update(Loan loan);
    Boolean delete(int id);
}
