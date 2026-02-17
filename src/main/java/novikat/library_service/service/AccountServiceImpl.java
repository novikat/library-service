package novikat.library_service.service;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.model.Account;
import novikat.library_service.domain.model.Book;
import novikat.library_service.domain.model.BookWithAuthorsView;
import novikat.library_service.domain.request.CreateAccountRequest;
import novikat.library_service.domain.request.UpdateAccountRequest;
import novikat.library_service.exception.AccountManagementException;
import novikat.library_service.repository.AccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;
    private final BookService bookService;

    @Override
    public Page<Account> findAll(Pageable pageable) {
        return this.accountRepository.findAll(pageable);
    }

    private boolean existsByUsername(String username) {
        return this.accountRepository.existsByUsername(username);
    }

    private boolean existsByEmail(String email) {
        return this.accountRepository.existsByEmail(email);
    }

    public Account findByUsername(String username) {
        return this.accountRepository.findByUsername(username)
                .orElseThrow(() -> new AccountManagementException("User with username " + username + " has not been found"));
    }

    @Override
    public Account findById(UUID id) {
        return this.accountRepository.findById(id)
                .orElseThrow(() -> new AccountManagementException("User with id " + id + " has not been found"));
    }

    @Override
    @Transactional
    public Account create(CreateAccountRequest request) {
        if (this.existsByUsername(request.username().toLowerCase())) {
            throw new AccountManagementException("Username " + request.username() + " is already taken");
        }
        if (this.existsByEmail(request.email())) {
            throw new AccountManagementException("Email " + request.email() + " is already taken");
        }

        Account account = Account.builder()
                .username(request.username().toLowerCase())
                .email(request.email())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .build();

        return this.accountRepository.save(account);
    }

    @Transactional
    @Override
    public Account update(Account account, UpdateAccountRequest request) {
        Optional.ofNullable(request.email()).ifPresent(email -> {
            if (!this.existsByEmail(email)) {
                account.setEmail(email);
            } else {
                throw new AccountManagementException("Email " + request.email() + " is already taken");
            }
        });
        Optional.ofNullable(request.firstName()).ifPresent(account::setFirstName);
        Optional.ofNullable(request.lastName()).ifPresent(account::setLastName);

        return this.accountRepository.save(account);
    }

    @Override
    @Transactional
    public void addFavoriteBook(Account account, UUID bookId) {
        Book book = this.bookService.findById(bookId);
        account.getFavoriteBooks().add(book);
        this.accountRepository.save(account);
    }

    @Override
    @Transactional
    public void removeFavoriteBook(Account account, UUID bookId) {
        Book book = this.bookService.findById(bookId);
        account.getFavoriteBooks().remove(book);
        this.accountRepository.save(account);
    }

    @Override
    public Page<BookWithAuthorsView> findFavoriteBooks(UUID accountId, Pageable pageable) {
        Page<BookWithAuthorsView> books = this.accountRepository.findFavoriteBooks(accountId, pageable);
        return books;
    }

    @Override
    public void remove(UUID accountId) {
        this.accountRepository.deleteById(accountId);
    }
}
