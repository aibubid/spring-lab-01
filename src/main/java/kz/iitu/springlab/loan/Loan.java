package kz.iitu.springlab.loan;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "loan")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false)
    private boolean returned;

    protected Loan() { }

    public Long getId() { return id; }
    public Long getBookId() { return bookId; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isReturned() { return returned; }
}