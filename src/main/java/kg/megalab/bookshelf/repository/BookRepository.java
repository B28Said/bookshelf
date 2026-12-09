
package kg.megalab.bookshelf.repository;

import kg.megalab.bookshelf.entity.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long>,
        JpaSpecificationExecutor<Book>
{
    boolean existsByIsbn(String isbn);

    boolean existsByAuthorsId(Long authorId);

    boolean existsByGenresId(Long genreId);

    @EntityGraph(attributePaths = {"authors", "genres"})
    List<Book> findAllBy();

    @EntityGraph(attributePaths = {"authors", "genres"})
    Optional<Book> findWithDetailsById(Long id);

}
