package com.example.sms.mapper;

import com.example.sms.entity.Clazz;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ClassMapper {

    List<Clazz> list(@Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);

    long count(@Param("keyword") String keyword);

    Clazz findById(@Param("id") Long id);

    List<Clazz> listAll();

    int insert(Clazz clazz);

    int update(Clazz clazz);

    int deleteById(@Param("id") Long id);

    long countAll();
}