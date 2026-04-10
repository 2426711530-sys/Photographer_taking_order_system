package com.yhd.order_taking_system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.ImageLibraryMapper;
import com.yhd.order_taking_system.mapper.ContentAuditMapper;
import com.yhd.order_taking_system.mapper.PostsMapper;
import com.yhd.order_taking_system.pojo.dto.AuditDto;
import com.yhd.order_taking_system.pojo.dto.PostsAndIdsDto;
import com.yhd.order_taking_system.pojo.entity.ContentAudit;
import com.yhd.order_taking_system.pojo.vo.PostAllInfoVo;
import com.yhd.order_taking_system.pojo.vo.PostAuditVo;
import com.yhd.order_taking_system.service.ContentAuditService;
import com.yhd.order_taking_system.utils.StaticUtil;
import com.yhd.order_taking_system.utils.UserContext;
import org.redisson.api.RBloomFilter;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Service
public class ContentAuditServiceImpl implements ContentAuditService {
    @Autowired
    ContentAuditMapper contentAuditMapper;
    @Autowired
    PostsMapper  postsMapper;
    @Autowired
    ImageLibraryMapper imageLibraryMapper;
    @Autowired
    RBloomFilter<String> bloomFilter;
    @Autowired
    RedisTemplate redisTemplate;

    //以content_audit表为核心，post_id和image_id为外键进行审核人员审核笔记的查询。
    @Override
    public PageResult<PostAuditVo> queryContentAuditList(Integer pageNum, Integer pageSize, Integer statusCode) {
        // 处理分页参数的默认值
        int pageNumValid = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int pageSizeValid = pageSize == null || pageSize < 1 ? 10 : pageSize;
        
        // 使用PageHelper进行分页
        PageHelper.startPage(pageNumValid, pageSizeValid);
        
        // 查询审核记录关联的帖子信息
        List<PostAuditVo> postAuditVoList = contentAuditMapper.queryContentAuditList(statusCode);
        
        // 处理可能的空结果
        if (postAuditVoList == null) {
            postAuditVoList = new ArrayList<>();
        }
        
        // 创建分页信息
        PageInfo<PostAuditVo> pageInfo = new PageInfo<>(postAuditVoList);
        
        // 返回分页结果
        return PageResult.build(pageNumValid, pageSizeValid, pageInfo.getTotal(), postAuditVoList);
    }

    @Override
    public Result<PostAllInfoVo> queryContentAuditById(Long id) {
        //检查有无这一个id的笔记
        PostAllInfoVo postAllInfoVo = postsMapper.queryContentAuditById(id);
        if(postAllInfoVo==null){
            return Result.error(400,"无此id的笔记");
        }
        List<PostAllInfoVo.ImageInfo> imageInfoList = imageLibraryMapper.selectImageInfoByPostId(id);

        postAllInfoVo.setImageInfoList(imageInfoList);
        //如果有这一篇的笔记
        return Result.success(postAllInfoVo);
    }

    @Override
    @Transactional
    public Result auditPost(AuditDto auditDto) {
        //获取审核记录
        ContentAudit contentAudit = contentAuditMapper.queryById(auditDto.getId());
        if (contentAudit == null) {
            return Result.error(400, "审核记录不存在");
        }
        
        // 根据审核状态有条件地设置审核规则和拒绝理由
        // 审核通过时，清空拒绝理由和审核规则
        if (auditDto.getAuditStatus() == StaticUtil.AUDIT_STATUS_PASS) {
            contentAudit.setAuditRule(null);
            contentAudit.setRejectReason(null);
        } 
        // 审核拒绝时，检查是否提供了拒绝理由
        else if (auditDto.getAuditStatus() == StaticUtil.AUDIT_STATUS_REJECT) {
            if (auditDto.getRejectReason() == null || auditDto.getRejectReason().trim().isEmpty()) {
                return Result.error(400, "审核拒绝时必须提供拒绝理由");
            }
        }
        
        BeanUtils.copyProperties(auditDto, contentAudit);
        contentAudit.setAuditUserId(UserContext.getUserId()); // 审核管理员关联id
        String relatedImageIdsStr = contentAudit.getRelatedImageIds();
        
        // 更新审核记录
        contentAuditMapper.updateContentAuditRecord(contentAudit);
        
        // 审核状态：0=待审核，1=通过，2=拒绝
        if(contentAudit.getAuditStatus() == StaticUtil.AUDIT_STATUS_PASS) {
            // 审核通过：更新关联图片状态和帖子状态+删除缓存中的帖子信息和列表信息
            if (relatedImageIdsStr != null && !relatedImageIdsStr.isEmpty()) {
                List<Long> imageIdList = Arrays.stream(relatedImageIdsStr.split(","))
                        .map(Long::parseLong)
                        .toList();
                // 修改图片状态为通过
                imageLibraryMapper.setStatus(imageIdList, StaticUtil.IMAGE_STATUS_PASS);
            }
            // 修改帖子状态为已发布
            postsMapper.setStatus(contentAudit.getPostId(), StaticUtil.POST_STATUS_PUBLISHED);
            //删除帖子缓存+帖子列表缓存
            //布隆过滤器添加帖子id
    // 删除所有以"client:post"开头的缓存键
            Set<String> keys = redisTemplate.keys("client:post*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }

// 布隆过滤器添加帖子id
            bloomFilter.add(contentAudit.getPostId().toString());
            return Result.success("审核通过，帖子已发布");
        }
        else if(contentAudit.getAuditStatus() == StaticUtil.AUDIT_STATUS_REJECT) {
            // 审核拒绝：只更新帖子状态为草稿，不更新图片状态
            postsMapper.setStatus(contentAudit.getPostId(), StaticUtil.POST_STATUS_DRAFT);
            return Result.success("审核拒绝，帖子已退回草稿");
        }
        else{
            return Result.error(401, "请更新审核状态");
        }
    }
}