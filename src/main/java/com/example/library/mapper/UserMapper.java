package com.example.library.mapper;

import com.example.library.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {

    User selectByUsername(String username);

    User selectById(Long id);

    List<User> selectReaders(@Param("keyword") String keyword);

    List<User> selectAllReaders();

    int insert(User user);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int countReaders();

    int countByUsername(String username);
}
