
package kg.megalab.bookshelf.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LoanCreateRequest(
        @NotNull
        @Positive
        Long bookId,

        @NotNull
        @Positive
        Long readerId
)
{
}
