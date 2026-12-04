package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book,Integer> {
    Book save(Book book);
    Optional<Book> findById(int id);
    List<Book> findAll();
    Boolean update(Book book);
    Boolean delete(int id);
}
