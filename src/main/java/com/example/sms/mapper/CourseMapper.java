package com.example.sms.mapper;

import com.example.sms.entity.Course;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CourseMapper {

    List<Course> list(@Param("keyword") String keyword, @Param("teacherId") Long teacherId,
                      @Param("semester") String semester, @Param("offset") int offset, @Param("size") int size);

    long count(@Param("keyword") String keyword, @Param("teacherId") Long teacherId, @Param("semester") String semester);

    Course findById(@Param("id") Long id);

    List<Course> listAll();

    List<Course> listSelectable(@Param("studentId") Long studentId, @Param("keyword") String keyword);

    int insert(Course course);

    int update(Course course);

    int deleteById(@Param("id") Long id);

    long countAll();
}