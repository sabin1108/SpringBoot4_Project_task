package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BookRepositoryTest {
    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private EntityManager entityManager;

    private Book springBook;
    private Book jpaBook;

    @BeforeEach
    void setUp() {
        springBook = new Book();
        springBook.setTitle("스프링 부트 입문");
        springBook.setAuthor("홍길동");
        springBook.setIsbn("9788956746425");
        springBook.setPrice(30000);
        springBook.setPublishDate(LocalDate.of(2025, 5, 7));

        jpaBook = new Book();
        jpaBook.setTitle("JPA 프로그래밍");
        jpaBook.setAuthor("박둘리");
        jpaBook.setIsbn("9788956746432");
        jpaBook.setPrice(35000);
        jpaBook.setPublishDate(LocalDate.of(2025, 4, 30));
    }

    // 도서 등록 테스트
    @Test
    void testCreateBook() {
        saveSampleBooks();

        assertThat(springBook.getId()).isNotNull();
        assertThat(jpaBook.getId()).isNotNull();
        assertThat(bookRepository.findAll()).hasSize(2);

        Optional<Book> savedBook = bookRepository.findById(springBook.getId());
        assertThat(savedBook).isPresent();
        assertThat(savedBook.get().getTitle()).isEqualTo("스프링 부트 입문");
        assertThat(savedBook.get().getAuthor()).isEqualTo("홍길동");
        assertThat(savedBook.get().getIsbn()).isEqualTo("9788956746425");
        assertThat(savedBook.get().getPrice()).isEqualTo(30000);
        assertThat(savedBook.get().getPublishDate()).isEqualTo(LocalDate.of(2025, 5, 7));
    }

    // ISBN으로 도서 조회 테스트
    @Test
    void testFindByIsbn() {
        saveSampleBooks();

        Optional<Book> foundBook = bookRepository.findByIsbn("9788956746432");

        assertThat(foundBook).isPresent();
        assertThat(foundBook.get().getTitle()).isEqualTo("JPA 프로그래밍");
        assertThat(foundBook.get().getAuthor()).isEqualTo("박둘리");
        assertThat(foundBook.get().getIsbn()).isEqualTo("9788956746432");
        assertThat(foundBook.get().getPrice()).isEqualTo(35000);
        assertThat(foundBook.get().getPublishDate()).isEqualTo(LocalDate.of(2025, 4, 30));
    }

    // 저자명으로 도서 목록 조회 테스트
    @Test
    void testFindByAuthor() {
        saveSampleBooks();

        List<Book> foundBooks = bookRepository.findByAuthor("홍길동");

        assertThat(foundBooks).hasSize(1);
        assertThat(foundBooks.get(0).getAuthor()).isEqualTo("홍길동");
        assertThat(foundBooks.get(0).getIsbn()).isEqualTo("9788956746425");
    }

    // 도서 정보 수정 테스트
    @Test
    void testUpdateBook() {
        saveSampleBooks();
        Book book = bookRepository.findById(springBook.getId()).get();

        book.setTitle("스프링 부트 입문 개정판");
        book.setPrice(32000);
        bookRepository.saveAndFlush(book);
        entityManager.clear();

        Book updatedBook = bookRepository.findById(springBook.getId()).get();
        assertThat(updatedBook.getTitle()).isEqualTo("스프링 부트 입문 개정판");
        assertThat(updatedBook.getPrice()).isEqualTo(32000);
    }

    // 도서 삭제 테스트
    @Test
    void testDeleteBook() {
        saveSampleBooks();

        bookRepository.deleteById(springBook.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(bookRepository.findById(springBook.getId())).isEmpty();
        assertThat(bookRepository.findById(jpaBook.getId())).isPresent();
        assertThat(bookRepository.findAll()).hasSize(1);
    }

    private void saveSampleBooks() {
        bookRepository.saveAll(List.of(springBook, jpaBook));
        entityManager.flush();
        entityManager.clear();
    }
}
