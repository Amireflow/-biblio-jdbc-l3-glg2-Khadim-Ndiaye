package sn.isi.biblio.service;

import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CategoryService {

    private final CategoryDao categoryDao;

    public CategoryService() {
        this.categoryDao = new CategoryDaoImpl();
    }

    public Category createCategory(String label) {
        if (label == null || label.trim().isEmpty()) {
            throw new BusinessRuleException("Le libellé de la catégorie est obligatoire.");
        }
        String cleanLabel = label.trim();

        if (categoryDao.findByLabel(cleanLabel).isPresent()) {
            throw new BusinessRuleException("Cette catégorie existe déjà : " + cleanLabel);
        }

        return categoryDao.save(new Category(cleanLabel));
    }

    public Category updateCategory(int id, String newLabel) {
        Category existing = getById(id);

        if (newLabel == null || newLabel.trim().isEmpty()) {
            throw new BusinessRuleException("Le libellé de la catégorie est obligatoire.");
        }
        String cleanLabel = newLabel.trim();

        Optional<Category> duplicate = categoryDao.findByLabel(cleanLabel);
        if (duplicate.isPresent() && duplicate.get().getId() != id) {
            throw new BusinessRuleException("Une autre catégorie porte déjà ce libellé : " + cleanLabel);
        }

        existing.setLabel(cleanLabel);
        categoryDao.update(existing);
        return existing;
    }

    public void deleteCategory(int id) {
        getById(id);

        if (categoryDao.hasBooks(id)) {
            throw new BusinessRuleException("Suppression refusée : cette catégorie contient encore des livres.");
        }

        if (!categoryDao.deleteById(id)) {
            throw new BusinessRuleException("Impossible de supprimer la catégorie.");
        }
    }

    public Category getById(int id) {
        return categoryDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Catégorie introuvable (ID : " + id + ")."));
    }

    public List<Category> listAll() {
        return categoryDao.findAll();
    }

    public Map<Category, Integer> listAllWithBookCount() {
        return categoryDao.findAllWithBookCount();
    }
}
