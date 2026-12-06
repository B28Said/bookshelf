
package kg.megalab.bookshelf.controller;

import jakarta.validation.Valid;
import kg.megalab.bookshelf.dto.ReaderCreateRequest;
import kg.megalab.bookshelf.dto.ReaderUpdateRequest;
import kg.megalab.bookshelf.dto.ReaderResponse;
import kg.megalab.bookshelf.service.ReaderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import kg.megalab.bookshelf.service.LoanService;
import kg.megalab.bookshelf.dto.LoanResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import kg.megalab.bookshelf.dto.PageResponse;

import java.util.List;

@RestController
@RequestMapping("/api/v1/readers")
public class ReaderController
{
    private final LoanService loanService;
    private final ReaderService readerService;

    public ReaderController(ReaderService readerService, LoanService loanService)
    {
        this.readerService = readerService;
        this.loanService = loanService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReaderResponse create(@Valid @RequestBody ReaderCreateRequest request)
    {
        return readerService.create(request);
    }

    @GetMapping
    public List<ReaderResponse> findAll()
    {
        return readerService.findAll();
    }

    @GetMapping("/{id}")
    public ReaderResponse findById(@PathVariable Long id)
    {
        return readerService.findById(id);
    }

    @PutMapping("/{id}")
    public ReaderResponse update(@PathVariable Long id, @Valid @RequestBody ReaderUpdateRequest request)
    {
        return readerService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id)
    {
        readerService.delete(id);
    }

    @GetMapping("/{id}/loans")
    public PageResponse<LoanResponse> findLoans(
            @PathVariable Long id,
            @PageableDefault(
                    size = 20,
                    sort = "issuedAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    )
    {
        return loanService.findByReader(id, pageable);
    }
}
