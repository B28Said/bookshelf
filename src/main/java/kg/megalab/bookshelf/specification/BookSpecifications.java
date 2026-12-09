package kg.megalab.bookshelf.specification;

import kg.megalab.bookshelf.entity.Book;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class BookSpecifications
{
    private BookSpecifications()
    {
    }

    public static Specification<Book> titleContains(String text)
    {
        String pattern = text.toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");

        return (root, query, cb) ->
                cb.like(cb.lower(root.get("title")),
                        "%" + pattern + "%", '!');
    }

    public static Specification<Book> publishedFrom(int year)
    {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(
                        root.get("publishedYear"), year
                );
    }

    public static Specification<Book> publishedTo(int year)
    {
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(
                        root.get("publishedYear"), year
                );
    }

    public static Specification<Book> available()
    {
        return (root, query, cb) ->
                cb.greaterThan(root.get("availableCopies"), 0);
    }

    public static Specification<Book> hasAuthor(Long authorId)
    {
        return (root, query, cb) ->
        {
            query.distinct(true);

            return cb.equal(
                    root.join("authors").get("id"), authorId
            );
        };
    }

    public static Specification<Book> hasGenre(Long genreId)
    {
        return (root, query, cb) ->
        {
            query.distinct(true);

            return cb.equal(
                    root.join("genres").get("id"), genreId
            );
        };
    }
}
