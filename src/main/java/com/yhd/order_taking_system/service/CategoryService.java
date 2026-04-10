package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.CategoryRequest;
import com.yhd.order_taking_system.pojo.dto.UpdateCategoryRequest;
import com.yhd.order_taking_system.pojo.entity.Category;

import java.util.List;

public interface CategoryService {
    Result AddCategory(CategoryRequest categoryRequest);

    Result<List<Category>> getList();

    Result updateCategory(UpdateCategoryRequest request);

    Result deleteCategory(Long id);

    PageResult<Category> getPageList(int pageNum, int pageSize);
}
