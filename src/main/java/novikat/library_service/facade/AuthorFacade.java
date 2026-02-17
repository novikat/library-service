package novikat.library_service.facade;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.model.Author;
import novikat.library_service.domain.request.CreateAuthorRequest;
import novikat.library_service.domain.request.UpdateAuthorRequest;
import novikat.library_service.domain.response.AuthorResponse;
import novikat.library_service.domain.response.AuthorShortResponse;
import novikat.library_service.domain.response.AuthorWithBooksResponse;
import novikat.library_service.domain.response.BookShortResponse;
import novikat.library_service.mapper.AuthorMapper;
import novikat.library_service.service.AuthorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AuthorFacade {
    private final AuthorService authorService;
    private final AuthorMapper authorMapper;

    public AuthorResponse create(CreateAuthorRequest request) {
        Author author = this.authorService.create(request);
        return this.authorMapper.toAuthorResponse(author);
    }

    public Page<AuthorResponse> findAll(Pageable pageable) {
        return this.authorService.findAll(pageable)
                .map(this.authorMapper::toAuthorResponse);
    }

    public Page<AuthorShortResponse> findByLastname(String lastName, Pageable pageable) {
        return this.authorService.findByLastname(lastName, pageable)
                .map(this.authorMapper::toAuthorShortResponse);
    }

    public AuthorResponse update(UUID id, UpdateAuthorRequest request) {
        Author author = this.authorService.update(id, request);
        return this.authorMapper.toAuthorResponse(author);
    }

    public AuthorWithBooksResponse findById(UUID id) {
        Author author = this.authorService.findById(id);
        return new AuthorWithBooksResponse(
                author.getId(),
                author.getFirstName(),
                author.getLastName(),
                author.getBiography(),
                author.getBooks().stream()
                        .map(book -> new BookShortResponse(book.getId(), book.getTitle()))
                        .collect(Collectors.toList())
        );
    }
}
