
package kg.megalab.bookshelf.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "readers")
public class Reader
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @OneToMany(mappedBy = "reader")
    private List<Loan> loans = new ArrayList<>();

    @Column(nullable = false, length = 20)
    private String phone;

    protected Reader()
    {
    }

    public Reader(String fullName, String email, String phone)
    {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public List<Loan> getLoans()
    {
        return loans;
    }

    public Long getId()
    {
        return id;
    }

    public String getFullName()
    {
        return fullName;
    }

    public String getEmail()
    {
        return email;
    }

    public String getPhone() { return phone; }

    public void updateDetails(String fullName, String email, String phone)
    {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public void addLoan(Loan loan)
    {
        loans.add(loan);
        loan.setReader(this);
    }
}
