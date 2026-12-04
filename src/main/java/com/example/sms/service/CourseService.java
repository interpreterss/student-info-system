package com.example.sms.service;

import com.example.sms.common.BusinessException;
import com.example.sms.common.PageResult;
import com.example.sms.entity.Course;
import com.example.sms.mapper.CourseMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CourseService {

    private final CourseMapper courseMapper;

    public CourseService(CourseMapper courseMapper) {
        this.courseMapper = courseMapper;
    }

    public PageResult<Course> page(String keyword, Long teacherId, String semester, int pageNum, int pageSize) {
        int offset = PageResult.offset(pageNum, pageSize);
        List<Course> list = courseMapper.list(keyword, teacherId, semester, offset, pageSize);
        long total = courseMapper.count(keyword, teacherId, semester);
        return new PageResult<Course>(list, total, pageNum, pageSize);
    }

    public Course getById(Long id) {
        return courseMapper.findById(id);
    }

    public List<Course> listAll() {
        return courseMapper.listAll();
    }

    public List<Course> listSelectable(Long studentId, String keyword) {
        return courseMapper.listSelectable(studentId, keyword);
    }

    public void save(Course course) {
        if (course.getCourseNo() == null || course.getCourseNo().trim().length() == 0) {
            throw new BusinessException("课程编号不能为空");
        }
        if (course.getCourseName() == null || course.getCourseName().trim().length() == 0) {
            throw new BusinessException("课程名称不能为空");
        }
        if (course.getCredit() == null) {
            course.setCredit(new BigDecimal("2.0"));
        }
        if (course.getCapacity() == null || course.getCapacity() <= 0) {
            course.setCapacity(60);
        }
        try {
            if (course.getId() == null) {
                courseMapper.insert(course);
            } else {
                courseMapper.update(course);
            }
        } catch (DuplicateKeyException e) {
            throw new BusinessException("课程编号 " + course.getCourseNo() + " 已存在");
        }
    }

    public void delete(Long id) {
        courseMapper.deleteById(id);
    }

    public long countAll() {
        return courseMapper.countAll();
    }
}