package com.example.sms.service;

import com.example.sms.common.StatItem;
import com.example.sms.mapper.ScoreMapper;
import com.example.sms.mapper.StudentMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatService {

    private final StudentMapper studentMapper;
    private final ScoreMapper scoreMapper;
    private final ClassService classService;
    private final TeacherService teacherService;
    private final CourseService courseService;
    private final SelectionService selectionService;

    public StatService(StudentMapper studentMapper, ScoreMapper scoreMapper, ClassService classService,
                       TeacherService teacherService, CourseService courseService, SelectionService selectionService) {
        this.studentMapper = studentMapper;
        this.scoreMapper = scoreMapper;
        this.classService = classService;
        this.teacherService = teacherService;
        this.courseService = courseService;
        this.selectionService = selectionService;
    }

    public long studentCount() {
        return studentMapper.countAll();
    }

    public long teacherCount() {
        return teacherService.countAll();
    }

    public long classCount() {
        return classService.countAll();
    }

    public long courseCount() {
        return courseService.countAll();
    }

    public long selectionCount() {
        return selectionService.countAll();
    }

    public long scoreCount() {
        return scoreMapper.countAll();
    }

    public List<StatItem> classDistribution() {
        return studentMapper.countGroupByClass();
    }

    public List<StatItem> scoreDistribution() {
        return scoreMapper.distribution();
    }

    public List<StatItem> courseAverage() {
        return scoreMapper.avgByCourse();
    }
}