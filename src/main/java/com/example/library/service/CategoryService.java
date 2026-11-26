package com.example.library.service;

import com.example.library.common.BusinessException;
import com.example.library.entity.Category;
import com.example.library.mapper.CategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 图书分类业务。
 */
@Service
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    public List<Category> listAll() {
        return categoryMapper.selectAll();
    }

    public Category getById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在或已被删除");
        }
        return category;
    }

    @Transactional
    public void save(Category category) {
        if (!StringUtils.hasText(category.getName())) {
            throw new BusinessException("分类名称不能为空");
        }
        category.setName(category.getName().trim());
        if (category.getSort() == null) {
            category.setSort(0);
        }
        Long id = category.getId();
        if (categoryMapper.countByName(category.getName(), id) > 0) {
            throw new BusinessException("分类名称已存在");
        }
        if (id == null) {
            categoryMapper.insert(category);
        } else {
            getById(id);
            categoryMapper.update(category);
        }
    }

    @Transactional
    public void delete(Long id) {
        getById(id);
        int count = categoryMapper.countBooks(id);
        if (count > 0) {
            throw new BusinessException("该分类下还有 " + count + " 种图书，请先调整图书分类");
        }
        categoryMapper.deleteById(id);
    }
}
