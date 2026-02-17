package novikat.library_service.domain.request;

import jakarta.validation.constraints.Email;

public record UpdateAccountRequest(
        @Email
        String email,
        String firstName,
        String lastName
) {
}
