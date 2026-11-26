package com.example.library.mapper;

import com.example.library.entity.Category;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CategoryMapper {

    List<Category> selectAll();

    Category selectById(Long id);

    int insert(Category category);

    int update(Category category);

    int deleteById(Long id);

    int countBooks(Long categoryId);

    int countByName(@Param("name") String name, @Param("id") Long id);
}
