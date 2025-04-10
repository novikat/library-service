package novikat.library_service.domain.request;

import jakarta.validation.constraints.NotBlank;
import org.springframework.lang.NonNull;

import java.util.List;
import java.util.UUID;

public record CreateBookRequest (
        @NonNull
        String title,
        String description,
        List<UUID> authors,
        List<UUID> categories
){}