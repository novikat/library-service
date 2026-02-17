package novikat.library_service.controller;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.request.CreateAuthorRequest;
import novikat.library_service.domain.request.UpdateAuthorRequest;
import novikat.library_service.domain.response.AuthorResponse;
import novikat.library_service.domain.response.AuthorShortResponse;
import novikat.library_service.domain.response.AuthorWithBooksResponse;
import novikat.library_service.facade.AuthorFacade;
import novikat.library_service.service.AuthorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorFacade authorFacade;
    private final AuthorService authorService;

    @GetMapping("/{id}")
    public AuthorWithBooksResponse findById(@RequestParam final UUID id) {
        return this.authorFacade.findById(id);
    }

    //TODO merge findAll and findByLastname
    @GetMapping()
    public Page<AuthorResponse> findAll(@PageableDefault Pageable pageable) {
        return this.authorFacade.findAll(pageable);
    }

    @GetMapping("/by_lastname")
    public Page<AuthorShortResponse> findByLastname(@RequestParam final String lastName,
                                                    @PageableDefault Pageable pageable) {
        return this.authorFacade.findByLastname(lastName, pageable);
    }

    @PostMapping()
    public AuthorResponse create(@RequestBody final CreateAuthorRequest request) {
        return this.authorFacade.create(request);
    }

    @PutMapping("/{id}")
    public AuthorResponse update(@PathVariable final UUID id,
                                 @RequestBody final UpdateAuthorRequest request) {
        return this.authorFacade.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable final UUID id) {
        this.authorService.delete(id);
    }
}
