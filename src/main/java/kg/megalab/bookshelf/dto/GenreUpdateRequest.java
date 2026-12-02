
package kg.megalab.bookshelf.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenreUpdateRequest(
        @NotBlank
        @Size(max = 50)
        String name
)
{
}
