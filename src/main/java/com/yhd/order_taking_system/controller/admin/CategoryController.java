package com.yhd.order_taking_system.controller.admin;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.CategoryRequest;
import com.yhd.order_taking_system.pojo.dto.UpdateCategoryRequest;
import com.yhd.order_taking_system.pojo.entity.Category;
import com.yhd.order_taking_system.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Slf4j
@RestController
@RequestMapping("/category")
@Tag(name = "分类管理", description = "分类相关操作")
public class CategoryController {
    @Autowired
    CategoryService categoryService;

    @Operation(summary = "添加分类", description = "添加分类")
    @PostMapping("/")
    public Result AddCategory(@RequestBody @Validated CategoryRequest categoryRequest) {
        return categoryService.AddCategory(categoryRequest);
    }

    @Operation(summary = "获取分类列表", description = "获取分类列表")
    @GetMapping("/")
    public Result<List<Category>> getList() {
        return categoryService.getList();
    }

    @Operation(summary = "更新分类", description = "根据ID更新分类信息")
    @PutMapping("/")
    public Result updateCategory(@RequestBody @Validated UpdateCategoryRequest request) {
        return categoryService.updateCategory(request);
    }

    @Operation(summary = "删除分类", description = "根据ID删除分类")
    @DeleteMapping("/{id}")
    public Result deleteCategory(@PathVariable Long id) {
        return categoryService.deleteCategory(id);
    }

    @Operation(summary = "获取分页列表", description = "获取分页列表")
    @GetMapping("/page")
    public PageResult<Category> getList(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize) {
        return categoryService.getPageList(pageNum, pageSize);
    }

}
