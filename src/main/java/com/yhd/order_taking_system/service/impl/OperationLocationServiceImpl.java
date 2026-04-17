package com.yhd.order_taking_system.service.impl;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.OperationLocationMapper;
import com.yhd.order_taking_system.mapper.UserMapper;
import com.yhd.order_taking_system.pojo.dto.OperationLocationSaveDto;
import com.yhd.order_taking_system.pojo.entity.OperationLocation;
import com.yhd.order_taking_system.pojo.entity.User;
import com.yhd.order_taking_system.pojo.vo.OperationLocationMatchVo;
import com.yhd.order_taking_system.pojo.vo.OperationLocationOptionVo;
import com.yhd.order_taking_system.service.OperationLocationService;
import com.yhd.order_taking_system.utils.UserContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class OperationLocationServiceImpl implements OperationLocationService {

    @Autowired
    private OperationLocationMapper operationLocationMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Result<List<OperationLocationOptionVo>> getEnabledOptions() {
        return Result.success(operationLocationMapper.selectEnabledOptions());
    }

    @Override
    public Result<OperationLocationMatchVo> matchCurrentUserLocation() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        User user = userMapper.selectById(userId);
        if (user == null || user.getLatitude() == null || user.getLongitude() == null) {
            return Result.error(400, "用户尚未完成定位");
        }

        List<OperationLocation> enabledLocations = operationLocationMapper.selectEnabledLocations();
        OperationLocation bestMatch = null;
        double bestDistance = Double.MAX_VALUE;
        for (OperationLocation location : enabledLocations) {
            if (location.getLatitude() == null || location.getLongitude() == null || location.getRadiusMeters() == null) {
                continue;
            }
            double distance = calculateDistanceMeters(
                    BigDecimal.valueOf(user.getLatitude()),
                    BigDecimal.valueOf(user.getLongitude()),
                    location.getLatitude(),
                    location.getLongitude()
            );
            if (distance <= location.getRadiusMeters() && distance < bestDistance) {
                bestMatch = location;
                bestDistance = distance;
            }
        }

        OperationLocationMatchVo vo = new OperationLocationMatchVo();
        if (bestMatch == null) {
            vo.setMatched(false);
            return Result.success(vo);
        }

        vo.setMatched(true);
        vo.setLocationId(bestMatch.getId());
        vo.setLocationName(bestMatch.getName());
        vo.setDistanceMeters((int) Math.round(bestDistance));
        return Result.success(vo);
    }

    @Override
    public Result<List<OperationLocation>> getAllLocations() {
        return Result.success(operationLocationMapper.selectAll());
    }

    @Override
    public Result<OperationLocation> save(OperationLocationSaveDto dto) {
        String validationMessage = validateDto(dto, false);
        if (validationMessage != null) {
            return Result.error(400, validationMessage);
        }
        OperationLocation operationLocation = new OperationLocation();
        BeanUtils.copyProperties(dto, operationLocation);
        if (operationLocation.getStatus() == null) {
            operationLocation.setStatus((byte) 1);
        }
        if (operationLocation.getSort() == null) {
            operationLocation.setSort(0);
        }
        operationLocationMapper.insert(operationLocation);
        return Result.success(operationLocation);
    }

    @Override
    public Result<OperationLocation> update(OperationLocationSaveDto dto) {
        String validationMessage = validateDto(dto, true);
        if (validationMessage != null) {
            return Result.error(400, validationMessage);
        }
        OperationLocation existing = operationLocationMapper.selectById(dto.getId());
        if (existing == null) {
            return Result.error(404, "运营位置不存在");
        }
        OperationLocation operationLocation = new OperationLocation();
        BeanUtils.copyProperties(dto, operationLocation);
        operationLocationMapper.update(operationLocation);
        return Result.success(operationLocationMapper.selectById(dto.getId()));
    }

    @Override
    public Result<String> updateStatus(Long id, Byte status) {
        if (id == null) {
            return Result.error(400, "位置ID不能为空");
        }
        if (status == null || (status != 0 && status != 1)) {
            return Result.error(400, "状态值不合法");
        }
        if (operationLocationMapper.selectById(id) == null) {
            return Result.error(404, "运营位置不存在");
        }
        operationLocationMapper.updateStatus(id, status);
        return Result.success("更新成功");
    }

    @Override
    public boolean isEnabledLocation(Long id) {
        if (id == null || id == 0L) {
            return true;
        }
        return operationLocationMapper.countEnabledById(id) > 0;
    }

    private String validateDto(OperationLocationSaveDto dto, boolean requireId) {
        if (dto == null) {
            return "请求参数不能为空";
        }
        if (requireId && dto.getId() == null) {
            return "位置ID不能为空";
        }
        if (!StringUtils.hasText(dto.getName())) {
            return "位置名称不能为空";
        }
        if (!StringUtils.hasText(dto.getCode())) {
            return "位置编码不能为空";
        }
        if (dto.getLatitude() == null || dto.getLongitude() == null) {
            return "经纬度不能为空";
        }
        if (dto.getRadiusMeters() == null || dto.getRadiusMeters() <= 0) {
            return "半径必须大于0";
        }
        return null;
    }

    private double calculateDistanceMeters(BigDecimal lat1, BigDecimal lng1, BigDecimal lat2, BigDecimal lng2) {
        double earthRadius = 6371000D;
        double lat1Rad = Math.toRadians(lat1.setScale(7, RoundingMode.HALF_UP).doubleValue());
        double lat2Rad = Math.toRadians(lat2.setScale(7, RoundingMode.HALF_UP).doubleValue());
        double deltaLat = lat2Rad - lat1Rad;
        double deltaLng = Math.toRadians(lng2.setScale(7, RoundingMode.HALF_UP).doubleValue()
                - lng1.setScale(7, RoundingMode.HALF_UP).doubleValue());
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1Rad) * Math.cos(lat2Rad) * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }
}
