package com.example.librarymanagement;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    public AuthorService(AuthorRepository authorRepository, BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
    }

    public List<Author> list(String q) {
        return q.isBlank() ? authorRepository.findAll() : authorRepository.search(q.trim());
    }

    public Author get(Long id) {
        return authorRepository.findById(id).orElseThrow();
    }

    @Transactional
    public void save(AuthorForm form) {
        Author author = form.getId() == null ? new Author() : authorRepository.findById(form.getId()).orElseThrow();
        author.setName(form.getName());
        author.setCountry(form.getCountry());
        authorRepository.save(author);
    }

    @Transactional
    public void delete(Long id) {
        List<Book> books = bookRepository.findByAuthor_Id(id);
        books.forEach(book -> book.setAuthor(null));
        bookRepository.saveAll(books);
        authorRepository.deleteById(id);
    }
}
