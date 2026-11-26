package com.example.library.controller;

import com.example.library.service.StatsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 后台工作台。
 */
@Controller
@RequestMapping("/admin")
public class AdminIndexController {

    private final StatsService statsService;

    public AdminIndexController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/index")
    public String index(Model model) {
        model.addAllAttributes(statsService.dashboard());
        return "admin/index";
    }
}
