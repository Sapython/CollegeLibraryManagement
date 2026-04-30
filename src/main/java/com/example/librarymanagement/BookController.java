package com.example.librarymanagement;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping({"/books", "/books/"})
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping({"", "/"})
    public String list(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) Long authorId,
            @RequestParam(defaultValue = "title") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            Model model
    ) {
        model.addAttribute("books", bookService.list(q, authorId, sort, dir));
        model.addAttribute("authors", bookService.authors());
        model.addAttribute("bookForm", new BookForm());
        model.addAttribute("q", q);
        model.addAttribute("authorId", authorId);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "books";
    }

    @GetMapping({"/new", "/new/"})
    public String createForm(Model model) {
        model.addAttribute("books", bookService.list("", null, "title", "asc"));
        model.addAttribute("authors", bookService.authors());
        model.addAttribute("bookForm", new BookForm());
        model.addAttribute("q", "");
        model.addAttribute("authorId", null);
        model.addAttribute("sort", "title");
        model.addAttribute("dir", "asc");
        return "books";
    }

    @GetMapping({"/edit", "/edit/"})
    public String editForm(@RequestParam Long id, Model model) {
        Book book = bookService.get(id);
        BookForm form = new BookForm();
        form.setId(book.getId());
        form.setTitle(book.getTitle());
        form.setIsbn(book.getIsbn());
        form.setPublishedYear(book.getPublishedYear());
        form.setAuthorId(book.getAuthor() == null ? null : book.getAuthor().getId());
        model.addAttribute("books", bookService.list("", null, "title", "asc"));
        model.addAttribute("authors", bookService.authors());
        model.addAttribute("bookForm", form);
        model.addAttribute("q", "");
        model.addAttribute("authorId", null);
        model.addAttribute("sort", "title");
        model.addAttribute("dir", "asc");
        return "books";
    }

    @PostMapping({"", "/"})
    public String save(@ModelAttribute BookForm form) {
        bookService.save(form);
        return "redirect:/books";
    }

    @PostMapping({"/delete", "/delete/"})
    public String delete(@RequestParam Long id) {
        bookService.delete(id);
        return "redirect:/books";
    }
}
