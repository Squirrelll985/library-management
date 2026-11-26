package com.example.library.controller;

import com.example.library.config.LoginInterceptor;
import com.example.library.entity.User;
import com.example.library.query.BookQuery;
import com.example.library.service.BookService;
import com.example.library.service.BorrowService;
import com.example.library.service.CategoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 读者前台：图书检索、借阅与个人借阅记录。
 */
@Controller
@RequestMapping("/reader")
public class PortalController {

    private final BookService bookService;
    private final BorrowService borrowService;
    private final CategoryService categoryService;

    public PortalController(BookService bookService, BorrowService borrowService, CategoryService categoryService) {
        this.bookService = bookService;
        this.borrowService = borrowService;
        this.categoryService = categoryService;
    }

    @GetMapping("/books")
    public String books(@ModelAttribute("q") BookQuery query, Model model) {
        model.addAttribute("page", bookService.page(query));
        model.addAttribute("categories", categoryService.listAll());
        return "reader/book-list";
    }

    @PostMapping("/books/{id}/borrow")
    public String borrow(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User user = currentUser(session);
        borrowService.borrow(user.getId(), id);
        ra.addFlashAttribute("msg", "借阅成功，请在 30 天内归还");
        return "redirect:/reader/borrows";
    }

    @GetMapping("/borrows")
    public String myBorrows(HttpSession session, Model model) {
        User user = currentUser(session);
        model.addAttribute("records", borrowService.listByUser(user.getId()));
        return "reader/my-borrow";
    }

    @PostMapping("/borrows/{id}/renew")
    public String renew(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User user = currentUser(session);
        borrowService.renew(id, user.getId());
        ra.addFlashAttribute("msg", "续借成功，借期延长 15 天");
        return "redirect:/reader/borrows";
    }

    @PostMapping("/borrows/{id}/return")
    public String returnBook(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User user = currentUser(session);
        if (!borrowService.listByUser(user.getId()).stream().anyMatch(r -> r.getId().equals(id))) {
            ra.addFlashAttribute("error", "只能归还本人借阅的图书");
            return "redirect:/reader/borrows";
        }
        borrowService.returnBook(id);
        ra.addFlashAttribute("msg", "还书成功，感谢配合");
        return "redirect:/reader/borrows";
    }

    private User currentUser(HttpSession session) {
        return (User) session.getAttribute(LoginInterceptor.SESSION_USER);
    }
}
