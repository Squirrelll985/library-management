package com.example.library.mapper;

import com.example.library.entity.BorrowRecord;
import com.example.library.query.BorrowQuery;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface BorrowMapper {

    List<BorrowRecord> selectPage(@Param("q") BorrowQuery query);

    long countByQuery(@Param("q") BorrowQuery query);

    List<BorrowRecord> selectByUser(@Param("userId") Long userId);

    BorrowRecord selectById(Long id);

    int insert(BorrowRecord record);

    int markReturned(@Param("id") Long id,
                     @Param("returnTime") LocalDateTime returnTime,
                     @Param("fine") BigDecimal fine);

    int renew(@Param("id") Long id, @Param("dueTime") LocalDate dueTime);

    int countBorrowingByUser(Long userId);

    int countByBook(Long bookId);

    int countBorrowingByUserAndBook(@Param("userId") Long userId, @Param("bookId") Long bookId);

    long countBorrowing();

    long countOverdue();

    long countTodayBorrow();

    long countTodayReturn();

    List<BorrowRecord> selectRecent(@Param("limit") int limit);

    List<Map<String, Object>> topBooks(@Param("limit") int limit);
}
