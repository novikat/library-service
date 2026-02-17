package novikat.library_service.controller;

import novikat.library_service.domain.response.CategoryResponse;
import novikat.library_service.facade.CategoryFacade;
import novikat.library_service.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryFacade categoryFacade;
    private final CategoryService categoryService;

    public CategoryController(CategoryFacade categoryFacade, CategoryService categoryService) {
        this.categoryFacade = categoryFacade;
        this.categoryService = categoryService;
    }

    @GetMapping()
    public List<CategoryResponse> findAll() {
        return this.categoryFacade.findAll();
    }

    @PostMapping()
    public CategoryResponse create(@RequestParam final String name) {
        return this.categoryFacade.create(name);
    }

    @PutMapping("/{id}")
    public CategoryResponse update(@PathVariable final UUID id, @RequestParam final String name) {
        return this.categoryFacade.update(id, name);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        this.categoryService.delete(id);
    }
}
