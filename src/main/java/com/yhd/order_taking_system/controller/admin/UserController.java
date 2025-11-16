package com.yhd.order_taking_system.controller.admin;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.UserRequest;
import com.yhd.order_taking_system.pojo.entity.User;
import com.yhd.order_taking_system.pojo.vo.UserVo;
import com.yhd.order_taking_system.service.UserService;
import com.yhd.order_taking_system.validation.UpdateGroup;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@Tag(name = "用户管理", description = "用户相关操作")
public class UserController {
    //规定管理员只能除了微信登录以外的字段进行修改和管理。
    @Autowired
    UserService userService;
    @Operation(summary = "添加用户", description = "添加用户信息")
    @PostMapping("/")
    public Result add(@RequestBody @Validated UserRequest userRequest){
        return userService.add(userRequest);
    }



    @Operation(summary = "更新用户信息", description = "根据ID更新用户信息")
    @PutMapping("/")
    public Result update(@RequestBody @Validated(UpdateGroup.class) UserRequest userRequest){
        return userService.update(userRequest);
    }

    @Operation(summary = "删除用户", description = "根据ID删除用户")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id){
        return userService.delete(id);
    }

    @GetMapping("/list")
    @Operation(summary = "获取用户列表", description = "按手机号和状态查询，支持分页")
    public PageResult<UserVo> getList(@RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "10") int pageSize,
                                      @RequestParam(required = false) String phone,
                                      @RequestParam(required = false) Integer status){
        return userService.getList(pageNum, pageSize, phone, status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取单个用户", description = "获取用户信息")
    public Result<UserVo> get(@PathVariable Long id){
        return userService.getOne(id);
    }

}
