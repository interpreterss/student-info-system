package com.example.sms.controller;

import com.example.sms.service.LogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/log")
public class LogController {

    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") Integer pageNum,
                       Model model) {
        model.addAttribute("page", logService.page(keyword, pageNum, 15));
        model.addAttribute("keyword", keyword);
        return "log/list";
    }

    @PostMapping("/clear")
    public String clear(RedirectAttributes attributes) {
        logService.clear();
        attributes.addFlashAttribute("msg", "日志已清空");
        return "redirect:/log";
    }
}