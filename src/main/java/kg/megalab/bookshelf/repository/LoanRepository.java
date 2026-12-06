package kg.megalab.bookshelf.repository;

import kg.megalab.bookshelf.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Slice;
import java.time.LocalDate;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long>
{
    List<Loan> findByReaderIdOrderByIssuedAtDesc(Long readerId);

    boolean existsByReaderId(Long readerId);

    boolean existsByBookId(Long bookId);

    @EntityGraph(attributePaths = {"book", "reader"})
    Page<Loan> findByReaderId(Long readerId, Pageable pageable);

    @EntityGraph(attributePaths = {"book", "reader"})
    Slice<Loan> findByReturnedAtIsNullAndDueDateBefore(
            LocalDate date, Pageable pageable
    );
}
