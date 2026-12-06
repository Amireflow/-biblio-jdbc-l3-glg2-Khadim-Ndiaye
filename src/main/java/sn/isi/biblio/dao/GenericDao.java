
package sn.isi.biblio.dao;

import java.util.List;
import java.util.Optional;

public interface GenericDao<T, ID> {

    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean update(T entity);

    boolean deleteById(ID id);
}
