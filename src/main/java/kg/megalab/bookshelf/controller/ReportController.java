
package kg.megalab.bookshelf.controller;

import kg.megalab.bookshelf.report.ActiveReader;
import kg.megalab.bookshelf.report.GenreStats;
import kg.megalab.bookshelf.report.PopularBook;
import kg.megalab.bookshelf.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController
{
    private final ReportService reportService;

    public ReportController(ReportService reportService)
    {
        this.reportService = reportService;
    }

    @GetMapping("/popular-books")
    public List<PopularBook> findPopularBooks(
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(defaultValue = "10") int limit
    )
    {
        return reportService.findPopularBooks(days, limit);
    }

    @GetMapping("/active-readers")
    public List<ActiveReader> findActiveReaders(
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(defaultValue = "2") long minLoans
    )
    {
        return reportService.findActiveReaders(days, minLoans);
    }

    @GetMapping("/genres")
    public List<GenreStats> findGenreStats()
    {
        return reportService.findGenreStats();
    }
}
