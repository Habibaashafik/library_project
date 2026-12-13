package com.library.book_service.config;

import com.library.book_service.domain.Book;
import com.library.book_service.domain.BookCopy;
import com.library.book_service.repository.BookCopyRepository;
import com.library.book_service.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final BookRepository books;
    private final BookCopyRepository copies;
    private final boolean enabled;

    public DataSeeder(BookRepository books, BookCopyRepository copies,
                      @Value("${library.seed.enabled:true}") boolean enabled) {
        this.books = books;
        this.copies = copies;
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (!enabled || books.count() > 0) {
            return;
        }

        add("Java Basics", "John Smith", "1001", "Programming", 2);
        add("Python Guide", "David Lee", "1002", "Programming", 3);
        add("Clean Code", "Robert Martin", "1003", "Programming", 2);

        add("Harry Potter", "J.K. Rowling", "2001", "Fiction", 3);
        add("The Hobbit", "J.R.R. Tolkien", "2002", "Fiction", 2);

        add("Space and Stars", "Mark Brown", "3001", "Science", 2);
        add("The Human Body", "Anna White", "3002", "Science", 1);

        log.info("Seeded {} books and {} copies", books.count(), copies.count());
    }

    private void add(String title, String author, String isbn, String category, int numberOfCopies) {
        Book book = new Book(title, author, isbn, category);
        book.setDescription(title + " by " + author);
        book = books.save(book);

        for (int i = 1; i <= numberOfCopies; i++) {
            copies.save(new BookCopy(book, isbn + "-" + i, "Shelf " + category.charAt(0)));
        }
    }
}
