package novikat.library_service.service;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.model.Author;
import novikat.library_service.domain.request.CreateAuthorRequest;
import novikat.library_service.domain.request.UpdateAuthorRequest;
import novikat.library_service.exception.AuthorManagementException;
import novikat.library_service.repository.AuthorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;

    @Override
    @Transactional
    public Author create(CreateAuthorRequest request) {
        if (this.authorRepository.existsByFirstNameAndLastName(request.firstName(), request.lastName())) {
            throw new AuthorManagementException("Author " + request.firstName() + " " + request.lastName() + " already exist.");
        } else {
            Author author = Author.builder()
                    .firstName(request.firstName())
                    .lastName(request.lastName())
                    .biography(request.biography())
                    .build();
            return this.authorRepository.save(author);
        }
    }

    @Override
    public Page<Author> findAll(Pageable pageable) {
        return this.authorRepository.findAll(pageable);
    }

    @Override
    public Page<Author> findByLastname(String lastName, Pageable pageable) {
        return this.authorRepository.findByLastNameContainingIgnoreCase(lastName, pageable);
    }

    @Override
    public List<Author> findByIdIn(List<UUID> authorsId) {
        return this.authorRepository.findAllByIdIn(authorsId);
    }

    @Override
    @Transactional
    public Author update(UUID id, UpdateAuthorRequest request) {
        Author author = this.findById(id);

        Optional.ofNullable(request.firstName()).ifPresent(author::setFirstName);
        Optional.ofNullable(request.lastName()).ifPresent(author::setLastName);
        Optional.ofNullable(request.biography()).ifPresent(author::setBiography);

        return this.authorRepository.save(author);
    }

    @Override
    public Author findById(UUID id) {
        return this.authorRepository.findById(id)
                .orElseThrow(() -> new AuthorManagementException("Author with id `" + id + "` does not exist"));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (this.findById(id).getBooks().isEmpty()) {
            this.authorRepository.deleteById(id);
        } else {
            throw new AuthorManagementException("Author can`t be deleted because of connected books. Delete books first.");
        }
    }
}
