package com.example.librarymanagement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void listSortsByTitleDescending() {
        Book b1 = new Book("B title", "ISBN-2", 2002, null);
        Book b2 = new Book("A title", "ISBN-1", 2001, null);
        when(bookRepository.search("", null)).thenReturn(List.of(b1, b2));

        List<Book> books = bookService.list("", null, "title", "desc");

        assertEquals("B title", books.get(0).getTitle());
        assertEquals("A title", books.get(1).getTitle());
    }

    @Test
    void saveCreatesNewBookWithAuthor() {
        Author author = new Author("Author", "Country");
        BookForm form = new BookForm();
        form.setTitle("New Book");
        form.setIsbn("ISBN-9");
        form.setPublishedYear(2025);
        form.setAuthorId(1L);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        bookService.save(form);

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        assertEquals("New Book", captor.getValue().getTitle());
        assertEquals("ISBN-9", captor.getValue().getIsbn());
        assertEquals(2025, captor.getValue().getPublishedYear());
        assertEquals("Author", captor.getValue().getAuthor().getName());
    }

    @Test
    void saveClearsAuthorWhenNull() {
        Book existing = new Book("Existing", "ISBN-10", 2020, new Author("Author", "Country"));
        BookForm form = new BookForm();
        form.setId(1L);
        form.setTitle("Updated");
        form.setIsbn("ISBN-11");
        form.setPublishedYear(2021);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(existing));

        bookService.save(form);

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        assertEquals("Updated", captor.getValue().getTitle());
        assertNull(captor.getValue().getAuthor());
    }
}
