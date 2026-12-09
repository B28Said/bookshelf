package kg.megalab.bookshelf.service;

import kg.megalab.bookshelf.exception.InvalidRequestException;
import kg.megalab.bookshelf.report.ActiveReader;
import kg.megalab.bookshelf.report.GenreStats;
import kg.megalab.bookshelf.report.PopularBook;
import kg.megalab.bookshelf.repository.GenreRepository;
import kg.megalab.bookshelf.repository.LoanRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService
{
    private final LoanRepository loanRepository;
    private final GenreRepository genreRepository;

    public ReportService(LoanRepository loanRepository, GenreRepository genreRepository)
    {
        this.loanRepository = loanRepository;
        this.genreRepository = genreRepository;
    }

    public List<PopularBook> findPopularBooks(int days, int limit)
    {
        validateDays(days);

        if (limit < 1 || limit > 50)
        {
            throw new InvalidRequestException(
                    "limit должен быть от 1 до 50"
            );
        }

        LocalDate since = LocalDate.now().minusDays(days - 1);

        return loanRepository.findPopularBooks(
                since, PageRequest.of(0, limit)
        );
    }

    public List<ActiveReader> findActiveReaders(int days, long minLoans)
    {
        validateDays(days);

        if (minLoans < 1)
        {
            throw new InvalidRequestException(
                    "minLoans должен быть не меньше 1"
            );
        }

        LocalDate since = LocalDate.now().minusDays(days - 1);

        return loanRepository.findActiveReaders(since, minLoans);
    }

    public List<GenreStats> findGenreStats()
    {
        return genreRepository.findGenreStats();
    }

    private void validateDays(int days)
    {
        if (days < 1 || days > 365)
        {
            throw new InvalidRequestException(
                    "days должен быть от 1 до 365"
            );
        }
    }
}
