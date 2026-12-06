package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;

import java.util.List;

public class AuthorService {

    private final AuthorDao authorDao;

    public AuthorService() {
        this.authorDao = new AuthorDaoImpl();
    }

    public Author createAuthor(String lastName, String firstName, String nationality) {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new BusinessRuleException("Le nom de l'auteur est obligatoire.");
        }

        Author author = new Author(
                0,
                lastName.trim(),
                firstName != null && !firstName.trim().isEmpty() ? firstName.trim() : null,
                nationality != null && !nationality.trim().isEmpty() ? nationality.trim() : null
        );
        return authorDao.save(author);
    }

    public Author updateAuthor(int id, String lastName, String firstName, String nationality) {
        Author existing = getById(id);

        if (lastName == null || lastName.trim().isEmpty()) {
            throw new BusinessRuleException("Le nom de l'auteur est obligatoire.");
        }

        existing.setLastName(lastName.trim());
        existing.setFirstName(firstName != null && !firstName.trim().isEmpty() ? firstName.trim() : null);
        existing.setNationality(nationality != null && !nationality.trim().isEmpty() ? nationality.trim() : null);

        authorDao.update(existing);
        return existing;
    }

    public void deleteAuthor(int id) {
        getById(id);

        if (authorDao.hasBooks(id)) {
            throw new BusinessRuleException("Suppression refusée : cet auteur possède encore des livres.");
        }

        if (!authorDao.deleteById(id)) {
            throw new BusinessRuleException("Impossible de supprimer l'auteur.");
        }
    }

    public Author getById(int id) {
        return authorDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable (ID : " + id + ")."));
    }

    public List<Author> listAll() {
        return authorDao.findAll();
    }

    public List<Author> searchByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BusinessRuleException("Veuillez saisir un nom à rechercher.");
        }
        return authorDao.findByName(keyword.trim());
    }

    public List<Book> listBooksByAuthor(int authorId) {
        getById(authorId);
        return authorDao.findBooksByAuthor(authorId);
    }
}
