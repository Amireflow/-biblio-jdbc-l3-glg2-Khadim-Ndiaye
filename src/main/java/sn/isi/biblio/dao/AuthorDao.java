package sn.isi.biblio.dao;

import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.Optional;

public interface AuthorDao extends GenericDao<Author,Integer> {
    Author save(Author author);
    Optional<Author> findById(int id);
    List<Author> findAll();
    Boolean update(Author author);
    Boolean delete(int id);

}
