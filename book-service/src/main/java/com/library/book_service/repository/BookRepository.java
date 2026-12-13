package com.library.book_service.repository;

import com.library.book_service.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbn(String isbn);

    @Query("""
            select b from Book b
            where lower(b.title) like lower(concat('%', :keyword, '%'))
               or lower(b.author) like lower(concat('%', :keyword, '%'))
               or lower(b.isbn) like lower(concat('%', :keyword, '%'))
               or lower(b.category) like lower(concat('%', :keyword, '%'))
            order by b.title
            """)
    List<Book> search(@Param("keyword") String keyword);
}
