package com.yhd.order_taking_system.service.impl;

import com.github.pagehelper.PageHelper;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.CategoryRequest;
import com.yhd.order_taking_system.pojo.dto.UpdateCategoryRequest;
import com.yhd.order_taking_system.pojo.entity.Category;
import com.yhd.order_taking_system.mapper.CategoryMapper;
import com.yhd.order_taking_system.mapper.SysAdminMapper;
import com.yhd.order_taking_system.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    CategoryMapper categoryMapper;
    @Autowired
    private SysAdminMapper sysAdminMapper;

    @Override
    public Result AddCategory(CategoryRequest categoryRequest) {
        if(categoryMapper.selectByCategoryName(categoryRequest.getCategoryName())!=null)//根据categoryname查询是否已经存在
        {
            return Result.error(400, "该分类已存在");
        }
        //添加分类
        Category category = new Category();
        //处理图片上传的url地址问题
        //todo
        BeanUtils.copyProperties(categoryRequest,category);
        category.setIsEnabled(0);//默认禁用
        categoryMapper.AddCategory(category);
        return Result.success("添加成功");
    }
    @Override
    public Result<List<Category>> getList() {
        List<Category> list = categoryMapper.getList();
        return Result.success(list);
    }

    @Override
    public Result updateCategory(UpdateCategoryRequest request) {
        categoryMapper.updateCategory(request);
        return Result.success("更新成功");
    }

    @Override
    public Result deleteCategory(Long id) {
        categoryMapper.deleteCategory(id);
        return Result.success("删除成功");
    }

    @Override
    public PageResult<Category> getPageList(int pageNum, int pageSize) {
        PageHelper.startPage(pageNum,pageSize);//开启分页下面的代码自动进行分页
        List<Category> categoryList = categoryMapper.getList();
        return PageResult.build(pageNum,pageSize,categoryList.size(),categoryList);
    }
}
