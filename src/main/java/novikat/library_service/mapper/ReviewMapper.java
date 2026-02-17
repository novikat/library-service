package novikat.library_service.mapper;

import novikat.library_service.domain.model.Review;
import novikat.library_service.domain.projection.ReviewWithUsernameProjection;
import novikat.library_service.domain.response.ReviewResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ReviewMapper {

    @Mapping(target = "bookId", source = "book.id")
    @Mapping(target = "username", source = "account.username")
    ReviewResponse toReviewResponse(Review review);

    ReviewResponse toReviewResponse(ReviewWithUsernameProjection projection);
}
