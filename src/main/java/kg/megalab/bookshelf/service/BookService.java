package kg.megalab.bookshelf.service;

import kg.megalab.bookshelf.dto.BookCreateRequest;
import kg.megalab.bookshelf.dto.BookResponse;
import kg.megalab.bookshelf.dto.BookUpdateRequest;
import kg.megalab.bookshelf.entity.Book;
import kg.megalab.bookshelf.mapper.BookMapper;
import kg.megalab.bookshelf.repository.BookRepository;
import org.springframework.stereotype.Service;
import kg.megalab.bookshelf.exception.BusinessRuleException;
import kg.megalab.bookshelf.exception.ResourceNotFoundException;
import kg.megalab.bookshelf.repository.LoanRepository;
import kg.megalab.bookshelf.entity.Author;
import kg.megalab.bookshelf.entity.Genre;
import kg.megalab.bookshelf.repository.AuthorRepository;
import kg.megalab.bookshelf.repository.GenreRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import kg.megalab.bookshelf.dto.PageResponse;
import kg.megalab.bookshelf.exception.InvalidRequestException;
import java.util.Set;
import kg.megalab.bookshelf.dto.BookFilter;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import kg.megalab.bookshelf.specification.BookSpecifications;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookService {
    private static final Set<String> SORTABLE =
            Set.of("title", "publishedYear", "availableCopies");

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final BookMapper bookMapper;

    public BookService(BookRepository bookRepository, BookMapper bookMapper, LoanRepository loanRepository, AuthorRepository authorRepository, GenreRepository genreRepository) {

        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
    }


    @Transactional(readOnly = true)
    public PageResponse<BookResponse> findAll(BookFilter filter, Pageable pageable)
    {
        validateSort(pageable);

        if (filter.yearFrom() != null
                && filter.yearTo() != null
                && filter.yearFrom() > filter.yearTo())
        {
            throw new InvalidRequestException(
                    "yearFrom не может быть больше yearTo"
            );
        }

        List<Specification<Book>> specs = new ArrayList<>();

        if (filter.title() != null && !filter.title().isBlank())
        {
            specs.add(BookSpecifications.titleContains(filter.title()));
        }

        if (filter.authorId() != null)
        {
            specs.add(BookSpecifications.hasAuthor(filter.authorId()));
        }

        if (filter.genreId() != null)
        {
            specs.add(BookSpecifications.hasGenre(filter.genreId()));
        }

        if (filter.yearFrom() != null)
        {
            specs.add(BookSpecifications.publishedFrom(filter.yearFrom()));
        }

        if (filter.yearTo() != null)
        {
            specs.add(BookSpecifications.publishedTo(filter.yearTo()));
        }

        if (Boolean.TRUE.equals(filter.onlyAvailable()))
        {
            specs.add(BookSpecifications.available());
        }

        Pageable stablePageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort().and(Sort.by("id"))
        );

        Page<BookResponse> page = bookRepository
                .findAll(Specification.allOf(specs), stablePageable)
                .map(bookMapper::toResponse);

        return PageResponse.from(page);
    }


    @Transactional(readOnly = true)
    public BookResponse findById(Long id)
    {
        Book book = bookRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Книга с ID " + id + " не найдена"
                ));

        return bookMapper.toResponse(book);
    }


    @Transactional
    public BookResponse update(Long id, BookUpdateRequest request)
    {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Книга с ID " + id + " не найдена"));

        if (!book.getIsbn().equals(request.isbn())
                && bookRepository.existsByIsbn(request.isbn()))
        {
            throw new BusinessRuleException("Книга с таким ISBN уже существует");
        }

        book.changeTotalCopies(request.totalCopies());

        book.updateDetails(
                request.title(),
                request.isbn(),
                request.publishedYear()
        );

        book.replaceAuthors(findAuthors(request.authorIds()));
        book.replaceGenres(findGenres(request.genreIds()));

        Book updatedBook = bookRepository.save(book);

        return bookMapper.toResponse(updatedBook);
    }



    @Transactional
    public BookResponse create(BookCreateRequest request)
    {
        if (bookRepository.existsByIsbn(request.isbn()))
        {
            throw new BusinessRuleException("Книга с таким ISBN уже существует");
        }

        Book book = new Book(
                request.title(),
                request.isbn(),
                request.publishedYear(),
                request.totalCopies()
        );

        book.replaceAuthors(findAuthors(request.authorIds()));
        book.replaceGenres(findGenres(request.genreIds()));

        return bookMapper.toResponse(bookRepository.save(book));
    }



    public void delete(Long id)
    {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Книга с ID " + id + " не найдена"
                ));
        if (loanRepository.existsByBookId(id))
        {
            throw new BusinessRuleException(
                    "У книги есть история выдач, удалить её нельзя"
            );
        }

        bookRepository.delete(book);
    }


    private List<Author> findAuthors(Set<Long> authorIds)
    {
        List<Author> authors = authorRepository.findAllById(authorIds);

        if (authors.size() != authorIds.size())
        {
            throw new ResourceNotFoundException(
                    "Один или несколько авторов не найдены: " + authorIds
            );
        }

        return authors;
    }



    private List<Genre> findGenres(Set<Long> genreIds)
    {
        if (genreIds == null || genreIds.isEmpty())
        {
            return List.of();
        }

        List<Genre> genres = genreRepository.findAllById(genreIds);

        if (genres.size() != genreIds.size())
        {
            throw new ResourceNotFoundException(
                    "Один или несколько жанров не найдены: " + genreIds
            );
        }

        return genres;
    }

    private void validateSort(Pageable pageable)
    {
        for (Sort.Order order : pageable.getSort())
        {
            if (!SORTABLE.contains(order.getProperty()))
            {
                throw new InvalidRequestException(
                        "Сортировка по полю " + order.getProperty()
                                + " не поддерживается"
                );
            }
        }
    }


}
