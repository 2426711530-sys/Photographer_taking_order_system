package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.PackageDto;
import com.yhd.order_taking_system.pojo.dto.UpdatePackageDto;
import com.yhd.order_taking_system.pojo.vo.PackagePageVo;
import com.yhd.order_taking_system.pojo.vo.PackageVo;

import java.util.List;

public interface PackageService {
    Result addPackage(PackageDto packageDto);

    PageResult<PackagePageVo> pagePackageInfo(Integer pageSize, Integer pageNum);

    Result<PackageVo> getPackageById(Long id);

    Result updatePackage(UpdatePackageDto packageDto);

    Result deletePackage(Long id);

    Result<List<PackageVo>> getMyPackages();


}
