package com.example.sms.controller;

import com.example.sms.common.BusinessException;
import com.example.sms.entity.Clazz;
import com.example.sms.service.ClassService;
import com.example.sms.service.StudentService;
import com.example.sms.service.TeacherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/class")
public class ClassController {

    private final ClassService classService;
    private final TeacherService teacherService;
    private final StudentService studentService;

    public ClassController(ClassService classService, TeacherService teacherService, StudentService studentService) {
        this.classService = classService;
        this.teacherService = teacherService;
        this.studentService = studentService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(required = false) Long editId,
                       @RequestParam(required = false) Boolean add,
                       Model model) {
        model.addAttribute("page", classService.page(keyword, pageNum, 10));
        model.addAttribute("keyword", keyword);
        model.addAttribute("teachers", teacherService.listAll());
        model.addAttribute("showForm", editId != null || Boolean.TRUE.equals(add));
        model.addAttribute("form", editId != null ? classService.getById(editId) : new Clazz());
        return "class/list";
    }

    @PostMapping("/save")
    public String save(Clazz clazz, RedirectAttributes attributes) {
        boolean isNew = clazz.getId() == null;
        try {
            classService.save(clazz);
            attributes.addFlashAttribute("msg", isNew ? "新增班级成功" : "修改班级成功");
        } catch (BusinessException e) {
            attributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/class";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes attributes) {
        if (studentService.countByClassId(id) > 0) {
            attributes.addFlashAttribute("error", "该班级下还有学生，不能删除");
            return "redirect:/class";
        }
        try {
            classService.delete(id);
            attributes.addFlashAttribute("msg", "删除班级成功");
        } catch (Exception e) {
            attributes.addFlashAttribute("error", "删除失败：该班级存在关联数据");
        }
        return "redirect:/class";
    }
}