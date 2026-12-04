package com.example.sms.mapper;

import com.example.sms.common.StatItem;
import com.example.sms.entity.Student;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StudentMapper {

    List<Student> list(@Param("keyword") String keyword, @Param("classId") Long classId,
                       @Param("offset") int offset, @Param("size") int size);

    long count(@Param("keyword") String keyword, @Param("classId") Long classId);

    Student findById(@Param("id") Long id);

    Student findByStudentNo(@Param("studentNo") String studentNo);

    List<Student> listAll();

    int insert(Student student);

    int update(Student student);

    int deleteById(@Param("id") Long id);

    long countAll();

    long countByClassId(@Param("classId") Long classId);

    List<StatItem> countGroupByClass();
}