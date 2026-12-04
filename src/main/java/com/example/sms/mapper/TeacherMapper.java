package com.example.sms.mapper;

import com.example.sms.entity.Teacher;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TeacherMapper {

    List<Teacher> list(@Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);

    long count(@Param("keyword") String keyword);

    Teacher findById(@Param("id") Long id);

    List<Teacher> listAll();

    int insert(Teacher teacher);

    int update(Teacher teacher);

    int deleteById(@Param("id") Long id);

    long countAll();
}