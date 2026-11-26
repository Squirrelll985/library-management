package com.example.library.service;

import com.example.library.common.BusinessException;
import com.example.library.common.PageResult;
import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.User;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowMapper;
import com.example.library.mapper.UserMapper;
import com.example.library.query.BorrowQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/**
 * 借阅业务：借书、还书、续借以及借阅统计。
 */
@Service
public class BorrowService {

    /** 单册图书借阅期限（天） */
    public static final int LOAN_DAYS = 30;
    /** 续借延长天数 */
    public static final int RENEW_DAYS = 15;
    /** 每位读者可同时借阅的册数 */
    public static final int MAX_BORROW = 5;
    /** 逾期每天罚款金额 */
    public static final BigDecimal FINE_PER_DAY = new BigDecimal("0.5");

    private final BorrowMapper borrowMapper;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;

    public BorrowService(BorrowMapper borrowMapper, BookMapper bookMapper, UserMapper userMapper) {
        this.borrowMapper = borrowMapper;
        this.bookMapper = bookMapper;
        this.userMapper = userMapper;
    }

    public PageResult<BorrowRecord> page(BorrowQuery query) {
        long total = borrowMapper.countByQuery(query);
        List<BorrowRecord> list = total == 0 ? List.of() : borrowMapper.selectPage(query);
        return new PageResult<>(list, total, query.getPage(), query.getSize());
    }

    public List<BorrowRecord> listByUser(Long userId) {
        return borrowMapper.selectByUser(userId);
    }

    /**
     * 借书：校验读者状态、借阅上限、重复借阅与库存，扣减库存并生成记录。
     */
    @Transactional
    public void borrow(Long userId, Long bookId) {
        if (userId == null || bookId == null) {
            throw new BusinessException("请选择读者和图书");
        }
        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("读者账号不存在或已停用");
        }
        Book book = bookMapper.selectById(bookId);
        if (book == null || book.getStatus() == null || book.getStatus() != 1) {
            throw new BusinessException("图书不存在或已下架");
        }
        if (book.getStock() <= 0) {
            throw new BusinessException("《" + book.getTitle() + "》已全部借出，请稍后再试");
        }
        if (borrowMapper.countBorrowingByUser(userId) >= MAX_BORROW) {
            throw new BusinessException("每位读者最多同时借阅 " + MAX_BORROW + " 册，请先归还部分图书");
        }
        if (borrowMapper.countBorrowingByUserAndBook(userId, bookId) > 0) {
            throw new BusinessException("该读者已借阅此书且尚未归还");
        }
        int rows = bookMapper.decreaseStock(bookId, 1);
        if (rows == 0) {
            throw new BusinessException("库存不足，借阅失败");
        }
        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowTime(LocalDateTime.now());
        record.setDueTime(LocalDate.now().plusDays(LOAN_DAYS));
        borrowMapper.insert(record);
    }

    /**
     * 还书：计算逾期天数与罚款，更新记录并回补库存。
     */
    @Transactional
    public void returnBook(Long recordId) {
        BorrowRecord record = getRecord(recordId);
        if (record.getStatus() != BorrowRecord.STATUS_BORROWING) {
            throw new BusinessException("该借阅记录已归还，无需重复操作");
        }
        LocalDate today = LocalDate.now();
        long overdueDays = record.getDueTime().isBefore(today)
                ? ChronoUnit.DAYS.between(record.getDueTime(), today) : 0;
        BigDecimal fine = FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays));
        int rows = borrowMapper.markReturned(recordId, LocalDateTime.now(), fine);
        if (rows == 0) {
            throw new BusinessException("归还失败，记录状态已发生变化");
        }
        bookMapper.increaseStock(record.getBookId(), 1);
    }

    /**
     * 续借：仅允许未逾期且尚未续借过的记录延长一次借期。
     */
    @Transactional
    public void renew(Long recordId, Long userId) {
        BorrowRecord record = getRecord(recordId);
        if (record.getStatus() != BorrowRecord.STATUS_BORROWING) {
            throw new BusinessException("已归还的图书不能续借");
        }
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("只能续借本人借阅的图书");
        }
        if (record.getDueTime().isBefore(LocalDate.now())) {
            throw new BusinessException("图书已逾期，请先归还并缴纳罚款");
        }
        long days = ChronoUnit.DAYS.between(record.getBorrowTime().toLocalDate(), record.getDueTime());
        if (days > LOAN_DAYS) {
            throw new BusinessException("每册图书只能续借一次");
        }
        borrowMapper.renew(recordId, record.getDueTime().plusDays(RENEW_DAYS));
    }

    public List<BorrowRecord> recent(int limit) {
        return borrowMapper.selectRecent(limit);
    }

    public List<Map<String, Object>> topBooks(int limit) {
        return borrowMapper.topBooks(limit);
    }

    private BorrowRecord getRecord(Long id) {
        BorrowRecord record = borrowMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        return record;
    }
}
