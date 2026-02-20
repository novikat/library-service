package novikat.library_service.controller;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.enums.Role;
import novikat.library_service.domain.request.AdminCreateAccountRequest;
import novikat.library_service.domain.request.CreateAccountRequest;
import novikat.library_service.domain.request.UpdateAccountRequest;
import novikat.library_service.domain.response.AccountResponse;
import novikat.library_service.domain.response.BookWithAuthorsStringResponse;
import novikat.library_service.facade.AccountFacade;
import novikat.library_service.service.AccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final AccountFacade accountFacade;

    @GetMapping()
    public Page<AccountResponse> findAll(@PageableDefault Pageable pageable) {
        return this.accountFacade.findAll(pageable);
    }

    @PostMapping("/admin")
    public AccountResponse adminCreate(@RequestBody final AdminCreateAccountRequest request) {
        return this.accountFacade.create(request);
    }

    @PostMapping()
    public AccountResponse create(@RequestBody final CreateAccountRequest request) {
        return this.accountFacade.create(request, Role.USER);
    }

    @GetMapping("/{id}")
    public AccountResponse findById(@PathVariable final UUID id) {
        return this.accountFacade.findById(id);
    }

    @PutMapping("/{id}")
    public AccountResponse update(@PathVariable UUID id, @RequestBody final UpdateAccountRequest request) {
        return this.accountFacade.update(id, request);
    }

    @PutMapping("{id}/role")
    public void setRole(@PathVariable UUID id, @RequestParam Role role) {
        this.accountFacade.setRole(id, role);
    }

    @GetMapping("/{id}/favorites")
    public Page<BookWithAuthorsStringResponse> getFavoriteBooks(@PathVariable final UUID id, @PageableDefault Pageable pageable) {
        return this.accountFacade.getFavoriteBooks(id, pageable);
    }

    @PostMapping("/{id}/favorites")
    public void addFavoriteBook(@PathVariable UUID id, @RequestParam UUID bookId) {
        this.accountFacade.addFavoriteBook(id, bookId);
    }

    @DeleteMapping("/{id}/favorites")
    public void removeFavoriteBook(@PathVariable UUID id, @RequestParam UUID bookId) {
        this.accountFacade.removeFavoriteBook(id, bookId);
    }
}
