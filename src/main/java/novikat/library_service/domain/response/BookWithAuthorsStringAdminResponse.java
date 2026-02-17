package novikat.library_service.domain.response;

import java.util.UUID;

public record BookWithAuthorsStringAdminResponse(
        UUID bookId,
        String title,
        String authors,
        boolean deleted
) {
}
