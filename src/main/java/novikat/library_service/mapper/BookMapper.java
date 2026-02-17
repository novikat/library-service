package novikat.library_service.mapper;

import novikat.library_service.domain.model.BookWithAuthorsView;
import novikat.library_service.domain.response.BookWithAuthorsStringAdminResponse;
import novikat.library_service.domain.response.BookWithAuthorsStringResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BookMapper {

    BookWithAuthorsStringResponse toBookWithAuthorsStringResponse(BookWithAuthorsView view);

    BookWithAuthorsStringAdminResponse toBookWithAuthorsStringAdminResponse(BookWithAuthorsView view);

}
