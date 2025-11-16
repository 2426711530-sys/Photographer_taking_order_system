package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.AuditDto;
import com.yhd.order_taking_system.pojo.vo.PostAllInfoVo;
import com.yhd.order_taking_system.pojo.vo.PostAuditVo;

public interface ContentAuditService {
    PageResult<PostAuditVo> queryContentAuditList(Integer pageNum, Integer pageSize,Integer statusCode);

    Result<PostAllInfoVo> queryContentAuditById(Long id);

    Result auditPost(AuditDto auditDto);
}
