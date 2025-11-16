package com.yhd.order_taking_system.controller.admin;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.AuditDto;
import com.yhd.order_taking_system.pojo.vo.PostAllInfoVo;
import com.yhd.order_taking_system.pojo.vo.PostAuditVo;
import com.yhd.order_taking_system.service.ContentAuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/contentAudit")
@Tag(name = "内容审核管理", description = "内容审核相关操作")
public class ContentAuditController {
    //管理员对帖子的操作就直接进行审核进行就可以了。
    //以整个帖子的生命周期进行处理。
    //待审核阶段
    //1.查询待审核状态的帖子列表，查询内容简化查询内容提升查询效率
    //2.根据id查询帖子的详细内容
    //3.管理员对帖子内容进行审核。（1添加审核记录2修改审核状态）
    @Autowired
    ContentAuditService contentAuditService;
    //分页查询查询查询精简数据
    @Operation(summary = "查询帖子列表", description = "分页查询帖子列表")
    @GetMapping("/list")
    public PageResult<PostAuditVo> queryContentAuditList(
            @RequestParam(name = "pageNum",defaultValue = "1") Integer pageNum
            ,@RequestParam(name = "pageSize",defaultValue = "10")Integer pageSize
            ,@RequestParam(name = "statusCode",required = false) Integer statusCode
    )
    {
        if (statusCode!=null&&statusCode==3){
            statusCode=0;
        }
        //查询帖子状态处于待审核的帖子。
        return contentAuditService.queryContentAuditList(pageNum,pageSize,statusCode);
    }
    //查询帖子的详细内容包含了图片。直接显示客户端显示的内容进行审核
    @GetMapping("/{id}")
    @Operation(summary = "查询帖子详细内容",  description = "根据id查询帖子详细内容")
    public Result<PostAllInfoVo> queryContentAuditById(@PathVariable Long id)
    {
        return contentAuditService.queryContentAuditById(id);
    }

    //管理员审核帖子内容并且下审核结果
    @PostMapping("/audit")
    @Operation(summary = "提交审核结果", description = "管理员提交审核结果")
    public Result auditPost(@RequestBody @Validated AuditDto auditDto)
    {
        return contentAuditService.auditPost(auditDto);
    }































}
