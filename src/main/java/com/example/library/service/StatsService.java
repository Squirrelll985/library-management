package com.example.library.service;

import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowMapper;
import com.example.library.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作台统计，负责把首页需要的各项指标汇总到一个 Map 中。
 */
@Service
public class StatsService {

    private final BookMapper bookMapper;
    private final BorrowMapper borrowMapper;
    private final UserMapper userMapper;

    public StatsService(BookMapper bookMapper, BorrowMapper borrowMapper, UserMapper userMapper) {
        this.bookMapper = bookMapper;
        this.borrowMapper = borrowMapper;
        this.userMapper = userMapper;
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("titles", bookMapper.countTitles());
        data.put("stock", bookMapper.sumStock());
        data.put("readers", userMapper.countReaders());
        data.put("borrowing", borrowMapper.countBorrowing());
        data.put("overdue", borrowMapper.countOverdue());
        data.put("todayBorrow", borrowMapper.countTodayBorrow());
        data.put("todayReturn", borrowMapper.countTodayReturn());
        data.put("categoryStats", withPercent(bookMapper.countGroupByCategory()));
        data.put("recent", borrowMapper.selectRecent(6));
        data.put("topBooks", borrowMapper.topBooks(5));
        return data;
    }

    /**
     * 把各分类的馆藏册数换算成进度条百分比，避免在页面上直接做除法。
     */
    private List<Map<String, Object>> withPercent(List<Map<String, Object>> rows) {
        long max = 0;
        for (Map<String, Object> row : rows) {
            long value = ((Number) row.get("totalCount")).longValue();
            max = Math.max(max, value);
        }
        for (Map<String, Object> row : rows) {
            long value = ((Number) row.get("totalCount")).longValue();
            int percent = max == 0 ? 0 : (int) Math.round(value * 100.0 / max);
            row.put("percent", Math.max(percent, 4));
        }
        return rows;
    }
}
