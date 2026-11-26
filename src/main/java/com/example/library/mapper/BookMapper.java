package com.example.library.mapper;

import com.example.library.entity.Book;
import com.example.library.query.BookQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface BookMapper {

    List<Book> selectPage(@Param("q") BookQuery query);

    long countByQuery(@Param("q") BookQuery query);

    Book selectById(Long id);

    int insert(Book book);

    int update(Book book);

    int deleteById(Long id);

    int decreaseStock(@Param("id") Long id, @Param("num") int num);

    int increaseStock(@Param("id") Long id, @Param("num") int num);

    int countByIsbn(@Param("isbn") String isbn, @Param("id") Long id);

    long countTitles();

    long sumStock();

    List<Map<String, Object>> countGroupByCategory();

    List<Book> selectAvailable();
}
