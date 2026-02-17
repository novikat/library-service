package novikat.library_service.service;

import novikat.library_service.domain.model.Category;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    List<Category> findAll();

    Category create(String name);

    List<Category> findAllByIdIn(List<UUID> categoriesId);

    Category update(UUID id, String name);

    Category findById(UUID id);

    void delete(UUID id);
}
