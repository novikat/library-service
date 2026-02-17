package novikat.library_service.facade;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.enums.Role;
import novikat.library_service.domain.model.Account;
import novikat.library_service.domain.request.AdminCreateAccountRequest;
import novikat.library_service.domain.request.CreateAccountRequest;
import novikat.library_service.domain.request.UpdateAccountRequest;
import novikat.library_service.domain.response.AccountResponse;
import novikat.library_service.domain.response.BookWithAuthorsStringResponse;
import novikat.library_service.exception.AccountManagementException;
import novikat.library_service.exception.KeycloakException;
import novikat.library_service.mapper.AccountMapper;
import novikat.library_service.mapper.BookMapper;
import novikat.library_service.service.AccountService;
import novikat.library_service.service.AuthenticationService;
import novikat.library_service.service.BookService;
import novikat.library_service.service.KeycloakService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AccountFacade {
    private final AccountService accountService;
    private final AuthenticationService authenticationService;
    private final KeycloakService keycloakService;
    private final BookService bookService;
    private final AccountMapper accountMapper;
    private final BookMapper bookMapper;

    public Page<AccountResponse> findAll(Pageable pageable) {
        return this.accountService.findAll(pageable)
                .map(this.accountMapper::toAccountResponse);
    }

    @Transactional
    public AccountResponse create(CreateAccountRequest request, Role role) {
        Account account = this.accountService.create(request);
        String keycloakUserId = null;

        try {
            keycloakUserId = this.keycloakService.createUser(request.username(), request.password());
            this.keycloakService.setRole(request.username(), role);
        } catch (Exception e) {
            if (Objects.nonNull(keycloakUserId)) {
                this.keycloakService.remove(keycloakUserId);
            }
            this.accountService.remove(account.getId());
            throw new AccountManagementException(e.getMessage());
        }

        return this.accountMapper.toAccountResponse(account);
    }

    public AccountResponse create(AdminCreateAccountRequest request) {
        CreateAccountRequest createAccountRequest = new CreateAccountRequest(
                request.username(),
                request.email(),
                request.password(),
                request.firstName(),
                request.lastName()
        );
        return this.create(createAccountRequest, request.role());
    }

    @Transactional
    public AccountResponse update(UUID id, UpdateAccountRequest request) {
        Account account = this.accountService.findById(id);
        if (!this.validateOwnership(account.getUsername())
                        && !this.authenticationService.evaluateByRole(Role.ADMIN)
        ) {
            throw new AccountManagementException("Authenticated user does not have rights to update account other than it`s own");
        } else {
            Account saved = this.accountService.update(account, request);
            return this.accountMapper.toAccountResponse(saved);
        }
    }


    public Page<BookWithAuthorsStringResponse> getFavoriteBooks(UUID accountId, Pageable pageable) {
        return this.accountService.findFavoriteBooks(accountId, pageable)
                .map(this.bookMapper::toBookWithAuthorsStringResponse);
    }

    public AccountResponse findById(UUID id) {
        Account account = this.accountService.findById(id);
        return this.accountMapper.toAccountResponse(account);
    }

    @Transactional
    public void addFavoriteBook(UUID accountId, UUID bookId) {
        Account account = this.accountService.findById(accountId);
        if (!this.validateOwnership(account.getUsername())) {
            throw new AccountManagementException("Authenticated user does not match the one specified in request");
        }
        this.accountService.addFavoriteBook(account, bookId);
    }

    @Transactional
    public void removeFavoriteBook(UUID accountId, UUID bookId) {
        Account account = this.accountService.findById(accountId);
        if (!this.validateOwnership(account.getUsername())) {
            throw new AccountManagementException("Authenticated user does not match the one specified in request");
        }
        this.accountService.removeFavoriteBook(account, bookId);
    }

    @Transactional
    public void setRole(UUID id, Role role) {
        Account account = this.accountService.findById(id);
        this.keycloakService.setRole(account.getUsername(), role);
    }

    private boolean validateOwnership(String username) {
        return this.authenticationService.evaluateByUsername(username);
    }
}
