package novikat.library_service.repository;

import novikat.library_service.domain.model.Author;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AuthorRepository extends JpaRepository<Author, UUID> {
    boolean existsByFirstNameAndLastName(String firstName, String lastName);

    Page<Author> findByLastNameContainingIgnoreCase(String LastName, Pageable pageable);

    List<Author> findAllByIdIn(List<UUID> authorsId);
}
