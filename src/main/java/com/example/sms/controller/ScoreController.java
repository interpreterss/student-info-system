package com.example.sms.controller;

import com.example.sms.common.BusinessException;
import com.example.sms.entity.Course;
import com.example.sms.entity.Score;
import com.example.sms.service.CourseService;
import com.example.sms.service.ScoreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/score")
public class ScoreController {

    private final ScoreService scoreService;
    private final CourseService courseService;

    public ScoreController(ScoreService scoreService, CourseService courseService) {
        this.scoreService = scoreService;
        this.courseService = courseService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long courseId,
                       @RequestParam(defaultValue = "1") Integer pageNum,
                       Model model) {
        model.addAttribute("page", scoreService.page(keyword, courseId, pageNum, 10));
        model.addAttribute("keyword", keyword);
        model.addAttribute("courseId", courseId);
        model.addAttribute("courses", courseService.listAll());
        return "score/list";
    }

    @GetMapping("/input")
    public String input(@RequestParam(required = false) Long courseId, Model model) {
        model.addAttribute("courses", courseService.listAll());
        model.addAttribute("courseId", courseId);
        if (courseId != null) {
            Course course = courseService.getById(courseId);
            model.addAttribute("course", course);
            List<Score> scores = scoreService.buildInputList(courseId);
            model.addAttribute("scores", scores);
        }
        return "score/input";
    }

    @PostMapping("/save")
    public String save(@RequestParam Long courseId,
                       @RequestParam(required = false) Long[] studentIds,
                       @RequestParam(required = false) BigDecimal[] usualScores,
                       @RequestParam(required = false) BigDecimal[] examScores,
                       RedirectAttributes attributes) {
        try {
            scoreService.saveBatch(courseId, studentIds, usualScores, examScores);
            attributes.addFlashAttribute("msg", "成绩保存成功");
            return "redirect:/score/input?courseId=" + courseId;
        } catch (BusinessException e) {
            attributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/score/input?courseId=" + courseId;
        }
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, RedirectAttributes attributes) {
        scoreService.delete(id);
        attributes.addFlashAttribute("msg", "成绩记录已删除");
        return "redirect:/score";
    }
}