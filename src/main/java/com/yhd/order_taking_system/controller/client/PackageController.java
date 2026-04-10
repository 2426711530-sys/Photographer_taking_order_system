package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.PackageDto;
import com.yhd.order_taking_system.pojo.dto.UpdatePackageDto;
import com.yhd.order_taking_system.pojo.vo.PackageVo;
import com.yhd.order_taking_system.service.PackageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "套餐接口")
@RestController("clientPackageController")
@RequestMapping("/client/packages")
public class PackageController {

    @Autowired
    private PackageService packageService;

    //添加套餐
    @Operation(summary = "添加套餐", description = "添加套餐")
    @PostMapping("/")
    public Result addPackage(@RequestBody @Validated PackageDto packageDto) {
        return packageService.addPackage(packageDto);
    }

    @Operation(summary = "根据套餐id查询套餐详情")
    @GetMapping("/{id}")
    public Result<PackageVo> getPackageById(@PathVariable Long id) {
        return packageService.getPackageById(id);
    }
    @Operation(summary = "查询当前用户创建的套餐列表")
    @GetMapping("/my")
    public Result<List<PackageVo>> getMyPackages() {
        return packageService.getMyPackages();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除套餐信息", description = "删除套餐信息")
    public Result deletePackage(@PathVariable(required = true) Long id) {
        return packageService.deletePackage(id);
    }

    @PutMapping("/")
    @Operation(summary = "修改套餐信息", description = "修改套餐信息")
    public Result updatePackage(@RequestBody @Validated UpdatePackageDto packageDto) {
        return packageService.updatePackage(packageDto);
    }


}
