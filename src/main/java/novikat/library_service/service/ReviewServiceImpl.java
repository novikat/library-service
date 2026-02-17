package novikat.library_service.service;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.model.Account;
import novikat.library_service.domain.model.Book;
import novikat.library_service.domain.model.Review;
import novikat.library_service.domain.projection.ReviewWithUsernameProjection;
import novikat.library_service.domain.request.CreateReviewRequest;
import novikat.library_service.exception.ReviewManagementException;
import novikat.library_service.repository.ReviewRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviewRepository;
    private final AccountService accountService;
    private final BookService bookService;
    private final AuthenticationService authenticationService;

    @Override
    @Transactional
    public Review create(CreateReviewRequest request) {
        Account account = this.accountService.findByUsername(this.authenticationService.getUsername());
        Book book = this.bookService.findById(request.bookId());
        Review review = Review.builder()
                .book(book)
                .account(account)
                .creationUtc(Instant.now())
                .textValue(request.text())
                .rating(request.rating())
                .build();
        return this.reviewRepository.save(review);
    }

    @Override
    @Transactional
    public void deleteAnyReview(UUID id) {
        this.reviewRepository.deleteById(id);
    }

    @Override
    public Page<ReviewWithUsernameProjection> findAllByBookId(UUID bookId, Pageable pageable) {
        return this.reviewRepository.findAllByBookId(bookId, pageable);
    }

    @Override
    public Review findById(UUID id) {
        return this.reviewRepository.findById(id)
                .orElseThrow(() -> new ReviewManagementException("Review with id `" + id + "` does not exist"));
    }
}
