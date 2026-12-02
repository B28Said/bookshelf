package kg.megalab.bookshelf.entity;

import jakarta.persistence.*;
import kg.megalab.bookshelf.exception.BusinessRuleException;
import java.util.Set;
import java.util.HashSet;
import java.util.Collection;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, unique = true, length = 17)
    private String isbn;

    private Integer publishedYear;

    @Column(nullable = false)
    private int totalCopies;

    @Column(nullable = false)
    private int availableCopies;


    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "book_authors",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id")
    )
    private Set<Author> authors = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "book_genres",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    private Set<Genre> genres = new HashSet<>();


    protected Book() {
    }

    public Book(String title, String isbn, Integer publishedYear, int totalCopies)
    {
        if (totalCopies < 1)
        {
            throw new IllegalArgumentException(
                    "Количество экземпляров должно быть больше нуля"
            );
        }

        this.title = title;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public void changeTotalCopies(int newTotal){
        int borrowed = totalCopies - availableCopies;
        if(newTotal < borrowed){
            throw new IllegalArgumentException("Нельзя установить количество меньше числа выданных экземпляров");
        }

        this.totalCopies = newTotal;
        this.availableCopies = newTotal - borrowed;
    }

    public void updateDetails(String title, String isbn, Integer publishedYear)
    {
        this.title = title;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getIsbn() {
        return isbn;
    }

    public Integer getPublishedYear() {
        return publishedYear;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }


    public Set<Author> getAuthors()
    {
        return authors;
    }

    public Set<Genre> getGenres()
    {
        return genres;
    }


    public void issueCopy()
    {
        if (availableCopies <= 0)
        {
            throw new BusinessRuleException(
                    "Нет свободных экземпляров книги: " + title
            );
        }

        availableCopies--;
    }

    public void returnCopy()
    {
        if (availableCopies >= totalCopies)
        {
            throw new IllegalStateException(
                    "Все экземпляры уже в библиотеке"
            );
        }

        availableCopies++;
    }


    public void addAuthor(Author author)
    {
        authors.add(author);
        author.getBooks().add(this);
    }

    public void removeAuthor(Author author)
    {
        authors.remove(author);
        author.getBooks().remove(this);
    }

    public void replaceAuthors(Collection<Author> newAuthors)
    {
        for (Author author : new HashSet<>(authors))
        {
            removeAuthor(author);
        }

        newAuthors.forEach(this::addAuthor);
    }

    public void replaceGenres(Collection<Genre> newGenres)
    {
        genres.clear();
        genres.addAll(newGenres);
    }

}
