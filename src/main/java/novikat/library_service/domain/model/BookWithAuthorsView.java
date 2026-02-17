package novikat.library_service.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.springframework.data.annotation.Immutable;

import java.util.UUID;

@Entity
@Table(name = "book_with_authors")
@Immutable
@Getter
public class BookWithAuthorsView {

    @Id
    @Column(name = "book_id")
    private UUID bookId;

    @Column(name = "title")
    private String title;

    @Column(name = "authors")
    private String authors;

    @Column(name = "deleted")
    private boolean deleted;
}
