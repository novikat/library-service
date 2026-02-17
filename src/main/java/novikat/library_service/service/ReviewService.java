package novikat.library_service.service;

import novikat.library_service.domain.model.Review;
import novikat.library_service.domain.projection.ReviewWithUsernameProjection;
import novikat.library_service.domain.request.CreateReviewRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ReviewService {
    Review create(CreateReviewRequest request);

    void deleteAnyReview(UUID id);

    Page<ReviewWithUsernameProjection> findAllByBookId(UUID bookId, Pageable pageable);

    Review findById(UUID id);
}
