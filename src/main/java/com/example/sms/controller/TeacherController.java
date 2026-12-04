package com.example.sms.controller;

import com.example.sms.common.BusinessException;
import com.example.sms.entity.Teacher;
import com.example.sms.service.TeacherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(required = false) Long editId,
                       @RequestParam(required = false) Boolean add,
                       Model model) {
        model.addAttribute("page", teacherService.page(keyword, pageNum, 10));
        model.addAttribute("keyword", keyword);
        model.addAttribute("showForm", editId != null || Boolean.TRUE.equals(add));
        model.addAttribute("form", editId != null ? teacherService.getById(editId) : new Teacher());
        return "teacher/list";
    }

    @PostMapping("/save")
    public String save(Teacher teacher, RedirectAttributes attributes) {
        boolean isNew = teacher.getId() == null;
        try {
            teacherService.save(teacher);
            attributes.addFlashAttribute("msg", isNew ? "新增教师成功" : "修改教师成功");
        } catch (BusinessException e) {
            attributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes attributes) {
        try {
            teacherService.delete(id);
            attributes.addFlashAttribute("msg", "删除教师成功");
        } catch (Exception e) {
            attributes.addFlashAttribute("error", "删除失败：该教师存在关联数据");
        }
        return "redirect:/teacher";
    }
}