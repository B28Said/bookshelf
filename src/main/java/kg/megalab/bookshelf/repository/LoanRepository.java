package kg.megalab.bookshelf.repository;

import kg.megalab.bookshelf.entity.Loan;
import kg.megalab.bookshelf.report.ActiveReader;
import kg.megalab.bookshelf.report.PopularBook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @Query("""
        SELECT new kg.megalab.bookshelf.report.PopularBook(
            b.id, b.title, COUNT(l)
        )
        FROM Loan l
        JOIN l.book b
        WHERE l.issuedAt >= :since
        GROUP BY b.id, b.title
        ORDER BY COUNT(l) DESC, b.title, b.id
        """)
    List<PopularBook> findPopularBooks(
            @Param("since") LocalDate since,
            Pageable pageable
    );

    @Query("""
        SELECT new kg.megalab.bookshelf.report.ActiveReader(
            r.id, r.fullName, COUNT(l)
        )
        FROM Loan l
        JOIN l.reader r
        WHERE l.issuedAt >= :since
        GROUP BY r.id, r.fullName
        HAVING COUNT(l) >= :minLoans
        ORDER BY COUNT(l) DESC, r.id
        """)
    List<ActiveReader> findActiveReaders(
            @Param("since") LocalDate since,
            @Param("minLoans") long minLoans
    );
}
