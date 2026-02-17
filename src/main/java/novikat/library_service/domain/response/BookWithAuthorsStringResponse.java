package novikat.library_service.domain.response;

import java.util.UUID;

public record BookWithAuthorsStringResponse(
        UUID bookId,
        String title,
        String authors
) {
}
