package novikat.library_service.repository;

import novikat.library_service.domain.model.Review;
import novikat.library_service.domain.projection.ReviewWithUsernameProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {
    @Query("""
            select new novikat.library_service.domain.projection.ReviewWithUsernameProjection(
                r.id,
                r.book.id,
                a.username,
                r.creationUtc,
                r.textValue
            )
            from Review r 
                left join Account a on r.account.id = a.id
            where r.book.id = ?1
            """)
    Page<ReviewWithUsernameProjection> findAllByBookId(UUID bookId, Pageable pageable);
}
