package novikat.library_service.repository;

import novikat.library_service.domain.model.Book;
import novikat.library_service.domain.model.BookWithAuthorsView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookRepository extends JpaRepository<Book, UUID> {

    Page<Book> findAll(Specification<Book> filters, Pageable pageable);

    @Query("""
            select v
            from BookWithAuthorsView v
            where v.bookId IN ?1
            """)
    List<BookWithAuthorsView> findBookAuthorsByBooksIn(List<UUID> uuids);

    @Modifying
    @Query(value = "REFRESH MATERIALIZED VIEW CONCURRENTLY book_with_authors", nativeQuery = true)
    void refreshBookWithAuthorsView();
}
