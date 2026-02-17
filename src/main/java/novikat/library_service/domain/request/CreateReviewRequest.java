package novikat.library_service.domain.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateReviewRequest(
        @NotBlank
        UUID bookId,
        String text,
        @NotNull
        Integer rating
) {
}
