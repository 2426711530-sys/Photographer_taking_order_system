package com.yhd.order_taking_system.controller.admin;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.PackageDto;
import com.yhd.order_taking_system.pojo.dto.UpdatePackageDto;
import com.yhd.order_taking_system.pojo.vo.PackagePageVo;
import com.yhd.order_taking_system.pojo.vo.PackageVo;
import com.yhd.order_taking_system.service.PackageService;
import com.yhd.order_taking_system.validation.AddGroup;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "套餐管理", description = "套餐相关操作")
@RestController
@RequestMapping("/package")
public class PackageController {
    @Autowired
    private PackageService packageService;
    @Operation(summary = "添加套餐", description = "添加套餐")
    @PostMapping("/")
    public Result addPackage(@RequestBody @Validated PackageDto packageDto) {
        return packageService.addPackage(packageDto);
    }

    //管理员查询套餐接口
    @GetMapping("/page")
    @Operation(summary = "分页查询套餐信息", description = "分页查询套餐信息")
    public PageResult<PackagePageVo> pagePackageInfo(@RequestParam(defaultValue = "5") Integer PageSize
            , @RequestParam(defaultValue = "1") Integer PageNum){
        return packageService.pagePackageInfo(PageSize,PageNum);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询套餐信息", description = "查询套餐信息")
    public Result<PackageVo> getPackageById(@PathVariable(required = true) Long id) {
        return packageService.getPackageById(id);
    }

    @PutMapping("/")
    @Operation(summary = "修改套餐信息", description = "修改套餐信息")
    public Result updatePackage(@RequestBody @Validated UpdatePackageDto packageDto) {
        return packageService.updatePackage(packageDto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除套餐信息", description = "删除套餐信息")
    public Result deletePackage(@PathVariable(required = true) Long id) {
        return packageService.deletePackage(id);
    }


}
