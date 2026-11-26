package com.example.library.service;

import com.example.library.common.BusinessException;
import com.example.library.common.PageResult;
import com.example.library.entity.Book;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowMapper;
import com.example.library.query.BookQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 图书信息业务：检索、分页与入库维护。
 */
@Service
public class BookService {

    private final BookMapper bookMapper;
    private final BorrowMapper borrowMapper;

    public BookService(BookMapper bookMapper, BorrowMapper borrowMapper) {
        this.bookMapper = bookMapper;
        this.borrowMapper = borrowMapper;
    }

    public PageResult<Book> page(BookQuery query) {
        long total = bookMapper.countByQuery(query);
        List<Book> list = total == 0 ? List.of() : bookMapper.selectPage(query);
        return new PageResult<>(list, total, query.getPage(), query.getSize());
    }

    public Book getById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在或已下架");
        }
        return book;
    }

    public List<Book> listAvailable() {
        return bookMapper.selectAvailable();
    }

    public long countTitles() {
        return bookMapper.countTitles();
    }

    public long countStock() {
        return bookMapper.sumStock();
    }

    @Transactional
    public void create(Book book) {
        checkIsbn(book.getIsbn(), null);
        book.setIsbn(book.getIsbn().trim());
        book.setStatus(book.getStatus() == null ? 1 : book.getStatus());
        if (book.getPrice() == null) {
            book.setPrice(BigDecimal.ZERO);
        }
        // 新书入库时可借数量应等于馆藏总数，避免前后端传值不一致
        book.setStock(book.getTotal());
        bookMapper.insert(book);
    }

    @Transactional
    public void update(Book book) {
        Book old = getById(book.getId());
        checkIsbn(book.getIsbn(), book.getId());
        int borrowed = old.getTotal() - old.getStock();
        if (book.getTotal() < borrowed) {
            throw new BusinessException("馆藏总数不能小于当前已借出的 " + borrowed + " 册");
        }
        // 可借数量由馆藏总数和已借出数量推算，防止手工修改造成账实不符
        book.setStock(book.getTotal() - borrowed);
        book.setStatus(book.getStatus() == null ? old.getStatus() : book.getStatus());
        bookMapper.update(book);
    }

    @Transactional
    public void delete(Long id) {
        getById(id);
        if (borrowMapper.countByBook(id) > 0) {
            throw new BusinessException("该书存在借阅记录，不能删除，建议改为下架");
        }
        bookMapper.deleteById(id);
    }

    private void checkIsbn(String isbn, Long id) {
        if (!StringUtils.hasText(isbn)) {
            throw new BusinessException("ISBN不能为空");
        }
        if (bookMapper.countByIsbn(isbn.trim(), id) > 0) {
            throw new BusinessException("ISBN " + isbn.trim() + " 已存在，请核对后重试");
        }
    }
}
