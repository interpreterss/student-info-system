package com.example.sms.service;

import com.example.sms.common.BusinessException;
import com.example.sms.common.PageResult;
import com.example.sms.entity.Student;
import com.example.sms.mapper.StudentMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentMapper studentMapper;

    public StudentService(StudentMapper studentMapper) {
        this.studentMapper = studentMapper;
    }

    public PageResult<Student> page(String keyword, Long classId, int pageNum, int pageSize) {
        int offset = PageResult.offset(pageNum, pageSize);
        List<Student> list = studentMapper.list(keyword, classId, offset, pageSize);
        long total = studentMapper.count(keyword, classId);
        return new PageResult<Student>(list, total, pageNum, pageSize);
    }

    public Student getById(Long id) {
        return studentMapper.findById(id);
    }

    public List<Student> listAll() {
        return studentMapper.listAll();
    }

    public void save(Student student) {
        if (student.getStudentNo() == null || student.getStudentNo().trim().length() == 0) {
            throw new BusinessException("学号不能为空");
        }
        if (student.getName() == null || student.getName().trim().length() == 0) {
            throw new BusinessException("姓名不能为空");
        }
        if (student.getStatus() == null) {
            student.setStatus(1);
        }
        try {
            if (student.getId() == null) {
                if (studentMapper.findByStudentNo(student.getStudentNo()) != null) {
                    throw new BusinessException("学号 " + student.getStudentNo() + " 已存在");
                }
                studentMapper.insert(student);
            } else {
                studentMapper.update(student);
            }
        } catch (DuplicateKeyException e) {
            throw new BusinessException("学号 " + student.getStudentNo() + " 已存在");
        }
    }

    public void delete(Long id) {
        studentMapper.deleteById(id);
    }

    public long countAll() {
        return studentMapper.countAll();
    }

    public long countByClassId(Long classId) {
        return studentMapper.countByClassId(classId);
    }
}