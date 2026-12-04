package com.example.sms.controller;

import com.example.sms.common.BusinessException;
import com.example.sms.entity.Course;
import com.example.sms.entity.CourseSelection;
import com.example.sms.entity.Score;
import com.example.sms.entity.User;
import com.example.sms.service.CourseService;
import com.example.sms.service.ScoreService;
import com.example.sms.service.SelectionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Controller
@RequestMapping("/my")
public class MyController {

    private final SelectionService selectionService;
    private final CourseService courseService;
    private final ScoreService scoreService;

    public MyController(SelectionService selectionService, CourseService courseService, ScoreService scoreService) {
        this.selectionService = selectionService;
        this.courseService = courseService;
        this.scoreService = scoreService;
    }

    private Long currentStudentId(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null || user.getRefId() == null) {
            throw new BusinessException("当前账号未绑定学生信息");
        }
        return user.getRefId();
    }

    @GetMapping("/courses")
    public String courses(@RequestParam(required = false) String keyword, HttpSession session, Model model) {
        Long studentId = currentStudentId(session);
        List<CourseSelection> myList = selectionService.listByStudent(studentId);
        List<Course> selectable = courseService.listSelectable(studentId, keyword);
        BigDecimal credit = BigDecimal.ZERO;
        for (CourseSelection selection : myList) {
            if (selection.getCredit() != null) {
                credit = credit.add(selection.getCredit());
            }
        }
        model.addAttribute("myList", myList);
        model.addAttribute("selectable", selectable);
        model.addAttribute("keyword", keyword);
        model.addAttribute("totalCredit", credit);
        return "my/courses";
    }

    @PostMapping("/select")
    public String select(@RequestParam Long courseId, HttpSession session, RedirectAttributes attributes) {
        try {
            selectionService.select(currentStudentId(session), courseId);
            attributes.addFlashAttribute("msg", "选课成功");
        } catch (BusinessException e) {
            attributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/my/courses";
    }

    @PostMapping("/drop")
    public String drop(@RequestParam Long courseId, HttpSession session, RedirectAttributes attributes) {
        try {
            selectionService.drop(currentStudentId(session), courseId);
            attributes.addFlashAttribute("msg", "退课成功");
        } catch (BusinessException e) {
            attributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/my/courses";
    }

    @GetMapping("/scores")
    public String scores(HttpSession session, Model model) {
        Long studentId = currentStudentId(session);
        List<Score> scores = scoreService.listByStudent(studentId);
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal credit = BigDecimal.ZERO;
        BigDecimal passedCredit = BigDecimal.ZERO;
        BigDecimal pointSum = BigDecimal.ZERO;
        for (Score score : scores) {
            sum = sum.add(score.getTotalScore());
            if (score.getCredit() != null) {
                credit = credit.add(score.getCredit());
                if (score.isPassed()) {
                    passedCredit = passedCredit.add(score.getCredit());
                }
                pointSum = pointSum.add(score.getCredit().multiply(new BigDecimal(String.valueOf(gradePoint(score)))));
            }
        }
        BigDecimal avg = scores.isEmpty() ? BigDecimal.ZERO
                : sum.divide(new BigDecimal(scores.size()), 1, RoundingMode.HALF_UP);
        BigDecimal gpa = credit.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : pointSum.divide(credit, 2, RoundingMode.HALF_UP);
        model.addAttribute("scores", scores);
        model.addAttribute("avgScore", avg);
        model.addAttribute("totalCredit", credit);
        model.addAttribute("passedCredit", passedCredit);
        model.addAttribute("gpa", gpa);
        return "my/scores";
    }

    private double gradePoint(Score score) {
        double v = score.getTotalScore() == null ? 0 : score.getTotalScore().doubleValue();
        if (v >= 90) {
            return 4.0;
        }
        if (v >= 85) {
            return 3.7;
        }
        if (v >= 82) {
            return 3.3;
        }
        if (v >= 78) {
            return 3.0;
        }
        if (v >= 75) {
            return 2.7;
        }
        if (v >= 72) {
            return 2.3;
        }
        if (v >= 68) {
            return 2.0;
        }
        if (v >= 64) {
            return 1.5;
        }
        if (v >= 60) {
            return 1.0;
        }
        return 0;
    }
}