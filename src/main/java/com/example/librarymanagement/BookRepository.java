package com.example.librarymanagement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("""
            select b from Book b
            inner join b.author a
            """)
    List<Book> findAllWithAuthors();

    @Query("""
            select b from Book b
            left join b.author a
            where (:authorId is null or a.id = :authorId)
              and (
                   :q = ''
                or lower(b.title) like lower(concat('%', :q, '%'))
                or lower(coalesce(b.isbn, '')) like lower(concat('%', :q, '%'))
                or lower(coalesce(a.name, '')) like lower(concat('%', :q, '%'))
              )
            """)
    List<Book> search(@Param("q") String q, @Param("authorId") Long authorId);

    List<Book> findByAuthor_Id(Long authorId);
}
