package com.example.librarymanagement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    @Query("""
            select a from Author a
            where lower(a.name) like lower(concat('%', :q, '%'))
               or lower(coalesce(a.country, '')) like lower(concat('%', :q, '%'))
            order by a.name
            """)
    List<Author> search(@Param("q") String q);
}
