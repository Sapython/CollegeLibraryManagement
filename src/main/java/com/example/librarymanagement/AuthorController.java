package com.example.librarymanagement;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping({"/authors", "/authors/"})
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @GetMapping({"", "/"})
    public String list(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("authors", authorService.list(q));
        model.addAttribute("authorForm", new AuthorForm());
        model.addAttribute("q", q);
        return "authors";
    }

    @GetMapping({"/new", "/new/"})
    public String createForm(Model model) {
        model.addAttribute("authors", authorService.list(""));
        model.addAttribute("authorForm", new AuthorForm());
        model.addAttribute("q", "");
        return "authors";
    }

    @GetMapping({"/edit", "/edit/"})
    public String editForm(@RequestParam Long id, Model model) {
        Author author = authorService.get(id);
        AuthorForm form = new AuthorForm();
        form.setId(author.getId());
        form.setName(author.getName());
        form.setCountry(author.getCountry());
        model.addAttribute("authors", authorService.list(""));
        model.addAttribute("authorForm", form);
        model.addAttribute("q", "");
        return "authors";
    }

    @PostMapping({"", "/"})
    public String save(@ModelAttribute AuthorForm form) {
        authorService.save(form);
        return "redirect:/authors";
    }

    @PostMapping({"/delete", "/delete/"})
    public String delete(@RequestParam Long id) {
        authorService.delete(id);
        return "redirect:/authors";
    }
}
