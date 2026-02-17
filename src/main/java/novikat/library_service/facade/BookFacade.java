package novikat.library_service.facade;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.model.Book;
import novikat.library_service.domain.request.CreateBookRequest;
import novikat.library_service.domain.request.UpdateBookRequest;
import novikat.library_service.domain.response.BookDetailedResponse;
import novikat.library_service.domain.response.BookWithAuthorsStringAdminResponse;
import novikat.library_service.domain.response.BookWithAuthorsStringResponse;
import novikat.library_service.mapper.AuthorMapper;
import novikat.library_service.mapper.BookMapper;
import novikat.library_service.mapper.CategoryMapper;
import novikat.library_service.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BookFacade {
    private final BookService bookService;
    private final BookMapper bookMapper;
    private final CategoryMapper categoryMapper;
    private final AuthorMapper authorMapper;

    private BookDetailedResponse mapToBookDetailedResponse(Book book) {
        return new BookDetailedResponse(
                book.getId(),
                book.getTitle(),
                this.authorMapper.toAuthorsShortResponseList(book.getAuthors()),
                this.categoryMapper.toCategoryResponseList(book.getCategories())
        );
    }

    public BookDetailedResponse create(CreateBookRequest request) {
        Book savedBook = this.bookService.create(request);
        return this.mapToBookDetailedResponse(savedBook);
    }

    public BookDetailedResponse findById(UUID id) {
        Book book = this.bookService.findById(id);
        return this.mapToBookDetailedResponse(book);
    }
/*
    public BookDetailedResponse findById(UUID id) {
        Book book = this.bookService.findById(id);
        List<CategoryResponse> categories = book.getCategories().stream()
                .map(category -> new CategoryResponse(
                        category.getId(),
                        category.getName()
                ))
                .collect(Collectors.toList());
        List<AuthorShortResponse> authors = book.getAuthors().stream()
                .map(author -> new AuthorShortResponse(
                        author.getId(),
                        author.getFirstName(),
                        author.getLastName()
                ))
                .collect(Collectors.toList());

        return new BookDetailedResponse(
                book.getId(),
                book.getTitle(),
                authors,
                categories
        );
    }*/

    public Page<BookWithAuthorsStringResponse> findAll(String titleLike,
                                                       String authorLastNameLike,
                                                       List<UUID> categoriesIn,
                                                       Pageable pageable) {
        return this.bookService
                .findAll(titleLike,
                        authorLastNameLike,
                        categoriesIn,
                        pageable,
                        false)
                .map(this.bookMapper::toBookWithAuthorsStringResponse);
    }

    public Page<BookWithAuthorsStringAdminResponse> adminFindAll(String titleLike,
                                                                 String authorLastNameLike,
                                                                 List<UUID> categoriesIn,
                                                                 Pageable pageable,
                                                                 boolean visibleDeleted) {
        return this.bookService
                .findAll(titleLike,
                        authorLastNameLike,
                        categoriesIn,
                        pageable,
                        visibleDeleted)
                .map(this.bookMapper::toBookWithAuthorsStringAdminResponse);
    }

    public BookDetailedResponse update(UUID id, UpdateBookRequest request) {
        Book savedBook = this.bookService.update(id, request);
        return this.mapToBookDetailedResponse(savedBook);
    }
}
