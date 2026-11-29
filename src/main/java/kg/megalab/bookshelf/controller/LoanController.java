
package kg.megalab.bookshelf.controller;

import jakarta.validation.Valid;
import kg.megalab.bookshelf.dto.LoanCreateRequest;
import kg.megalab.bookshelf.dto.LoanResponse;
import kg.megalab.bookshelf.service.LoanService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
}
