
package kg.megalab.bookshelf.repository;

import kg.megalab.bookshelf.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long>
{
    boolean existsByIsbn(String isbn);

    boolean existsByAuthorsId(Long authorId);

    boolean existsByGenresId(Long genreId);

    @EntityGraph(attributePaths = {"authors", "genres"})
    List<Book> findAllBy();

    @EntityGraph(attributePaths = {"authors", "genres"})
    Optional<Book> findWithDetailsById(Long id);

    @Query("""
        SELECT b FROM Book b
        WHERE (:yearFrom IS NULL OR b.publishedYear >= :yearFrom)
          AND (:yearTo IS NULL OR b.publishedYear <= :yearTo)
          AND (:onlyAvailable = false OR b.availableCopies > 0)
          AND (:authorId IS NULL OR :authorId IN
                (SELECT a.id FROM Book b2 JOIN b2.authors a WHERE b2 = b))
          AND (:genreId IS NULL OR :genreId IN
                (SELECT g.id FROM Book b2 JOIN b2.genres g WHERE b2 = b))
        """)
    Page<Book> search(
            @Param("authorId") Long authorId,
            @Param("genreId") Long genreId,
            @Param("yearFrom") Integer yearFrom,
            @Param("yearTo") Integer yearTo,
            @Param("onlyAvailable") boolean onlyAvailable,
            Pageable pageable
    );
}
