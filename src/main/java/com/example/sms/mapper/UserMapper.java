package com.example.sms.mapper;

import com.example.sms.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {

    User findByUsername(@Param("username") String username);

    List<User> list(@Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);

    long count(@Param("keyword") String keyword);

    int insert(User user);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}