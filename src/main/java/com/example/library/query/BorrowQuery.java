package com.example.library.query;

/**
 * 借阅记录查询条件。status 取值：1借阅中 2已归还 3已逾期。
 */
public class BorrowQuery {

    private String keyword;
    private Integer status;
    private int page = 1;
    private int size = 8;

    public int getOffset() {
        return (page - 1) * size;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword == null ? null : keyword.trim();
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = Math.max(page, 1);
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size <= 0 ? 8 : Math.min(size, 50);
    }
}
