package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.Optional;

public class BookService {

    public static final int PAGE_SIZE = 10;

    private final BookDao bookDao;
    private final CategoryDao categoryDao;
    private final AuthorDao authorDao;

    public BookService() {
        this.bookDao = new BookDaoImpl();
        this.categoryDao = new CategoryDaoImpl();
        this.authorDao = new AuthorDaoImpl();
    }

    public Book createBook(
            String isbn,
            String title,
            int publicationYear,
            String publisher,
            int pageCount,
            int totalCopies,
            int categoryId,
            int authorId
    ) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new BusinessRuleException("L'ISBN est obligatoire.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new BusinessRuleException("Le titre du livre est obligatoire.");
        }
        if (pageCount <= 0) {
            throw new BusinessRuleException("Le nombre de pages doit être positif.");
        }
        if (totalCopies < 0) {
            throw new BusinessRuleException("Le nombre d'exemplaires ne peut pas être négatif.");
        }

        String cleanIsbn = isbn.trim();
        if (bookDao.findByIsbn(cleanIsbn).isPresent()) {
            throw new BusinessRuleException("Un livre avec cet ISBN existe déjà : " + cleanIsbn);
        }

        Category category = categoryDao.findById(categoryId)
                .orElseThrow(() -> new BusinessRuleException("Catégorie introuvable (ID : " + categoryId + ")."));
        Author author = authorDao.findById(authorId)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable (ID : " + authorId + ")."));

        String cleanPublisher = publisher != null && !publisher.trim().isEmpty() ? publisher.trim() : null;
        Book book = new Book(
                0,
                cleanIsbn,
                title.trim(),
                publicationYear,
                cleanPublisher,
                pageCount,
                totalCopies,
                totalCopies,
                category,
                author
        );
        return bookDao.save(book);
    }

    public Book updateBook(
            int id,
            String isbn,
            String title,
            int publicationYear,
            String publisher,
            int pageCount,
            int totalCopies,
            int categoryId,
            int authorId
    ) {
        Book existing = getDetailsById(id);

        if (isbn == null || isbn.trim().isEmpty()) {
            throw new BusinessRuleException("L'ISBN est obligatoire.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new BusinessRuleException("Le titre du livre est obligatoire.");
        }
        if (pageCount <= 0) {
            throw new BusinessRuleException("Le nombre de pages doit être positif.");
        }

        String cleanIsbn = isbn.trim();
        Optional<Book> duplicate = bookDao.findByIsbn(cleanIsbn);
        if (duplicate.isPresent() && duplicate.get().getId() != id) {
            throw new BusinessRuleException("Un autre livre utilise déjà cet ISBN : " + cleanIsbn);
        }

        int borrowed = existing.getTotalCopies() - existing.getAvailableCopies();
        if (totalCopies < borrowed) {
            throw new BusinessRuleException(
                    "Le total d'exemplaires ne peut pas être inférieur aux " + borrowed + " exemplaires empruntés."
            );
        }

        Category category = categoryDao.findById(categoryId)
                .orElseThrow(() -> new BusinessRuleException("Catégorie introuvable (ID : " + categoryId + ")."));
        Author author = authorDao.findById(authorId)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable (ID : " + authorId + ")."));

        existing.setIsbn(cleanIsbn);
        existing.setTitle(title.trim());
        existing.setPublicationYear(publicationYear);
        existing.setPublisher(publisher != null && !publisher.trim().isEmpty() ? publisher.trim() : null);
        existing.setPageCount(pageCount);
        existing.setTotalCopies(totalCopies);
        existing.setAvailableCopies(totalCopies - borrowed);
        existing.setCategory(category);
        existing.setAuthor(author);

        bookDao.update(existing);
        return existing;
    }

    public void deleteBook(int id) {
        getDetailsById(id);

        if (bookDao.hasActiveLoans(id)) {
            throw new BusinessRuleException("Suppression refusée : ce livre a un emprunt en cours.");
        }
        if (bookDao.hasLoans(id)) {
            throw new BusinessRuleException("Suppression refusée : ce livre a un historique d'emprunts.");
        }

        if (!bookDao.deleteById(id)) {
            throw new BusinessRuleException("Impossible de supprimer le livre.");
        }
    }

    public Book getDetailsById(int id) {
        return bookDao.findDetailsById(id)
                .orElseThrow(() -> new BusinessRuleException("Livre introuvable (ID : " + id + ")."));
    }

    public List<Book> listAll() {
        return bookDao.findAll();
    }

    public List<Book> listPage(int page) {
        if (page < 1) {
            throw new BusinessRuleException("Le numéro de page doit être >= 1.");
        }
        int offset = (page - 1) * PAGE_SIZE;
        return bookDao.findAll(PAGE_SIZE, offset);
    }

    public int countAll() {
        return bookDao.countAll();
    }

    public int getTotalPages() {
        int total = countAll();
        return total == 0 ? 1 : (int) Math.ceil((double) total / PAGE_SIZE);
    }

    public List<Book> searchByTitle(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BusinessRuleException("Veuillez saisir un titre.");
        }
        return bookDao.findByTitle(keyword.trim());
    }

    public Optional<Book> searchByIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new BusinessRuleException("Veuillez saisir un ISBN.");
        }
        return bookDao.findByIsbn(isbn.trim());
    }

    public List<Book> searchByAuthorName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BusinessRuleException("Veuillez saisir un nom d'auteur.");
        }
        return bookDao.findByAuthorName(keyword.trim());
    }

    public List<Book> searchByCategoryLabel(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BusinessRuleException("Veuillez saisir une catégorie.");
        }
        return bookDao.findByCategoryLabel(keyword.trim());
    }
}
