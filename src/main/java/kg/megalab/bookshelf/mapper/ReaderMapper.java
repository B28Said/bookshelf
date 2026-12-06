
package kg.megalab.bookshelf.mapper;

import kg.megalab.bookshelf.dto.ReaderResponse;
import kg.megalab.bookshelf.entity.Reader;
import org.springframework.stereotype.Component;

@Component
public class ReaderMapper
{
    public ReaderResponse toResponse(Reader reader)
    {
        return new ReaderResponse(
                reader.getId(),
                reader.getFullName(),
                reader.getEmail(),
                reader.getPhone()
        );
    }
}
