package novikat.library_service.domain.request;

public record UpdateAuthorRequest(
        String firstName,
        String lastName,
        String biography
) {
}
