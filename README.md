# College Library Management

Spring Boot app for managing books and authors with Docker, PostgreSQL, JPA, JSP, jQuery, and CSS.

GitHub URL: https://github.com/sapython/CollegeLibraryManagement

## Entity Relationship Design

The project uses two entities:

- `Author`
- `Book`

Relationship:

- One `Author` can have many `Book` records.
- Each `Book` belongs to one `Author`.

Mermaid ER diagram:

```mermaid
erDiagram
  AUTHOR ||--o{ BOOK : writes
  AUTHOR {
    bigint id
    string name
    string country
  }
  BOOK {
    bigint id
    string title
    string isbn
    int published_year
    bigint author_id
  }
```

Relevant code:

- [Author.java](./src/main/java/com/example/librarymanagement/Author.java)
- [Book.java](./src/main/java/com/example/librarymanagement/Book.java)

Code notes:

- `Author` is the parent entity. It stores the author metadata and exposes the inverse side of the relationship through `@OneToMany`.
- `Book` owns the relationship through `@ManyToOne` and the `author_id` foreign key column.
- The `unique` constraints on `name`, `title`, and `isbn` are there to make integrity violations visible during testing and form submission.

```java
@OneToMany(mappedBy = "author")
private List<Book> books = new ArrayList<>();
```

This is the non-owning side. `Author` does not store the foreign key directly. The `mappedBy` value points to the field on `Book` that owns the relationship.

```java
@ManyToOne
@JoinColumn(name = "author_id")
private Author author;
```

This is the owning side. `author_id` is the actual foreign key column in the `book` table.

## Implementation Details

### Database Population

The app seeds 10 authors and 10 books on startup using `CommandLineRunner`.

Code:

- [DataSeeder.java](./src/main/java/com/example/librarymanagement/DataSeeder.java)

Code notes:

- `DataSeeder` uses `CommandLineRunner`, so it runs after the application context starts.
- It checks row counts first and exits if data already exists.
- It inserts authors first, then reuses those saved entities when creating books so the foreign key is valid.

```java
if (authorRepository.count() > 0 || bookRepository.count() > 0) {
    return;
}
```

This prevents duplicate seed data every time the app restarts.

```java
List<Author> authors = authorRepository.saveAll(List.of(
    new Author("George Orwell", "United Kingdom"),
    new Author("Jane Austen", "United Kingdom")
));
```

The authors are saved first because the books need valid author ids.

Screenshot:

- `TODO: add screenshot of seeded data on /books`

### Create Operation

Create forms are implemented in JSP and opened through jQuery modals.

Flow:

- User clicks `New Book` or `New Author`
- JSP modal opens
- Form submits to controller
- Service layer validates and saves the entity
- Integrity violations are handled globally and redirected back with an error

Code:

- [books.jsp](./src/main/webapp/WEB-INF/jsp/books.jsp)
- [authors.jsp](./src/main/webapp/WEB-INF/jsp/authors.jsp)
- [BookController.java](./src/main/java/com/example/librarymanagement/BookController.java)
- [AuthorController.java](./src/main/java/com/example/librarymanagement/AuthorController.java)
- [BookService.java](./src/main/java/com/example/librarymanagement/BookService.java)
- [AuthorService.java](./src/main/java/com/example/librarymanagement/AuthorService.java)
- [GlobalExceptionHandler.java](./src/main/java/com/example/librarymanagement/GlobalExceptionHandler.java)

Code notes:

- The JSP page owns the modal markup and jQuery opens or closes the modal.
- The controller only handles request data and view binding.
- The service layer checks the author id, fills the entity fields, and saves the record.
- `GlobalExceptionHandler` catches `DataIntegrityViolationException` and redirects back to the list page with a simple error flag.

```java
@PostMapping({"", "/"})
public String save(@ModelAttribute BookForm form) {
    bookService.save(form);
    return "redirect:/books";
}
```

The controller stays thin. It does not do persistence work directly.

```java
@ExceptionHandler(DataIntegrityViolationException.class)
public String handleIntegrity(HttpServletRequest request) {
    String referer = request.getHeader("Referer");
    if (referer != null && referer.contains("/authors")) {
        return "redirect:/authors?error=integrity";
    }
    return "redirect:/books?error=integrity";
}
```

This keeps duplicate-name or duplicate-isbn failures from dumping a raw stack trace at the user.

Screenshots:

- `TODO: add screenshot of book create modal`
- `TODO: add screenshot of author create modal`

### Read Operation

The list pages show all records and support search, filtering, and sorting.

Book list features:

- text search on title, ISBN, and author name
- filter by author
- sort by title, ISBN, year, or author

Author list features:

- text search on name and country

Custom join query:

- `BookRepository.findAllWithAuthors()` uses an inner join between books and authors

Code:

- [BookRepository.java](./src/main/java/com/example/librarymanagement/BookRepository.java)
- [AuthorRepository.java](./src/main/java/com/example/librarymanagement/AuthorRepository.java)
- [BookController.java](./src/main/java/com/example/librarymanagement/BookController.java)
- [AuthorController.java](./src/main/java/com/example/librarymanagement/AuthorController.java)
- [books.jsp](./src/main/webapp/WEB-INF/jsp/books.jsp)
- [authors.jsp](./src/main/webapp/WEB-INF/jsp/authors.jsp)

Code notes:

- `BookRepository.search(...)` handles text search and the optional author filter.
- `BookRepository.findAllWithAuthors()` uses an inner join to satisfy the assignment requirement for a custom join query.
- The controller passes `q`, `authorId`, `sort`, and `dir` straight through to the service so the page state stays in the URL.
- JSTL is used in the JSPs for loops, conditions, and dropdown selection.

```java
@Query("""
        select b from Book b
        inner join b.author a
        """)
List<Book> findAllWithAuthors();
```

This is the custom join query the assignment asked for. It only returns books that have an author.

```java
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
```

This query combines text search and filtering in one place instead of spreading that logic across the controller.

Screenshots:

- `TODO: add screenshot of books list`
- `TODO: add screenshot of authors list`

### Update Operation

Update is handled through edit forms on the list pages.

Flow:

- User clicks `Edit`
- Current values are loaded into the form
- User changes the fields
- Controller sends the update to the service layer
- Updated entity is saved back to the database

Code:

- [BookController.java](./src/main/java/com/example/librarymanagement/BookController.java)
- [AuthorController.java](./src/main/java/com/example/librarymanagement/AuthorController.java)
- [BookService.java](./src/main/java/com/example/librarymanagement/BookService.java)
- [AuthorService.java](./src/main/java/com/example/librarymanagement/AuthorService.java)
- [books.jsp](./src/main/webapp/WEB-INF/jsp/books.jsp)
- [authors.jsp](./src/main/webapp/WEB-INF/jsp/authors.jsp)

Code notes:

- The edit route loads the current entity by id and copies the values into a form object.
- The service updates the existing entity instead of creating a new one, so the database row stays stable.
- For books, the selected author is resolved again before save so the foreign key is updated correctly.
- For author deletion, linked books are unassigned first to avoid a foreign key failure.

```java
Book existing = bookRepository.findById(form.getId()).orElseThrow();
existing.setTitle(form.getTitle());
existing.setIsbn(form.getIsbn());
existing.setPublishedYear(form.getPublishedYear());
existing.setAuthor(form.getAuthorId() == null ? null : authorRepository.findById(form.getAuthorId()).orElseThrow());
bookRepository.save(existing);
```

This is the update path. The row is loaded first, mutated, and saved back. That is simpler and safer than building a new object for updates.

Screenshots:

- `TODO: add screenshot of book edit form`
- `TODO: add screenshot of author edit form`

## Challenges Faced
- Matching Spring Boot, Java, Maven, and JSP requirements took a couple of dependency fixes. I kept the stack simple instead of mixing build tools or adding extra frameworks.
- JSTL `LoopTag` was missing at runtime because the API jar was not present. Adding the JSTL API dependency fixed the JSP taglib error.
- Spring Boot JSP support needed `war` packaging and Jasper. Without that, the views would not render correctly.
- The first form layout stacked the save button below the fields. Changing the form container to a flex row fixed the layout without adding extra markup.
- Controllers were too close to the repository layer at first. Moving the logic into services made the code cleaner and matched the assignment better.
- Integrity violations needed a predictable response instead of a raw stack trace. The global exception handler redirects back to the list page with an error flag.

Code note:

- The service layer also made the unit tests easier because the repository and business logic could be checked separately.

```java
@ExtendWith(MockitoExtension.class)
class BookServiceTest {
```

The service tests use Mockito so the business logic can be checked without starting the full app.

## Tech Stack

- Spring Boot 3
- Spring Data JPA
- PostgreSQL 16
- JSP
- JSTL
- jQuery
- Docker Compose

## Run

```bash
docker compose up --build
```

Open:

- `http://localhost:8080/books`
- `http://localhost:8080/authors`

## Defaults

- Database: `demo`
- Username: `demo`
- Password: `demo`

## Notes

- The app runs in Docker.
- JSP views are under `src/main/webapp/WEB-INF/jsp`.
