package com.example.library.controller;

import com.example.library.entity.Book;
import com.example.library.query.BookQuery;
import com.example.library.service.BookService;
import com.example.library.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

/**
 * 后台图书管理。
 */
@Controller
@RequestMapping("/admin/books")
public class BookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    public BookController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@ModelAttribute("q") BookQuery query, Model model) {
        model.addAttribute("page", bookService.page(query));
        model.addAttribute("categories", categoryService.listAll());
        return "admin/book-list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Book book = new Book();
        book.setTotal(1);
        book.setStock(1);
        book.setStatus(1);
        book.setPrice(new BigDecimal("39.00"));
        model.addAttribute("book", book);
        model.addAttribute("categories", categoryService.listAll());
        return "admin/book-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.getById(id));
        model.addAttribute("categories", categoryService.listAll());
        return "admin/book-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("book") Book book,
                       BindingResult result,
                       Model model,
                       RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.listAll());
            return "admin/book-form";
        }
        if (book.getId() == null) {
            bookService.create(book);
            ra.addFlashAttribute("msg", "《" + book.getTitle() + "》已入库");
        } else {
            bookService.update(book);
            ra.addFlashAttribute("msg", "图书信息已保存");
        }
        return "redirect:/admin/books";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        Book book = bookService.getById(id);
        bookService.delete(id);
        ra.addFlashAttribute("msg", "《" + book.getTitle() + "》已从馆藏中移除");
        return "redirect:/admin/books";
    }
}
