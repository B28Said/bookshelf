
package kg.megalab.bookshelf.entity;

import jakarta.persistence.*;
import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "authors")
public class Author
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String fullName;

    private Integer birthYear;

    @ManyToMany(mappedBy = "authors")
    private Set<Book> books = new HashSet<>();

    protected Author()
    {
    }

    public Author(String fullName, Integer birthYear)
    {
        this.fullName = fullName;
        this.birthYear = birthYear;
    }

    public Long getId()
    {
        return id;
    }

    public String getFullName()
    {
        return fullName;
    }

    public Integer getBirthYear()
    {
        return birthYear;
    }

    public Set<Book> getBooks()
    {
        return books;
    }

    public void updateDetails(String fullName, Integer birthYear)
    {
        this.fullName = fullName;
        this.birthYear = birthYear;
    }
}
