package com.example.library.controller;

import com.example.library.entity.Book;
import com.example.library.query.BorrowQuery;
import com.example.library.service.BookService;
import com.example.library.service.BorrowService;
import com.example.library.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 后台借阅管理：借书登记、还书与记录查询。
 */
@Controller
@RequestMapping("/admin/borrows")
public class BorrowController {

    private final BorrowService borrowService;
    private final BookService bookService;
    private final UserService userService;

    public BorrowController(BorrowService borrowService, BookService bookService, UserService userService) {
        this.borrowService = borrowService;
        this.bookService = bookService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@ModelAttribute("q") BorrowQuery query, Model model) {
        model.addAttribute("page", borrowService.page(query));
        return "admin/borrow-list";
    }

    @GetMapping("/new")
    public String borrowForm(Model model) {
        List<Book> books = bookService.listAvailable();
        model.addAttribute("books", books);
        model.addAttribute("readers", userService.listAllReaders());
        return "admin/borrow-form";
    }

    @PostMapping
    public String borrow(@RequestParam Long userId,
                         @RequestParam Long bookId,
                         RedirectAttributes ra) {
        borrowService.borrow(userId, bookId);
        ra.addFlashAttribute("msg", "借阅登记成功，借期 30 天");
        return "redirect:/admin/borrows";
    }

    @PostMapping("/{id}/return")
    public String returnBook(@PathVariable Long id, RedirectAttributes ra) {
        borrowService.returnBook(id);
        ra.addFlashAttribute("msg", "还书办理成功");
        return "redirect:/admin/borrows";
    }
}
