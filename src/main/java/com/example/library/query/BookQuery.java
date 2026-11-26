package com.example.library.query;

/**
 * 图书查询条件，同时承载分页参数。
 */
public class BookQuery {

    private String keyword;
    private Long categoryId;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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
