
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

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService
{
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
    public List<LoanResponse> findByReader(Long readerId)
    {
        if (!readerRepository.existsById(readerId))
        {
            throw new ResourceNotFoundException(
                    "Читатель с ID " + readerId + " не найден"
            );
        }

        return loanRepository.findByReaderIdOrderByIssuedAtDesc(readerId)
                .stream()
                .map(loanMapper::toResponse)
                .toList();
    }
}
