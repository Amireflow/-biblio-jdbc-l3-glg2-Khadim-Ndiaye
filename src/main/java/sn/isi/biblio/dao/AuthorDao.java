
package sn.isi.biblio.dao;

import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;

import java.util.List;

public interface AuthorDao extends GenericDao<Author, Integer> {

    List<Author> findByName(String keyword);

    List<Book> findBooksByAuthor(int authorId);

    boolean hasBooks(int authorId);
}
