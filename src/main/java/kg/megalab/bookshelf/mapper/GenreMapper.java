
package kg.megalab.bookshelf.mapper;

import kg.megalab.bookshelf.dto.GenreResponse;
import kg.megalab.bookshelf.entity.Genre;
import org.springframework.stereotype.Component;

@Component
public class GenreMapper
{
    public GenreResponse toResponse(Genre genre)
    {
        return new GenreResponse(
                genre.getId(),
                genre.getName()
        );
    }
}
