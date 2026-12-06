
package sn.isi.biblio.dao;

import sn.isi.biblio.model.Category;

import java.util.Map;
import java.util.Optional;

public interface CategoryDao extends GenericDao<Category, Integer> {

    Optional<Category> findByLabel(String label);

    boolean hasBooks(int categoryId);

    Map<Category, Integer> findAllWithBookCount();
}
