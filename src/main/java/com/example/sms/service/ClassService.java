package com.example.sms.service;

import com.example.sms.common.BusinessException;
import com.example.sms.common.PageResult;
import com.example.sms.entity.Clazz;
import com.example.sms.mapper.ClassMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClassService {

    private final ClassMapper classMapper;

    public ClassService(ClassMapper classMapper) {
        this.classMapper = classMapper;
    }

    public PageResult<Clazz> page(String keyword, int pageNum, int pageSize) {
        int offset = PageResult.offset(pageNum, pageSize);
        List<Clazz> list = classMapper.list(keyword, offset, pageSize);
        long total = classMapper.count(keyword);
        return new PageResult<Clazz>(list, total, pageNum, pageSize);
    }

    public Clazz getById(Long id) {
        return classMapper.findById(id);
    }

    public List<Clazz> listAll() {
        return classMapper.listAll();
    }

    public void save(Clazz clazz) {
        if (clazz.getClassNo() == null || clazz.getClassNo().trim().length() == 0) {
            throw new BusinessException("班级编号不能为空");
        }
        if (clazz.getClassName() == null || clazz.getClassName().trim().length() == 0) {
            throw new BusinessException("班级名称不能为空");
        }
        try {
            if (clazz.getId() == null) {
                classMapper.insert(clazz);
            } else {
                classMapper.update(clazz);
            }
        } catch (DuplicateKeyException e) {
            throw new BusinessException("班级编号 " + clazz.getClassNo() + " 已存在");
        }
    }

    public void delete(Long id) {
        if (classMapper.findById(id) == null) {
            return;
        }
        classMapper.deleteById(id);
    }

    public long countAll() {
        return classMapper.countAll();
    }
}