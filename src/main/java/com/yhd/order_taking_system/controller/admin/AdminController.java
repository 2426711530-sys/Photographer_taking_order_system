package com.yhd.order_taking_system.controller.admin;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.SysAdminRequest;
import com.yhd.order_taking_system.pojo.entity.SysAdmin;
import com.yhd.order_taking_system.pojo.vo.SysAdminVO;
import com.yhd.order_taking_system.service.AdminService;
import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/manage")
@Tag(name = "管理员管理", description = "管理员管理相关操作")
public class AdminController {

    @Autowired
    private AdminService adminService;

    /**
     * 创建管理员（仅超级管理员和普通管理员可以创建）
     */
    @PostMapping("/create")
    @Operation(summary = "创建管理员", description = "超级管理员可以创建普通管理员和内容审核员，普通管理员只能创建内容审核员")
    public Result createAdmin(@RequestBody @Validated SysAdminRequest adminRequest) {
        Long currentUserId = UserContext.getUserId();
        Integer currentRoleType = adminService.getRoleTypeById(currentUserId);

        // 权限检查
        if (currentRoleType == 3) {
            return Result.error(403, "内容审核员无权限创建管理员");
        }

        if (currentRoleType == 2 && adminRequest.getRoleType() != 3) {
            return Result.error(403, "普通管理员只能创建内容审核员");
        }

        try {
            adminService.createAdmin(adminRequest, currentUserId);
            return Result.success("管理员创建成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 获取管理员列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取管理员列表", description = "分页获取管理员列表")
    public Result<PageResult<SysAdminVO>> getAdminList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "角色类型") @RequestParam(required = false) Integer roleType,
            @Parameter(description = "启用状态") @RequestParam(required = false) Integer isEnabled) {

        Long currentUserId = UserContext.getUserId();
        Integer currentRoleType = adminService.getRoleTypeById(currentUserId);

        // 权限检查
        if (currentRoleType == 3) {
            return Result.error(403, "内容审核员无权限查看管理员列表");
        }

        PageResult<SysAdminVO> result = adminService.getAdminList(pageNum, pageSize, username, roleType, isEnabled);
        return Result.success(result);
    }

    /**
     * 禁用/启用管理员
     */
    @PutMapping("/status/{id}")
    @Operation(summary = "修改管理员状态", description = "禁用或启用管理员")
    public Result updateAdminStatus(
            @Parameter(description = "管理员ID") @PathVariable Long id,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam Integer status) {

        Long currentUserId = UserContext.getUserId();
        Integer currentRoleType = adminService.getRoleTypeById(currentUserId);

        // 权限检查
        if (currentRoleType == 3) {
            return Result.error(403, "内容审核员无权限修改管理员状态");
        }

        // 不能修改自己的状态
        if (id.equals(currentUserId)) {
            return Result.error(400, "不能修改自己的状态");
        }

        // 检查目标用户的角色类型
        Integer targetRoleType = adminService.getRoleTypeById(id);
        if (targetRoleType == null) {
            return Result.error(404, "管理员不存在");
        }

        // 权限检查：普通管理员只能操作内容审核员
        if (currentRoleType == 2 && targetRoleType != 3) {
            return Result.error(403, "普通管理员只能操作内容审核员");
        }

        try {
            adminService.updateAdminStatus(id, status);
            return Result.success("状态更新成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 获取当前登录管理员信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取当前管理员信息", description = "获取当前登录管理员的详细信息")
    public Result<SysAdminVO> getCurrentAdminInfo() {
        Long currentUserId = UserContext.getUserId();
        SysAdminVO adminInfo = adminService.getAdminInfoById(currentUserId);
        return Result.success(adminInfo);
    }

    /**
     * 删除管理员（仅超级管理员可以操作）
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除管理员", description = "仅超级管理员可以删除管理员")
    public Result deleteAdmin(@Parameter(description = "管理员ID") @PathVariable Long id) {
        Long currentUserId = UserContext.getUserId();
        Integer currentRoleType = adminService.getRoleTypeById(currentUserId);

        // 权限检查
        if (currentRoleType != 1) {
            return Result.error(403, "仅超级管理员可以删除管理员");
        }

        // 不能删除自己
        if (id.equals(currentUserId)) {
            return Result.error(400, "不能删除自己");
        }

        try {
            adminService.deleteAdmin(id);
            return Result.success("管理员删除成功");
        } catch (Exception e) {
            return Result.error(500, e.getMessage());
        }
    }
}
