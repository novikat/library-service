package novikat.library_service.controller;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.request.CreateBookRequest;
import novikat.library_service.domain.request.UpdateBookRequest;
import novikat.library_service.domain.response.BookDetailedResponse;
import novikat.library_service.domain.response.BookWithAuthorsStringAdminResponse;
import novikat.library_service.domain.response.BookWithAuthorsStringResponse;
import novikat.library_service.facade.BookFacade;
import novikat.library_service.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookFacade bookFacade;
    private final BookService bookService;

    @GetMapping()
    public Page<BookWithAuthorsStringResponse> findAll(@RequestParam(required = false) String titleLike,
                                                       @RequestParam(required = false) String authorLastNameLike,
                                                       @RequestParam(required = false) List<UUID> categoriesIn,
                                                       @PageableDefault Pageable pageable
    ) {
        return this.bookFacade.findAll(titleLike, authorLastNameLike, categoriesIn, pageable);
    }

    @GetMapping("/admin")
    public Page<BookWithAuthorsStringAdminResponse> adminFindAll(@RequestParam(required = false) String titleLike,
                                                                 @RequestParam(required = false) String authorLastNameLike,
                                                                 @RequestParam(required = false) List<UUID> categoriesIn,
                                                                 @RequestParam(required = false, defaultValue = "false") boolean visibleDeleted,
                                                                 @PageableDefault Pageable pageable
    ) {
        return this.bookFacade.adminFindAll(titleLike, authorLastNameLike, categoriesIn, pageable, visibleDeleted);
    }

    @PostMapping()
    public BookDetailedResponse create(@RequestBody final CreateBookRequest request) {
        return this.bookFacade.create(request);
    }

    @GetMapping("/{id}")
    public BookDetailedResponse findById(@PathVariable UUID id) {
        return this.bookFacade.findById(id);
    }

    @PutMapping("/{id}")
    public BookDetailedResponse update(@PathVariable UUID id, @RequestBody final UpdateBookRequest request) {
        return this.bookFacade.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable final UUID id) {
        this.bookService.delete(id);
    }

   /* //TODO move to mongo service
   @GetMapping("/file")
    public ResponseEntity<ByteArrayResource> download(@RequestParam final UUID bookId){
        return this.bookService.downloadFile(bookId);
    }*/
    /*@PostMapping("/file")
    public ResponseEntity<?> upload(@RequestParam final MultipartFile file, @RequestParam final UUID bookId) throws IOException {
        return new ResponseEntity<>(this.bookService.uploadFile(file, bookId), HttpStatus.OK);
    }*/

 /*   @DeleteMapping("/file")
    public void deleteFile(@RequestParam final UUID bookId){
        this.bookService.deleteFile(bookId);
    }*/
}
