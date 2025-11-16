package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.dto.UpdateCategoryRequest;
import com.yhd.order_taking_system.pojo.entity.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {
    @Insert({
            "INSERT INTO category" +
            "(category_name, category_code, is_enabled, cover_image, description, create_time)"+
            "VALUES"+
            "(#{categoryName}, #{categoryCode},#{isEnabled}, #{coverImage}, #{description}, NOW())"
    })
    void AddCategory(Category category);

    @Select("select category.id from category where category_name=#{categoryName}")
    Long selectByCategoryName(String categoryName);

    @Select("select * from category")
    List<Category> getList();

    void updateCategory(UpdateCategoryRequest request);

    @Delete("delete from category where id = #{id}")
    void deleteCategory(Long id);
}
