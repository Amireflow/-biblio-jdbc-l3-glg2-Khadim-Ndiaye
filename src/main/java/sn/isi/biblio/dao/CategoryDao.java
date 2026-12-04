package sn.isi.biblio.dao;

import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryDao extends GenericDao<Category, Integer>{
    Category save(Category category);
    Optional<Category> findById(int id);
    List<Category> findAll();
    Boolean update(Category category);
    Boolean delete(int id);
}
