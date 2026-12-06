
package kg.megalab.bookshelf.controller;

import jakarta.validation.Valid;
import kg.megalab.bookshelf.dto.LoanCreateRequest;
import kg.megalab.bookshelf.dto.LoanResponse;
import kg.megalab.bookshelf.service.LoanService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import kg.megalab.bookshelf.dto.SliceResponse;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController
{
    private final LoanService loanService;

    public LoanController(LoanService loanService)
    {
        this.loanService = loanService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse issue(@Valid @RequestBody LoanCreateRequest request)
    {
        return loanService.issue(request);
    }

    @PostMapping("/{id}/return")
    public LoanResponse returnBook(@PathVariable Long id)
    {
        return loanService.returnBook(id);
    }

    @GetMapping("/overdue")
    public SliceResponse<LoanResponse> findOverdue(
            @PageableDefault(size = 20, sort = "dueDate") Pageable pageable
    )
    {
        return loanService.findOverdue(pageable);
    }
}
