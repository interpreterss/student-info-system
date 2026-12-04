package com.example.sms.mapper;

import com.example.sms.common.StatItem;
import com.example.sms.entity.Score;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ScoreMapper {

    List<Score> list(@Param("keyword") String keyword, @Param("courseId") Long courseId,
                     @Param("offset") int offset, @Param("size") int size);

    long count(@Param("keyword") String keyword, @Param("courseId") Long courseId);

    Score findByStudentAndCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    List<Score> listByStudent(@Param("studentId") Long studentId);

    int insert(Score score);

    int update(Score score);

    int deleteById(@Param("id") Long id);

    long countAll();

    List<StatItem> distribution();

    List<StatItem> avgByCourse();

    Double passRate();

    Double avgScore();
}