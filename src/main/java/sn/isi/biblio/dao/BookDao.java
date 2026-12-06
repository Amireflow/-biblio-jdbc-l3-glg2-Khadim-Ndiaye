
package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book, Integer> {

    Optional<Book> findById(Connection cnx, int id);

    List<Book> findAll(int limit, int offset);

    int countAll();

    List<Book> findByTitle(String keyword);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByAuthor(int authorId);

    List<Book> findByAuthorName(String keyword);

    List<Book> findByCategory(int categoryId);

    List<Book> findByCategoryLabel(String keyword);

    Optional<Book> findDetailsById(Integer id);

    boolean hasActiveLoans(int bookId);

    boolean hasLoans(int bookId);

    boolean decrementAvailableCopies(Connection cnx, int bookId);

    boolean incrementAvailableCopies(Connection cnx, int bookId);
}
