package com.example.sms.controller;

import com.example.sms.entity.CourseSelection;
import com.example.sms.entity.Score;
import com.example.sms.entity.User;
import com.example.sms.service.ScoreService;
import com.example.sms.service.SelectionService;
import com.example.sms.service.StatService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Controller
public class IndexController {

    private final StatService statService;
    private final ScoreService scoreService;
    private final SelectionService selectionService;

    public IndexController(StatService statService, ScoreService scoreService, SelectionService selectionService) {
        this.statService = statService;
        this.scoreService = scoreService;
        this.selectionService = selectionService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/index";
    }

    @GetMapping("/index")
    public String index(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }
        if ("STUDENT".equals(user.getRole()) && user.getRefId() != null) {
            List<Score> scores = scoreService.listByStudent(user.getRefId());
            List<CourseSelection> selections = selectionService.listByStudent(user.getRefId());
            BigDecimal sum = BigDecimal.ZERO;
            BigDecimal credit = BigDecimal.ZERO;
            int passed = 0;
            for (Score score : scores) {
                sum = sum.add(score.getTotalScore());
                if (score.getCredit() != null) {
                    credit = credit.add(score.getCredit());
                }
                if (score.isPassed()) {
                    passed++;
                }
            }
            BigDecimal avg = scores.isEmpty() ? BigDecimal.ZERO
                    : sum.divide(new BigDecimal(scores.size()), 1, RoundingMode.HALF_UP);
            model.addAttribute("myScores", scores);
            model.addAttribute("mySelections", selections);
            model.addAttribute("avgScore", avg);
            model.addAttribute("totalCredit", credit);
            model.addAttribute("passedCount", passed);
            return "index_student";
        }
        model.addAttribute("studentCount", statService.studentCount());
        model.addAttribute("teacherCount", statService.teacherCount());
        model.addAttribute("classCount", statService.classCount());
        model.addAttribute("courseCount", statService.courseCount());
        model.addAttribute("selectionCount", statService.selectionCount());
        model.addAttribute("scoreCount", statService.scoreCount());
        java.util.List<com.example.sms.common.StatItem> classDist = statService.classDistribution();
        java.util.List<com.example.sms.common.StatItem> scoreDist = statService.scoreDistribution();
        model.addAttribute("classDist", classDist);
        model.addAttribute("scoreDist", scoreDist);
        model.addAttribute("courseAvg", statService.courseAverage());
        model.addAttribute("classMax", maxValue(classDist));
        model.addAttribute("scoreMax", maxValue(scoreDist));
        model.addAttribute("avgScore", scoreService.avgScore());
        model.addAttribute("passRate", scoreService.passRate());
        return "index";
    }

    private long maxValue(List<com.example.sms.common.StatItem> items) {
        long max = 0;
        for (com.example.sms.common.StatItem item : items) {
            if (item.getValue() != null && item.getValue().longValue() > max) {
                max = item.getValue().longValue();
            }
        }
        return max;
    }
}