package novikat.library_service.repository;

import novikat.library_service.domain.model.Account;
import novikat.library_service.domain.model.BookWithAuthorsView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<Account> findByUsername(String username);

    @Query("""
            SELECT v
            FROM BookWithAuthorsView v
            WHERE v.bookId IN (
                SELECT a.book.id
                FROM AccountBook a
                WHERE a.account.id = ?1)
            """)
    Page<BookWithAuthorsView> findFavoriteBooks(UUID accountId, Pageable pageable);
}
