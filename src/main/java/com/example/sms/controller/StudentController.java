package com.example.sms.controller;

import com.example.sms.common.BusinessException;
import com.example.sms.entity.Clazz;
import com.example.sms.entity.Student;
import com.example.sms.service.ClassService;
import com.example.sms.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;
    private final ClassService classService;

    public StudentController(StudentService studentService, ClassService classService) {
        this.studentService = studentService;
        this.classService = classService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long classId,
                       @RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(required = false) Long editId,
                       @RequestParam(required = false) Boolean add,
                       Model model) {
        model.addAttribute("page", studentService.page(keyword, classId, pageNum, 8));
        model.addAttribute("keyword", keyword);
        model.addAttribute("classId", classId);
        model.addAttribute("classes", classService.listAll());
        model.addAttribute("showForm", editId != null || Boolean.TRUE.equals(add));
        model.addAttribute("form", editId != null ? studentService.getById(editId) : new Student());
        return "student/list";
    }

    @PostMapping("/save")
    public String save(Student student, RedirectAttributes attributes) {
        boolean isNew = student.getId() == null;
        try {
            studentService.save(student);
            attributes.addFlashAttribute("msg", isNew ? "新增学生成功" : "修改学生成功");
        } catch (BusinessException e) {
            attributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes attributes) {
        try {
            studentService.delete(id);
            attributes.addFlashAttribute("msg", "删除学生成功");
        } catch (Exception e) {
            attributes.addFlashAttribute("error", "删除失败：该学生存在关联数据");
        }
        return "redirect:/student";
    }

    @GetMapping("/export")
    public void export(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=students.csv");
        List<Student> students = studentService.page(null, null, 1, 10000).getList();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        StringBuilder sb = new StringBuilder();
        sb.append("\uFEFF学号,姓名,性别,出生日期,班级,专业,联系电话,邮箱,状态\n");
        for (Student s : students) {
            sb.append(csv(s.getStudentNo())).append(',')
                    .append(csv(s.getName())).append(',')
                    .append(csv(s.getGender())).append(',')
                    .append(s.getBirthday() == null ? "" : sdf.format(s.getBirthday())).append(',')
                    .append(csv(s.getClassName())).append(',')
                    .append(csv(s.getMajor())).append(',')
                    .append(csv(s.getPhone())).append(',')
                    .append(csv(s.getEmail())).append(',')
                    .append(s.getStatusName()).append('\n');
        }
        response.getWriter().write(sb.toString());
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}