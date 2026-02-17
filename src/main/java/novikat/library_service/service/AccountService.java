package novikat.library_service.service;

import novikat.library_service.domain.model.Account;
import novikat.library_service.domain.model.BookWithAuthorsView;
import novikat.library_service.domain.request.CreateAccountRequest;
import novikat.library_service.domain.request.UpdateAccountRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface AccountService {
    Account findById(UUID id);

    Page<Account> findAll(Pageable pageable);

    Account create(CreateAccountRequest request);

    Account update(Account account, UpdateAccountRequest request);

    void remove(UUID accountId);

    void addFavoriteBook(Account account, UUID bookId);

    void removeFavoriteBook(Account account, UUID bookId);

    Page<BookWithAuthorsView> findFavoriteBooks(UUID accountId, Pageable pageable);

    Account findByUsername(String username);
}