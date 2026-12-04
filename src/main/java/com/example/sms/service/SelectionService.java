package com.example.sms.service;

import com.example.sms.common.BusinessException;
import com.example.sms.common.PageResult;
import com.example.sms.entity.Course;
import com.example.sms.entity.CourseSelection;
import com.example.sms.mapper.CourseMapper;
import com.example.sms.mapper.ScoreMapper;
import com.example.sms.mapper.SelectionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SelectionService {

    private final SelectionMapper selectionMapper;
    private final CourseMapper courseMapper;
    private final ScoreMapper scoreMapper;

    public SelectionService(SelectionMapper selectionMapper, CourseMapper courseMapper, ScoreMapper scoreMapper) {
        this.selectionMapper = selectionMapper;
        this.courseMapper = courseMapper;
        this.scoreMapper = scoreMapper;
    }

    public PageResult<CourseSelection> page(Long studentId, Long courseId, String keyword, int pageNum, int pageSize) {
        int offset = PageResult.offset(pageNum, pageSize);
        List<CourseSelection> list = selectionMapper.list(studentId, courseId, keyword, offset, pageSize);
        long total = selectionMapper.count(studentId, courseId, keyword);
        return new PageResult<CourseSelection>(list, total, pageNum, pageSize);
    }

    public List<CourseSelection> listByStudent(Long studentId) {
        return selectionMapper.list(studentId, null, null, 0, 1000);
    }

    @Transactional
    public void select(Long studentId, Long courseId) {
        Course course = courseMapper.findById(courseId);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        if (selectionMapper.exists(studentId, courseId) > 0) {
            throw new BusinessException("已经选过该课程，不能重复选课");
        }
        int selected = selectionMapper.countByCourse(courseId);
        if (course.getCapacity() != null && selected >= course.getCapacity()) {
            throw new BusinessException("课程 " + course.getCourseName() + " 已满员");
        }
        CourseSelection selection = new CourseSelection();
        selection.setStudentId(studentId);
        selection.setCourseId(courseId);
        selectionMapper.insert(selection);
    }

    @Transactional
    public void drop(Long studentId, Long courseId) {
        if (scoreMapper.findByStudentAndCourse(studentId, courseId) != null) {
            throw new BusinessException("该课程已录入成绩，不能退课");
        }
        selectionMapper.deleteByStudentAndCourse(studentId, courseId);
    }

    public void deleteById(Long id) {
        selectionMapper.deleteById(id);
    }

    public long countAll() {
        return selectionMapper.countAll();
    }
}