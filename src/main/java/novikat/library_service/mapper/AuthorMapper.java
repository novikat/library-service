package novikat.library_service.mapper;

import novikat.library_service.domain.model.Author;
import novikat.library_service.domain.response.AuthorResponse;
import novikat.library_service.domain.response.AuthorShortResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AuthorMapper {

    AuthorResponse toAuthorResponse(Author author);

    AuthorShortResponse toAuthorShortResponse(Author author);

    List<AuthorShortResponse> toAuthorsShortResponseList(List<Author> authors);
}
