package novikat.library_service.service;

import novikat.library_service.domain.model.Author;
import novikat.library_service.domain.request.CreateAuthorRequest;
import novikat.library_service.domain.request.UpdateAuthorRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface AuthorService {
    Author create(CreateAuthorRequest request);

    Page<Author> findAll(Pageable pageable);

    Page<Author> findByLastname(String lastName, Pageable pageable);

    Author update(UUID id, UpdateAuthorRequest request);

    Author findById(UUID id);

    List<Author> findByIdIn(List<UUID> authorsId);

    void delete(UUID id);
}
