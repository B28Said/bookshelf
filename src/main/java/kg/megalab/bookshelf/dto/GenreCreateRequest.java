
package kg.megalab.bookshelf.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenreCreateRequest(
        @NotBlank
        @Size(max = 50)
        String name
)
{
}
