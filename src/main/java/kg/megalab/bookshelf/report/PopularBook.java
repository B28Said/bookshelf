package kg.megalab.bookshelf.report;

public record PopularBook(
        Long bookId,
        String title,
        Long loans
)
{
}