
package kg.megalab.bookshelf.service;

import kg.megalab.bookshelf.dto.LoanCreateRequest;
import kg.megalab.bookshelf.dto.LoanResponse;
import kg.megalab.bookshelf.entity.Book;
import kg.megalab.bookshelf.entity.Reader;
import kg.megalab.bookshelf.entity.Loan;
import kg.megalab.bookshelf.exception.BusinessRuleException;
import kg.megalab.bookshelf.exception.ResourceNotFoundException;
import kg.megalab.bookshelf.mapper.LoanMapper;
import kg.megalab.bookshelf.repository.BookRepository;
import kg.megalab.bookshelf.repository.ReaderRepository;
import kg.megalab.bookshelf.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import kg.megalab.bookshelf.dto.PageResponse;
import kg.megalab.bookshelf.exception.InvalidRequestException;
import java.util.Set;
import org.springframework.data.domain.Slice;
import kg.megalab.bookshelf.dto.SliceResponse;

import java.time.LocalDate;

@Service
public class LoanService
{
    private static final Set<String> SORTABLE =
            Set.of("issuedAt", "dueDate", "returnedAt");

    private static final int LOAN_DAYS = 14;

    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final LoanRepository loanRepository;
    private final LoanMapper loanMapper;

    public LoanService(BookRepository bookRepository, ReaderRepository readerRepository, LoanRepository loanRepository, LoanMapper loanMapper)
    {
        this.bookRepository = bookRepository;
        this.readerRepository = readerRepository;
        this.loanRepository = loanRepository;
        this.loanMapper = loanMapper;
    }

    @Transactional
    public LoanResponse issue(LoanCreateRequest request)
    {
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Книга с ID " + request.bookId() + " не найдена"
                ));

        Reader reader = readerRepository.findById(request.readerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Читатель с ID " + request.readerId() + " не найден"
                ));

        book.issueCopy();

        LocalDate today = LocalDate.now();

        Loan loan = new Loan(
                book,
                reader,
                today,
                today.plusDays(LOAN_DAYS)
        );

        reader.addLoan(loan);

        return loanMapper.toResponse(loanRepository.save(loan));
    }

    @Transactional
    public LoanResponse returnBook(Long loanId)
    {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Выдача с ID " + loanId + " не найдена"
                ));

        if (loan.getReturnedAt() != null)
        {
            throw new BusinessRuleException(
                    "Книга по этой выдаче уже возвращена"
            );
        }

        loan.markReturned(LocalDate.now());
        loan.getBook().returnCopy();

        return loanMapper.toResponse(loan);
    }

    @Transactional(readOnly = true)
    public PageResponse<LoanResponse> findByReader(Long readerId, Pageable pageable)
    {
        if (!readerRepository.existsById(readerId))
        {
            throw new ResourceNotFoundException(
                    "Читатель с ID " + readerId + " не найден"
            );
        }

        validateSort(pageable);

        Pageable stablePageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort().and(Sort.by("id"))
        );

        Page<LoanResponse> page = loanRepository
                .findByReaderId(readerId, stablePageable)
                .map(loanMapper::toResponse);

        return PageResponse.from(page);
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

    @Transactional(readOnly = true)
    public SliceResponse<LoanResponse> findOverdue(Pageable pageable)
    {
        validateSort(pageable);

        Pageable stablePageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort().and(Sort.by("id"))
        );

        Slice<LoanResponse> slice = loanRepository
                .findByReturnedAtIsNullAndDueDateBefore(
                        LocalDate.now(), stablePageable
                )
                .map(loanMapper::toResponse);

        return SliceResponse.from(slice);
    }
}
