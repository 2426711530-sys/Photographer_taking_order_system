package com.yhd.order_taking_system.controller.admin;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.OperationLocationSaveDto;
import com.yhd.order_taking_system.pojo.entity.OperationLocation;
import com.yhd.order_taking_system.service.OperationLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/operation-location")
@Tag(name = "运营位置管理", description = "固定试运营景点管理")
public class OperationLocationController {

    @Autowired
    private OperationLocationService operationLocationService;

    @GetMapping("/list")
    @Operation(summary = "获取运营位置列表")
    public Result<List<OperationLocation>> list() {
        return operationLocationService.getAllLocations();
    }

    @PostMapping
    @Operation(summary = "新增运营位置")
    public Result<OperationLocation> save(@RequestBody OperationLocationSaveDto dto) {
        return operationLocationService.save(dto);
    }

    @PutMapping
    @Operation(summary = "更新运营位置")
    public Result<OperationLocation> update(@RequestBody OperationLocationSaveDto dto) {
        return operationLocationService.update(dto);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新运营位置状态")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Byte status) {
        return operationLocationService.updateStatus(id, status);
    }
}
