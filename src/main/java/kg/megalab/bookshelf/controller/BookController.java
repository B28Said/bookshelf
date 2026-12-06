
package kg.megalab.bookshelf.controller;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import kg.megalab.bookshelf.dto.PageResponse;

import jakarta.validation.Valid;
import kg.megalab.bookshelf.dto.BookCreateRequest;
import kg.megalab.bookshelf.dto.BookResponse;
import kg.megalab.bookshelf.dto.BookUpdateRequest;
import kg.megalab.bookshelf.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import kg.megalab.bookshelf.dto.BookFilter;

@RestController
@RequestMapping("/api/v1/books")
public class BookController
{
    private final BookService bookService;

    public BookController(BookService bookService)
    {
        this.bookService = bookService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse create(@Valid @RequestBody BookCreateRequest request)
    {
        return bookService.create(request);
    }

    @GetMapping
    public PageResponse<BookResponse> findAll(
            BookFilter filter,
            @PageableDefault(size = 20, sort = "title") Pageable pageable
    )
    {
        return bookService.findAll(filter, pageable);
    }

    @GetMapping("/{id}")
    public BookResponse findById(@PathVariable Long id)
    {
        return bookService.findById(id);
    }

    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookUpdateRequest request)
    {
        return bookService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id)
    {
        bookService.delete(id);
    }
}
