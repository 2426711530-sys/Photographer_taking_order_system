package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.OperationLocationSaveDto;
import com.yhd.order_taking_system.pojo.entity.OperationLocation;
import com.yhd.order_taking_system.pojo.vo.OperationLocationMatchVo;
import com.yhd.order_taking_system.pojo.vo.OperationLocationOptionVo;

import java.util.List;

public interface OperationLocationService {
    Result<List<OperationLocationOptionVo>> getEnabledOptions();

    Result<OperationLocationMatchVo> matchCurrentUserLocation();

    Result<List<OperationLocation>> getAllLocations();

    Result<OperationLocation> save(OperationLocationSaveDto dto);

    Result<OperationLocation> update(OperationLocationSaveDto dto);

    Result<String> updateStatus(Long id, Byte status);

    boolean isEnabledLocation(Long id);
}
