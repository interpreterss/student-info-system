package com.example.sms.controller;

import com.example.sms.common.BusinessException;
import com.example.sms.service.CourseService;
import com.example.sms.service.SelectionService;
import com.example.sms.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/selection")
public class SelectionController {

    private final SelectionService selectionService;
    private final StudentService studentService;
    private final CourseService courseService;

    public SelectionController(SelectionService selectionService, StudentService studentService,
                               CourseService courseService) {
        this.selectionService = selectionService;
        this.studentService = studentService;
        this.courseService = courseService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long courseId,
                       @RequestParam(defaultValue = "1") Integer pageNum,
                       Model model) {
        model.addAttribute("page", selectionService.page(null, courseId, keyword, pageNum, 10));
        model.addAttribute("keyword", keyword);
        model.addAttribute("courseId", courseId);
        model.addAttribute("students", studentService.listAll());
        model.addAttribute("courses", courseService.listAll());
        return "selection/list";
    }

    @PostMapping("/add")
    public String add(@RequestParam Long studentId, @RequestParam Long courseId, RedirectAttributes attributes) {
        try {
            selectionService.select(studentId, courseId);
            attributes.addFlashAttribute("msg", "选课成功");
        } catch (BusinessException e) {
            attributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/selection";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes attributes) {
        selectionService.deleteById(id);
        attributes.addFlashAttribute("msg", "退课记录已删除");
        return "redirect:/selection";
    }
}