package novikat.library_service.service;

import lombok.RequiredArgsConstructor;
import novikat.library_service.client.FileLoadClient;
import novikat.library_service.domain.model.*;
import novikat.library_service.domain.request.CreateBookRequest;
import novikat.library_service.domain.request.UpdateBookRequest;
import novikat.library_service.exception.BookManagementException;
import novikat.library_service.repository.BookRepository;
import novikat.library_service.util.BookSpecification;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final CategoryService categoryService;
    private final AuthorService authorService;
    private final FileLoadClient fileLoadClient;

    @Override
    @Transactional
    public Book create(CreateBookRequest request) {
        List<Author> authors = this.authorService.findByIdIn(request.authors());
        List<Category> categories = this.categoryService.findAllByIdIn(request.categories());

        Book book = Book.builder()
                .title(request.title())
                .authors(authors)
                .categories(categories)
                .build();
        return this.bookRepository.save(book);
    }

    @Override
    public Book findById(UUID id) {
        return this.bookRepository.findById(id)
                .orElseThrow(() -> new BookManagementException("Book with id `" + id + "` does not exist"));
    }

    @Override
    @Transactional
    public void deleteAllBookCategoryByBookId(UUID bookId) {
        Book book = this.findById(bookId);
        book.getCategories().clear();
        this.bookRepository.save(book);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        this.deleteAllBookCategoryByBookId(id);
        this.bookRepository.deleteById(id);
        this.deleteFile(id);
    }

    @Override
    public Page<BookWithAuthorsView> findAll(String titleLike,
                                             String authorLastNameLike,
                                             List<UUID> categoriesIn,
                                             Pageable pageable,
                                             boolean visibleDeleted) {

        Page<Book> filtered;
        if ((Objects.isNull(titleLike) || titleLike.isBlank()) &&
                (Objects.isNull(authorLastNameLike) || authorLastNameLike.isBlank()) &&
                (Objects.isNull(categoriesIn) || categoriesIn.isEmpty()) &&
                visibleDeleted
        ) {
            filtered = this.bookRepository.findAll(pageable);
        } else {
            Specification<Book> filters = Specification
                    .where(Objects.isNull(titleLike) || titleLike.isBlank()
                            ? Specification.unrestricted()
                            : BookSpecification.titleLike(titleLike))
                    .and(Objects.isNull(authorLastNameLike) || authorLastNameLike.isBlank()
                            ? Specification.unrestricted()
                            : BookSpecification.authorLastNameLike(authorLastNameLike))
                    .and(Objects.isNull(categoriesIn) || categoriesIn.isEmpty()
                            ? Specification.unrestricted()
                            : BookSpecification.categoryIdIn(categoriesIn))
                    .and(visibleDeleted
                            ? Specification.unrestricted()
                            : BookSpecification.isNotDeleted());

            filtered = this.bookRepository.findAll(filters, pageable);
        }
        List<UUID> uuids = filtered.stream()
                .map(BaseModel::getId)
                .toList();
        List<BookWithAuthorsView> booksWithAuthors = this.bookRepository.findBookAuthorsByBooksIn(uuids);
        return new PageImpl<>(booksWithAuthors, pageable, filtered.getTotalElements());
    }

    @Override
    @Transactional
    public Book update(UUID id, UpdateBookRequest request) {
        Book book = this.findById(id);
        if (!Objects.isNull(request.authors()) && !request.authors().isEmpty()) {
            List<Author> authors = this.authorService.findByIdIn(request.authors());
            book.getAuthors().clear();
            book.getAuthors().addAll(authors);
        }
        if (!Objects.isNull(request.categories())) {
            List<Category> categories = this.categoryService.findAllByIdIn(request.categories());
            book.getCategories().clear();
            book.getCategories().addAll(categories);
        }
        if (!Objects.isNull(request.title()) && !request.title().isBlank()) {
            book.setTitle(request.title());
        }
        return this.bookRepository.save(book);
    }

    @Override
    @Scheduled(fixedRate = 5 * 60 * 1000) // 5 minutes in ms
    @Transactional
    public void refreshView() {
        this.bookRepository.refreshBookWithAuthorsView();
    }

    @Override
    public ResponseEntity<ByteArrayResource> downloadFile(UUID bookId) {
        return this.fileLoadClient.download(bookId);
    }

    @Override
    public ResponseEntity<?> uploadFile(MultipartFile file, UUID bookId) {
        return this.fileLoadClient.upload(file, bookId);
    }

    @Override
    public void deleteFile(UUID bookId) {
        this.fileLoadClient.delete(bookId);
    }
}