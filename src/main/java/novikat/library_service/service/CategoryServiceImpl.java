package novikat.library_service.service;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.model.Category;
import novikat.library_service.exception.CategoryManagementException;
import novikat.library_service.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(this.categoryRepository.findAll());
    }

    @Override
    @Transactional
    public Category create(String name) {
        if (this.categoryRepository.existsByNameIgnoreCase(name)) {
            throw new CategoryManagementException("Category `" + name + "` already exists");
        } else {
            Category category = Category.builder()
                    .name(name)
                    .build();

            return this.categoryRepository.save(category);
        }
    }

    @Override
    public List<Category> findAllByIdIn(List<UUID> categoriesId) {
        return this.categoryRepository.findAllByIdIn(categoriesId);
    }

    @Override
    public Category findById(UUID id) {
        return this.categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryManagementException("Category with id `" + id + "` does not exist"));
    }

    @Override
    @Transactional
    public Category update(UUID id, String name) {
        Category category = this.findById(id);
        category.setName(name);
        return this.categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        this.categoryRepository.deleteAllBookCategoryByCategoryId(id);
        this.categoryRepository.deleteById(id);
    }
}
