package com.example.sms.controller;

import com.example.sms.common.BusinessException;
import com.example.sms.entity.Course;
import com.example.sms.service.CourseService;
import com.example.sms.service.TeacherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/course")
public class CourseController {

    private final CourseService courseService;
    private final TeacherService teacherService;

    public CourseController(CourseService courseService, TeacherService teacherService) {
        this.courseService = courseService;
        this.teacherService = teacherService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long teacherId,
                       @RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(required = false) Long editId,
                       @RequestParam(required = false) Boolean add,
                       Model model) {
        model.addAttribute("page", courseService.page(keyword, teacherId, null, pageNum, 10));
        model.addAttribute("keyword", keyword);
        model.addAttribute("teacherId", teacherId);
        model.addAttribute("teachers", teacherService.listAll());
        model.addAttribute("showForm", editId != null || Boolean.TRUE.equals(add));
        model.addAttribute("form", editId != null ? courseService.getById(editId) : new Course());
        return "course/list";
    }

    @PostMapping("/save")
    public String save(Course course, RedirectAttributes attributes) {
        boolean isNew = course.getId() == null;
        try {
            courseService.save(course);
            attributes.addFlashAttribute("msg", isNew ? "新增课程成功" : "修改课程成功");
        } catch (BusinessException e) {
            attributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/course";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes attributes) {
        try {
            courseService.delete(id);
            attributes.addFlashAttribute("msg", "删除课程成功");
        } catch (Exception e) {
            attributes.addFlashAttribute("error", "删除失败：该课程存在关联数据");
        }
        return "redirect:/course";
    }
}