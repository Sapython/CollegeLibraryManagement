package com.example.librarymanagement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Test
    void findAllWithAuthorsReturnsJoinedBooks() {
        Author author = authorRepository.save(new Author("Author One", "India"));
        bookRepository.save(new Book("Book One", "ISBN-1", 2024, author));

        List<Book> books = bookRepository.findAllWithAuthors();

        assertEquals(1, books.size());
        assertNotNull(books.get(0).getAuthor());
        assertEquals("Author One", books.get(0).getAuthor().getName());
    }

    @Test
    void searchFindsBooksByTextAndAuthorFilter() {
        Author author = authorRepository.save(new Author("Author Two", "India"));
        bookRepository.save(new Book("Second Book", "ISBN-2", 2023, author));

        List<Book> books = bookRepository.search("second", author.getId());

        assertEquals(1, books.size());
        assertEquals("Second Book", books.get(0).getTitle());
    }
}
