package com.libraflow.libraflow_transactional_engine.entity;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(
    name = "books",
    indexes = @Index(name = "idx_books_author_id", columnList = "author_id")
)
public class Book {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, unique = true, length = 32)
    private String isbn;

    @Column(nullable = false, name = "total_copies")
    private int totalCopies;

    @Column(nullable = false, name = "available_copies")
    private int availableCopies;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @OneToMany(mappedBy = "book", fetch = FetchType.LAZY)
    private List<LoanRecord> loanRecords = new ArrayList<>();

    protected Book(){}

    public Book(String title, String isbn, int totalCopies){
        if(totalCopies < 0){
            throw new IllegalArgumentException("totalCopies cannot be negative");
        }

        this.title = title;
        this.isbn = isbn;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies; // Initial state for a brand-new book
    }

    public void decrementAvailableCopies(){
        if(this.availableCopies <= 0){
            throw new IllegalStateException("No copies available for book id="+id);
        }
        this.availableCopies--;
    }

    public void incrementAvailableCopies(){
        if(this.availableCopies >= this.totalCopies){
            throw new IllegalStateException("Available copies cannot exceed total copies for book id=" + id);
        }
        this.availableCopies++;
    }

    public Long getId(){
        return id;
    }

    public String getTitle(){
        return title;
    }

    public void setTitle(String title){
        this.title = title;
    }

    public String getIsbn(){
        return isbn;
    }

    public void setIsbn(String isbn){
        this.isbn = isbn;
    }

    public int getTotalCopies(){
        return totalCopies;
    }

    public void updateTotalCopies(int newTotalCopies){
        
        if(newTotalCopies < 0){
            throw new IllegalArgumentException("totalCopies cannot be negative");
        }

        int delta = newTotalCopies - this.totalCopies;
        int updatedAvailable = this.availableCopies + delta;

        if(updatedAvailable < 0){
            throw new IllegalStateException(
                "Cannot reduce totalCopies below currently issued books"
            );
        }

        this.totalCopies = newTotalCopies;
        this.availableCopies = updatedAvailable;
    }

    public int getAvailableCopies(){
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies){
        this.availableCopies = availableCopies;
    }

    public Long getVersion(){
        return version;
    }

    public Author getAuthor(){
        return author;
    }

    public void setAuthor(Author author){
        this.author = author;
    }

    // public List<LoanRecord> getLoanRecords(){
    //     return loanRecords; 
    // }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof Book other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode(){
        return getClass().hashCode();
    }

    @Override
    public String toString(){
        return "Book{id=" + id + ", title='" + title + "', isbn='" + isbn + "', available=" + availableCopies + "/" + totalCopies + "}";
    }

}
