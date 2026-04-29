package com.example.librarymanagement;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    public List<Book> list(String q, Long authorId, String sort, String dir) {
        List<Book> books = new java.util.ArrayList<>(bookRepository.search(q.trim(), authorId));
        books.sort(sortBooks(sort, dir));
        return books;
    }

    public List<Book> joinedBooks() {
        return bookRepository.findAllWithAuthors();
    }

    public Book get(Long id) {
        return bookRepository.findById(id).orElseThrow();
    }

    @Transactional
    public void save(BookForm form) {
        Book book = form.getId() == null ? new Book() : bookRepository.findById(form.getId()).orElseThrow();
        book.setTitle(form.getTitle());
        book.setIsbn(form.getIsbn());
        book.setPublishedYear(form.getPublishedYear());
        book.setAuthor(form.getAuthorId() == null ? null : authorRepository.findById(form.getAuthorId()).orElseThrow());
        bookRepository.save(book);
    }

    public List<Author> authors() {
        return authorRepository.findAll();
    }

    public Author author(Long id) {
        return authorRepository.findById(id).orElseThrow();
    }

    public List<Book> booksByAuthor(Long authorId) {
        return bookRepository.findByAuthor_Id(authorId);
    }

    public void delete(Long id) {
        bookRepository.deleteById(id);
    }

    private Comparator<Book> sortBooks(String sort, String dir) {
        Comparator<Book> comparator = switch (sort) {
            case "isbn" -> Comparator.comparing(book -> nullSafe(book.getIsbn()));
            case "year" -> Comparator.comparing(book -> book.getPublishedYear() == null ? Integer.MIN_VALUE : book.getPublishedYear());
            case "author" -> Comparator.comparing(book -> book.getAuthor() == null ? "" : nullSafe(book.getAuthor().getName()));
            default -> Comparator.comparing(book -> nullSafe(book.getTitle()));
        };
        return "desc".equalsIgnoreCase(dir) ? comparator.reversed() : comparator;
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
