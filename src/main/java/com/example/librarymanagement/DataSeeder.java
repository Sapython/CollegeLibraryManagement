package com.example.librarymanagement;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(AuthorRepository authorRepository, BookRepository bookRepository) {
        return args -> {
            if (authorRepository.count() > 0 || bookRepository.count() > 0) {
                return;
            }

            List<Author> authors = authorRepository.saveAll(List.of(
                    new Author("George Orwell", "United Kingdom"),
                    new Author("Jane Austen", "United Kingdom"),
                    new Author("Mark Twain", "United States"),
                    new Author("Fyodor Dostoevsky", "Russia"),
                    new Author("Rabindranath Tagore", "India"),
                    new Author("Chinua Achebe", "Nigeria"),
                    new Author("Haruki Murakami", "Japan"),
                    new Author("Gabriel Garcia Marquez", "Colombia"),
                    new Author("Isabel Allende", "Chile"),
                    new Author("J. K. Rowling", "United Kingdom")
            ));

            bookRepository.saveAll(List.of(
                    new Book("1984", "ISBN-1984-001", 1949, authors.get(0)),
                    new Book("Pride and Prejudice", "ISBN-1813-002", 1813, authors.get(1)),
                    new Book("Adventures of Huckleberry Finn", "ISBN-1884-003", 1884, authors.get(2)),
                    new Book("Crime and Punishment", "ISBN-1866-004", 1866, authors.get(3)),
                    new Book("Gitanjali", "ISBN-1910-005", 1910, authors.get(4)),
                    new Book("Things Fall Apart", "ISBN-1958-006", 1958, authors.get(5)),
                    new Book("Kafka on the Shore", "ISBN-2002-007", 2002, authors.get(6)),
                    new Book("One Hundred Years of Solitude", "ISBN-1967-008", 1967, authors.get(7)),
                    new Book("The House of the Spirits", "ISBN-1982-009", 1982, authors.get(8)),
                    new Book("Harry Potter and the Sorcerer's Stone", "ISBN-1997-010", 1997, authors.get(9))
            ));
        };
    }
}
