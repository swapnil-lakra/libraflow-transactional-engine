package com.libraflow.libraflow_transactional_engine.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import com.libraflow.libraflow_transactional_engine.entity.Author;
import com.libraflow.libraflow_transactional_engine.entity.Book;
import com.libraflow.libraflow_transactional_engine.entity.LoanRecord;
import com.libraflow.libraflow_transactional_engine.entity.LoanStatus;
import com.libraflow.libraflow_transactional_engine.entity.Member;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

@DataJpaTest
@ActiveProfiles("pgtest")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class LoanRecordRepositoryNPlusOneTest {

    private static final int SEED_ACTIVE_LOANS = 5;
    
    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private LoanRecordRepository loanRecordRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Statistics stats;

    @BeforeEach
    void setUp(){
        stats = entityManagerFactory
            .unwrap(org.hibernate.SessionFactory.class)
            .getStatistics();
            
        for(int i = 1; i <= 5; i++){
            Author author = authorRepository
                .save(new Author("Author " + i, "India"));
            
            Book book = new Book("Book " + i, "ISBN-000" + i, 3);
            author.addBook(book);
            book = bookRepository.save(book);
            
            Member member = memberRepository.save(new Member(
                "Member " + i, "member" + i + "@libraflow.dev", true
            ));

            LocalDateTime now = LocalDateTime.now();
            loanRecordRepository.save(
                new LoanRecord(book, member, now, now.toLocalDate().plusDays(14))
            );
        }

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void entityGraphEliminatesNPlusOneOnActiveLoans(){
        stats.clear();

        List<LoanRecord> loans = loanRecordRepository
            .findAllByStatusWithGraph(LoanStatus.ACTIVE);
        List<String> summaries = loans.stream()
            .map(l -> l.getBook().getTitle() + " -> " + l.getMember().getName())
            .toList();

        assertThat(summaries).hasSize(5);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void findAllActiveLoansUsesSingleJoinFetchQuery() {
        stats.clear();
    
        
        List<LoanRecord> loans = loanRecordRepository.findAllByStatusJoinFetch(LoanStatus.ACTIVE);
        List<String> summaries = loans.stream()
            .map(l -> l.getBook().getTitle() + " -> " + l.getMember().getName())
            .toList();

        assertThat(summaries).hasSize(SEED_ACTIVE_LOANS);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1L);
    }
}
