package kg.megalab.bookshelf.report;

public record ActiveReader(
        Long readerId,
        String fullName,
        Long loans
)
{
}