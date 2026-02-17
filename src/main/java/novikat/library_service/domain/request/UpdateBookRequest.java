package novikat.library_service.domain.request;

import java.util.List;
import java.util.UUID;

public record UpdateBookRequest(
        String title,
        List<UUID> authors,
        List<UUID> categories
) {
}
