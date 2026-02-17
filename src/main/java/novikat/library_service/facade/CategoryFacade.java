package novikat.library_service.facade;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.response.CategoryResponse;
import novikat.library_service.mapper.CategoryMapper;
import novikat.library_service.service.CategoryService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CategoryFacade {
    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    public List<CategoryResponse> findAll() {
        return this.categoryMapper.toCategoryResponseList(this.categoryService.findAll());
    }

    public CategoryResponse create(String name) {
        return this.categoryMapper.toCategoryResponse(this.categoryService.create(name));
    }

    public CategoryResponse update(UUID id, String name) {
        return this.categoryMapper.toCategoryResponse(this.categoryService.update(id, name));
    }
}
