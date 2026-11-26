package com.example.library.controller;

import com.example.library.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 后台读者账号管理。
 */
@Controller
@RequestMapping("/admin/readers")
public class ReaderController {

    private final UserService userService;

    public ReaderController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("readers", userService.listReaders(keyword));
        model.addAttribute("keyword", keyword);
        return "admin/reader-list";
    }

    @PostMapping
    public String create(@RequestParam String username,
                         @RequestParam String realName,
                         @RequestParam(required = false) String phone,
                         @RequestParam(required = false) String email,
                         RedirectAttributes ra) {
        userService.createReader(username, realName, phone, email);
        ra.addFlashAttribute("msg", "读者账号 " + username + " 创建成功，初始密码为 123456");
        return "redirect:/admin/readers";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id,
                               @RequestParam Integer status,
                               RedirectAttributes ra) {
        userService.changeStatus(id, status);
        ra.addFlashAttribute("msg", status == 1 ? "账号已启用" : "账号已停用");
        return "redirect:/admin/readers";
    }

    @PostMapping("/{id}/reset")
    public String resetPassword(@PathVariable Long id, RedirectAttributes ra) {
        userService.resetPassword(id);
        ra.addFlashAttribute("msg", "密码已重置为 123456");
        return "redirect:/admin/readers";
    }
}
