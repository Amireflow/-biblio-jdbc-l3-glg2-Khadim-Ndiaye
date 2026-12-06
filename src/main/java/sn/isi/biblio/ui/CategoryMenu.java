package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.CategoryService;

import java.util.Map;

public class CategoryMenu {

    private final CategoryService categoryService;
    private final ConsoleInput input;

    public CategoryMenu(CategoryService categoryService, ConsoleInput input) {
        this.categoryService = categoryService;
        this.input = input;
    }

    public void show() {
        while (true) {
            System.out.println("\n--- MODULE 1 : CATÉGORIES ---");
            System.out.println("1. Lister les catégories (avec nombre de livres)");
            System.out.println("2. Ajouter une catégorie");
            System.out.println("3. Modifier une catégorie");
            System.out.println("4. Supprimer une catégorie");
            System.out.println("0. Retour");

            int choice = input.readInt("Votre choix : ");
            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1:
                        listCategories();
                        break;
                    case 2:
                        createCategory();
                        break;
                    case 3:
                        updateCategory();
                        break;
                    case 4:
                        deleteCategory();
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (BusinessRuleException | DaoException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void listCategories() {
        Map<Category, Integer> categories = categoryService.listAllWithBookCount();
        if (categories.isEmpty()) {
            System.out.println("Aucune catégorie enregistrée.");
            return;
        }
        System.out.println("\nID | Libellé | Nombre de livres");
        System.out.println("------------------------------------");
        for (Map.Entry<Category, Integer> entry : categories.entrySet()) {
            Category c = entry.getKey();
            System.out.println(c.getId() + " | " + c.getLabel() + " | " + entry.getValue() + " livre(s)");
        }
    }

    private void createCategory() {
        String label = input.readRequiredString("Libellé : ");
        Category created = categoryService.createCategory(label);
        System.out.println("Catégorie ajoutée (ID : " + created.getId() + ").");
    }

    private void updateCategory() {
        listCategories();
        int id = input.readInt("ID de la catégorie à modifier : ");
        Category existing = categoryService.getById(id);
        String newLabel = input.readStringOrKeep("Nouveau libellé", existing.getLabel());
        categoryService.updateCategory(id, newLabel);
        System.out.println("Catégorie modifiée.");
    }

    private void deleteCategory() {
        listCategories();
        int id = input.readInt("ID de la catégorie à supprimer : ");
        categoryService.deleteCategory(id);
        System.out.println("Catégorie supprimée.");
    }
}
