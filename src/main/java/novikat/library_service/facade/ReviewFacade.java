package novikat.library_service.facade;

import lombok.RequiredArgsConstructor;
import novikat.library_service.domain.enums.Role;
import novikat.library_service.domain.model.Review;
import novikat.library_service.domain.request.CreateReviewRequest;
import novikat.library_service.domain.response.ReviewResponse;
import novikat.library_service.exception.ReviewManagementException;
import novikat.library_service.mapper.ReviewMapper;
import novikat.library_service.service.AuthenticationService;
import novikat.library_service.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ReviewFacade {

    private final ReviewService reviewService;
    private final AuthenticationService authenticationService;
    private final ReviewMapper reviewMapper;

    public ReviewResponse create(CreateReviewRequest request) {
        Review review = this.reviewService.create(request);
        return this.reviewMapper.toReviewResponse(review);
    }

    public Page<ReviewResponse> findAllByBookId(UUID bookId, Pageable pageable) {
        return this.reviewService.findAllByBookId(bookId, pageable)
                .map(this.reviewMapper::toReviewResponse);
    }

    public void delete(UUID id) {
        if (!this.authenticationService.evaluateByRole(Role.MODERATOR)
                && !this.authenticationService.evaluateByUsername(
                this.reviewService.findById(id).getAccount().getUsername())
        ) {
            throw new ReviewManagementException("Authenticated user does not have rights to delete review other than it`s own");
        }
        this.reviewService.deleteAnyReview(id);
    }
}
