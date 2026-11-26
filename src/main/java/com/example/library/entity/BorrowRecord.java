package com.example.library.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * 借阅记录。
 */
public class BorrowRecord {

    public static final int STATUS_BORROWING = 1;
    public static final int STATUS_RETURNED = 2;

    private Long id;
    private Long userId;
    private Long bookId;
    private LocalDateTime borrowTime;
    private LocalDate dueTime;
    private LocalDateTime returnTime;
    private Integer status;
    private BigDecimal fine;

    /** 关联查询字段 */
    private String readerName;
    private String readerNo;
    private String bookTitle;
    private String isbn;
    private String categoryName;

    public boolean isOverdue() {
        return status != null && status == STATUS_BORROWING && dueTime != null && dueTime.isBefore(LocalDate.now());
    }

    /** 逾期天数，未逾期返回0 */
    public long getOverdueDays() {
        if (!isOverdue()) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueTime, LocalDate.now());
    }

    /** 预计罚款：逾期每天0.5元 */
    public BigDecimal getExpectFine() {
        return BigDecimal.valueOf(getOverdueDays()).multiply(new BigDecimal("0.5"));
    }

    public String getStatusText() {
        if (status != null && status == STATUS_RETURNED) {
            return "已归还";
        }
        return isOverdue() ? "已逾期" : "借阅中";
    }

    public String getBorrowTimeText() {
        return borrowTime == null ? "" : borrowTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public String getDueTimeText() {
        return dueTime == null ? "" : dueTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public String getReturnTimeText() {
        return returnTime == null ? "" : returnTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public LocalDateTime getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(LocalDateTime borrowTime) {
        this.borrowTime = borrowTime;
    }

    public LocalDate getDueTime() {
        return dueTime;
    }

    public void setDueTime(LocalDate dueTime) {
        this.dueTime = dueTime;
    }

    public LocalDateTime getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(LocalDateTime returnTime) {
        this.returnTime = returnTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public BigDecimal getFine() {
        return fine;
    }

    public void setFine(BigDecimal fine) {
        this.fine = fine;
    }

    public String getReaderName() {
        return readerName;
    }

    public void setReaderName(String readerName) {
        this.readerName = readerName;
    }

    public String getReaderNo() {
        return readerNo;
    }

    public void setReaderNo(String readerNo) {
        this.readerNo = readerNo;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}
