package com.example.sms.mapper;

import com.example.sms.entity.SysLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface LogMapper {

    List<SysLog> list(@Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);

    long count(@Param("keyword") String keyword);

    int insert(SysLog log);

    int clear();
}