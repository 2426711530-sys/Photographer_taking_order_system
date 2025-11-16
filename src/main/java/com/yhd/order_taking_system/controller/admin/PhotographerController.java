package com.yhd.order_taking_system.controller.admin;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.PhotographerMapper;
import com.yhd.order_taking_system.pojo.dto.PhotographerRequest;
import com.yhd.order_taking_system.pojo.entity.Photographer;
import com.yhd.order_taking_system.service.PhotographerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Tag(name = "摄影师管理")
@RestController
@RequestMapping("/photographer")
public class PhotographerController {
    @Autowired
    PhotographerMapper photographerMapper;

    @Autowired
    private PhotographerService photographerService;
//我现在在后台端新增了一个摄影师记录了电话，怎么将摄影师的数据和user表进行绑定？现在用户注册了小程序新增了user的数据
    @Operation(summary = "添加摄影师", description = "添加摄影师信息")
    @PostMapping("/add")
    public Result addPhotographer(@RequestBody @Validated PhotographerRequest request) {
        Photographer photographer = new Photographer();
        BeanUtils.copyProperties(request, photographer);
        photographer.setCertificationStatus((byte) 0);
        return photographerService.addPhotographer(photographer);
    }

    @Operation(summary = "更新摄影师信息", description = "根据ID更新摄影师信息")
    @PutMapping("/{id}")
    public Result<Void> updatePhotographer(@PathVariable Long id,
                                            @RequestBody PhotographerRequest request) {
        Optional<Photographer> existing = photographerMapper.findById(id);
        if (existing.isEmpty()) {
            return Result.error(404, "摄影师不存在");
        }
        Photographer updated = existing.get();
        BeanUtils.copyProperties(updated, request);
        photographerService.updatePhotographer(updated);
        return Result.success();
    }

    @Operation(summary = "删除摄影师", description = "根据ID删除摄影师")
    @DeleteMapping("/{id}")
    public Result<Void> deletePhotographer(@Parameter(description = "摄影师ID") @PathVariable Long id) {
        photographerService.deletePhotographer(id);
        return Result.success();
    }

@Operation(summary = "获取单个摄影师", description = "根据姓名或手机号获取摄影师详细信息")
@GetMapping("/photographer")
public Result<List<Photographer>> getPhotographer(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String phone,
        @RequestParam(required = false) Integer certificationStatus) {
    // 验证至少提供一个有效参数
    if ((name == null || name.trim().isEmpty()) &&
        (phone == null || phone.trim().isEmpty()) &&
        certificationStatus == null) {
        return Result.error(400, "请提供姓名、手机号或认证状态中的至少一个条件");
    }
    return photographerService.getPhotographerById(name, phone, certificationStatus)
            .map(Result::success)
            .orElseGet(() -> Result.error(404, "摄影师未找到"));
}

    @Operation(summary = "根据id获取单个摄影师", description = "根据id摄影师详细信息")
    @GetMapping("/{id}")
    public Result<Photographer> findPhotographerById(@PathVariable Long id){
        Optional<Photographer> photographer = photographerMapper.findById(id);
        return Result.success(photographer.get());
    }

    @Operation(summary = "分页获取摄影师", description = "按页码和每页数量分页获取摄影师")
    @GetMapping
    public Result<PageResult<Photographer>> getPhotographersByPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Photographer> page = photographerService.getPhotographersByPage(pageNum, pageSize);
        return Result.success(page);
    }
}
