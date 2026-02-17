package novikat.library_service.controller;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.request.CreateReviewRequest;
import novikat.library_service.domain.response.ReviewResponse;
import novikat.library_service.facade.ReviewFacade;
import novikat.library_service.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewFacade reviewFacade;
    private final ReviewService reviewService;

    @PostMapping()
    public ReviewResponse create(@RequestBody final CreateReviewRequest request) {
        return this.reviewFacade.create(request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable final UUID id) {
        this.reviewFacade.delete(id);
    }

    @GetMapping()
    public Page<ReviewResponse> findAllByBookId(@RequestParam final UUID bookId,
                                                @PageableDefault Pageable pageable) {
        return this.reviewFacade.findAllByBookId(bookId, pageable);
    }
}
