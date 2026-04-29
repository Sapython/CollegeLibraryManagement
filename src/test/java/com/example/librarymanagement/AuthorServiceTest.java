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
class AuthorServiceTest {

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private AuthorService authorService;

    @Test
    void saveUpdatesExistingAuthor() {
        Author existing = new Author("Old", "Old Country");
        AuthorForm form = new AuthorForm();
        form.setId(1L);
        form.setName("New");
        form.setCountry("New Country");
        when(authorRepository.findById(1L)).thenReturn(Optional.of(existing));

        authorService.save(form);

        ArgumentCaptor<Author> captor = ArgumentCaptor.forClass(Author.class);
        verify(authorRepository).save(captor.capture());
        assertEquals("New", captor.getValue().getName());
        assertEquals("New Country", captor.getValue().getCountry());
    }

    @Test
    void deleteUnlinksBooksBeforeRemovingAuthor() {
        Author author = new Author("Author", "Country");
        Book book = new Book("Book", "ISBN-1", 2024, author);
        when(bookRepository.findByAuthor_Id(1L)).thenReturn(List.of(book));

        authorService.delete(1L);

        ArgumentCaptor<Iterable<Book>> captor = ArgumentCaptor.forClass(Iterable.class);
        verify(bookRepository).saveAll(captor.capture());
        Book saved = captor.getValue().iterator().next();
        assertNull(saved.getAuthor());
        verify(authorRepository).deleteById(1L);
    }
}
