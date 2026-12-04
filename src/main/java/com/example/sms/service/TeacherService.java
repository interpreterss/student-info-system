package com.example.sms.service;

import com.example.sms.common.BusinessException;
import com.example.sms.common.PageResult;
import com.example.sms.entity.Teacher;
import com.example.sms.mapper.TeacherMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeacherService {

    private final TeacherMapper teacherMapper;

    public TeacherService(TeacherMapper teacherMapper) {
        this.teacherMapper = teacherMapper;
    }

    public PageResult<Teacher> page(String keyword, int pageNum, int pageSize) {
        int offset = PageResult.offset(pageNum, pageSize);
        List<Teacher> list = teacherMapper.list(keyword, offset, pageSize);
        long total = teacherMapper.count(keyword);
        return new PageResult<Teacher>(list, total, pageNum, pageSize);
    }

    public Teacher getById(Long id) {
        return teacherMapper.findById(id);
    }

    public List<Teacher> listAll() {
        return teacherMapper.listAll();
    }

    public void save(Teacher teacher) {
        if (teacher.getTeacherNo() == null || teacher.getTeacherNo().trim().length() == 0) {
            throw new BusinessException("工号不能为空");
        }
        if (teacher.getName() == null || teacher.getName().trim().length() == 0) {
            throw new BusinessException("姓名不能为空");
        }
        try {
            if (teacher.getId() == null) {
                teacherMapper.insert(teacher);
            } else {
                teacherMapper.update(teacher);
            }
        } catch (DuplicateKeyException e) {
            throw new BusinessException("工号 " + teacher.getTeacherNo() + " 已存在");
        }
    }

    public void delete(Long id) {
        teacherMapper.deleteById(id);
    }

    public long countAll() {
        return teacherMapper.countAll();
    }
}