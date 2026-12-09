
package kg.megalab.bookshelf.repository;

import kg.megalab.bookshelf.entity.Genre;
import kg.megalab.bookshelf.report.GenreStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GenreRepository extends JpaRepository<Genre, Long>
{
    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    @Query(value = """
        SELECT
            g.name AS genre,
            COUNT(DISTINCT bg.book_id) AS books,
            COUNT(l.id) AS loans,
            RANK() OVER (ORDER BY COUNT(l.id) DESC) AS rank
        FROM genres g
        LEFT JOIN book_genres bg ON bg.genre_id = g.id
        LEFT JOIN loans l ON l.book_id = bg.book_id
        GROUP BY g.name
        ORDER BY loans DESC, g.name
        """, nativeQuery = true)
    List<GenreStats> findGenreStats();
}
