package com.example.sms.mapper;

import com.example.sms.entity.CourseSelection;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SelectionMapper {

    List<CourseSelection> list(@Param("studentId") Long studentId, @Param("courseId") Long courseId,
                               @Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);

    long count(@Param("studentId") Long studentId, @Param("courseId") Long courseId, @Param("keyword") String keyword);

    List<CourseSelection> listByCourse(@Param("courseId") Long courseId);

    int insert(CourseSelection selection);

    int deleteById(@Param("id") Long id);

    int deleteByStudentAndCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    int exists(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    int countByCourse(@Param("courseId") Long courseId);

    long countAll();
}