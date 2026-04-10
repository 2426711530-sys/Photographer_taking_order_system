package com.yhd.order_taking_system.service.impl;


import com.github.pagehelper.PageHelper;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.ImageLibraryMapper;
import com.yhd.order_taking_system.mapper.PostsMapper;
import com.yhd.order_taking_system.mapper.UserMapper;
import com.yhd.order_taking_system.pojo.dto.UpLoadPostDto;
import com.yhd.order_taking_system.pojo.entity.ContentAudit;
import com.yhd.order_taking_system.pojo.entity.ImageLibrary;
import com.yhd.order_taking_system.pojo.entity.Post;
import com.yhd.order_taking_system.pojo.vo.PostDetailVo;
import com.yhd.order_taking_system.pojo.vo.PostItemVo;
import com.yhd.order_taking_system.pojo.vo.UploadImageFileVo;
import com.yhd.order_taking_system.service.PostService;
import com.yhd.order_taking_system.utils.StaticUtil;
import com.yhd.order_taking_system.utils.UserContext;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.yhd.order_taking_system.utils.StaticUtil.CLIENT_USER_LOCATION_KEY;

@Service
public class PostServiceImpl implements PostService {
    
    @Autowired
    private PostsMapper postsMapper;
    
    @Autowired
    private ImageLibraryMapper imageLibraryMapper;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RBloomFilter<String> postBloomFilter;

    //使用redis的Map存储

    // Redis中list的key前缀，用于存储帖子ID顺序
    private static final String POST_LIST_ID_PREFIX = "client:post:list:id";
    // Redis中hash的key前缀，用于存储帖子详细信息
    private static final String POST_HASH_PREFIX = "client:post:hash:";
    // 缓存过期时间(分钟)
    private static final long CACHE_EXPIRE_TIME = 30;

    private static final String POST_DETAIL_ID_PREFIX = "client:post:detail:";//可以通过id进行查找
    @Autowired
    private UserMapper userMapper;

    @Override
    public Result<PageResult<PostItemVo>> getPostList(Integer pageNum, Integer pageSize) {
        // 构造Redis中list的key
        String listKey = POST_LIST_ID_PREFIX + ":pageNum:" +pageNum + ":pageSize:" + pageSize;
        
        // 先尝试从Redis缓存中获取帖子ID列表
        List<String> postIds = redisTemplate.opsForList().range(listKey, 0, -1);
        List<PostItemVo> postList;
        long total;
        
        if (postIds == null || postIds.isEmpty()) {
            // 缓存中没有数据，查询数据库
            int offset = (pageNum - 1) * pageSize;
            postList = postsMapper.selectPostList(offset, pageSize);
            total = postsMapper.countPosts();
            
            // 将数据存入Redis缓存
            if (!postList.isEmpty()) {
                // 保存帖子ID顺序到Redis的list中
                List<String> ids = postList.stream()
                        .map(post -> String.valueOf(post.getId()))
                        .collect(Collectors.toList());
                redisTemplate.opsForList().leftPushAll(listKey, ids);
                redisTemplate.expire(listKey, CACHE_EXPIRE_TIME, TimeUnit.MINUTES);
                
                // 保存帖子详细信息到Redis的hash中
                for (PostItemVo post : postList) {
                    String hashKey =POST_HASH_PREFIX + post.getId();
                    redisTemplate.opsForHash().putAll(hashKey, convertPostToMap(post));
                    redisTemplate.expire(hashKey, CACHE_EXPIRE_TIME, TimeUnit.MINUTES);
                }
            }
        } else {
            // 从缓存中获取帖子详细信息
            postList= new ArrayList<>();
            for (String id : postIds) {
                String hashKey = POST_HASH_PREFIX + id;
                if (redisTemplate.hasKey(hashKey)) {
                    // 从hash中获取帖子信息
                    PostItemVo post = convertMapToPost(redisTemplate.<String, String>opsForHash().entries(hashKey));
                    postList.add(post);
               } else {
                    // 如果hash中没有该帖子信息，则从数据库查询并更新缓存
                    // 这里简化处理，直接清空缓存重新查询
                    redisTemplate.delete(listKey);
                    return getPostList(pageNum, pageSize);
                }
            }
            Collections.reverse(postList);
            total = postsMapper.countPosts();
        }
        
        // 构造分页结果
        PageResult<PostItemVo> pageResult = PageResult.build(pageNum, pageSize, total, postList);
        
        return Result.success(pageResult);
    }

    @Override
    public Result<PageResult<PostItemVo>> getPublisherPosts(Long userId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<PostItemVo> list = postsMapper.selectPostListByUserId(userId, offset, pageSize);
        long total = postsMapper.countPostsByUserId(userId);
        PageResult<PostItemVo> page = PageResult.build(pageNum, pageSize, total, list);
        return Result.success(page);
    }
    
    @Override
    public Result<PageResult<PostItemVo>> getMyPosts(Integer pageNum, Integer pageSize) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        int offset = (pageNum - 1) * pageSize;
        List<PostItemVo> list = postsMapper.selectMyPosts(userId, offset, pageSize);
        long total = postsMapper.countMyPosts(userId);
        PageResult<PostItemVo> page = PageResult.build(pageNum, pageSize, total, list);
        return Result.success(page);
    }

    /**
     * 将PostItemVo对象转换为Map，用于存储到RedisHash中
     * @param post 帖子对象
     * @return Map形式的帖子信息
     */
    private java.util.Map<String, String> convertPostToMap(PostItemVo post) {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        map.put("id", post.getId() != null ? String.valueOf(post.getId()) : "");
        map.put("userAvatar", post.getUserAvatar() != null ? post.getUserAvatar() : "");
        map.put("coverImage", post.getCoverImage() != null? post.getCoverImage() : "");
        map.put("wxNickName", post.getCoverImage() != null? post.getWxNickName() : "");
        map.put("title", post.getCoverImage() != null? post.getTitle() : "");
        map.put("likeCount", post.getLikeCount() != null ? String.valueOf(post.getLikeCount()) : "0");
        map.put("commentCount", post.getCommentCount() != null ? String.valueOf(post.getCommentCount()) : "0");
        return map;
   }
    
    /**
     * 将Map转换为PostItemVo对象
    * @param map Map形式的帖子信息
     * @return PostItemVo对象
     */
    private PostItemVo convertMapToPost(java.util.Map<String, String> map) {
        PostItemVo post = new PostItemVo();
        post.setId(!map.get("id").isEmpty() ? Long.valueOf(map.get("id")) : null);
        post.setUserAvatar(!map.get("userAvatar").isEmpty() ? map.get("userAvatar") : null);
        post.setCoverImage(!map.get("coverImage").isEmpty() ? map.get("coverImage") : null);
        post.setWxNickName(!map.get("wxNickName").isEmpty() ? map.get("wxNickName") : null);
        post.setTitle(!map.get("title").isEmpty() ? map.get("title") : null);
        post.setLikeCount(!map.get("likeCount").isEmpty() ? Integer.valueOf(map.get("likeCount")) : 0);
        post.setCommentCount(!map.get("commentCount").isEmpty() ? Integer.valueOf(map.get("commentCount")) : 0);
        return post;
}
    
//    @Override
//    public Result<PostDetailVo> getPostDetail(Long id) {
//        // 查询帖子详情
//            if (!postBloomFilter.contains(String.valueOf(id))) {
//        // 布隆过滤器判定不存在 → 基本可以认为就是不存在
//        return Result.error(404, "帖子不存在或未发布");
//    }
//        //查缓存
//        Map<Object, Object> map = redisTemplate.opsForHash().entries(POST_DETAIL_ID_PREFIX + id);
//        if(!map.isEmpty()){
//            //如果有数据
//            PostDetailVo postDetailVo = new PostDetailVo();
//            setPostDetailFromRedis(map,postDetailVo);
//            return Result.success(postDetailVo);
//        }
//
//        PostDetailVo postDetail = postsMapper.selectPostById(id);//查数据库id
//
//        if (postDetail == null) {
//            //将redis中存入该id的数据值为null
//            //防止缓存穿透
//            String key = POST_DETAIL_ID_PREFIX + id;
//            redisTemplate.opsForHash().put(key, "empty", "true");
//            redisTemplate.expire(key, CACHE_EXPIRE_TIME, TimeUnit.MINUTES);
//           return Result.error(404, "帖子不存在或未发布");
//        }
//        // 查询帖子图片列表
//        List<PostDetailVo.ImageInfo> imageInfoList = postsMapper.selectPostImages(id);
//        //id不用存orderNum+pathStory存
//        // 改进后的代码
//        StringBuilder s = new StringBuilder();
//        for (int i = 0; i < imageInfoList.size(); i++) {
//            PostDetailVo.ImageInfo imageInfo = imageInfoList.get(i);
//            // 按照 orderNum~storagePath 格式拼接
//            s.append(imageInfo.getOrderNum()).append("~").append(imageInfo.getStoragePath());
//            // 如果不是最后一个元素，添加分隔符
//            if (i != imageInfoList.size() - 1) {
//                s.append(",");
//            }
//        }
//        if(!s.isEmpty()) {
//            String key = POST_DETAIL_ID_PREFIX + id ;//可以通过id进行查找
//setPostDetailToRedis(key, s.toString(), postDetail);//保存进入redis
//        }
//        //redis使用hash进行存储，前面的就是用key xx 后面的照片的list集合就使用key image value 就直接按照list顺序存照片的地址
//        postDetail.setImageInfoList(imageInfoList);
//        return Result.success(postDetail);
//    }
    //解决缓存穿透（设置null）和缓存击穿（加入分布式锁）问题
@Override
public Result<PostDetailVo> getPostDetail(Long id) {
    if (!postBloomFilter.contains(String.valueOf(id))) {
        // 布隆过滤器判定不存在 → 基本可以认为就是不存在
        return Result.error(404, "帖子不存在或未发布");
    }
    // 1. 第一次查缓存（常规）
    String redisKey = POST_DETAIL_ID_PREFIX + id;
    Map<Object, Object> map = redisTemplate.opsForHash().entries(redisKey);
    if (!map.isEmpty()) {
        if ("true".equals(map.get("empty"))) {
            return Result.error(404, "帖子不存在或未发布");
        }
        PostDetailVo cached = new PostDetailVo();
        setPostDetailFromRedis(map, cached);
        return Result.success(cached);
    }

    // 2. 分布式锁解决缓存击穿
    RLock lock = redissonClient.getLock("lock:post:detail:" + id);

    try {
        // 尝试加锁，最多等待 1 秒，获得锁后自动过期 10 秒
        if (!lock.tryLock(1, 10, TimeUnit.SECONDS)) {
            // 等待期间别的线程已经查出来了 → 直接读缓存即可
            Map<Object, Object> map2 = redisTemplate.opsForHash().entries(redisKey);
            if (!map2.isEmpty()) {
                if ("true".equals(map2.get("empty"))) {
                    return Result.error(404, "帖子不存在或未发布");
                }
                PostDetailVo cached = new PostDetailVo();
                setPostDetailFromRedis(map2, cached);
                return Result.success(cached);
            }
            // 仍然没有 → 可以返回系统繁忙（极少情况）
            return Result.error(500, "系统繁忙，请重试");
        }

        // ========== 我拿到锁了 ==========

        // 3. 第二次查缓存（双检，重要）
        Map<Object, Object> map3 = redisTemplate.opsForHash().entries(redisKey);
        if (!map3.isEmpty()) {
            if ("true".equals(map3.get("empty"))) {
                return Result.error(404, "帖子不存在或未发布");
            }
            PostDetailVo cached = new PostDetailVo();
            setPostDetailFromRedis(map3, cached);
            return Result.success(cached);
        }

        // 4. 查数据库
        PostDetailVo postDetail = postsMapper.selectPostById(id);
//        if (postDetail == null) {
//            // 缓存空值防止缓存穿透
//            redisTemplate.opsForHash().put(redisKey, "empty", "true");
//            redisTemplate.expire(redisKey, CACHE_EXPIRE_TIME, TimeUnit.MINUTES);
//            return Result.error(404, "帖子不存在或未发布");
//        }

        // 5. 查图片
        List<PostDetailVo.ImageInfo> imageInfoList = postsMapper.selectPostImages(id);

        // 拼接字符串
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < imageInfoList.size(); i++) {
            PostDetailVo.ImageInfo img = imageInfoList.get(i);
            sb.append(img.getOrderNum()).append("~").append(img.getStoragePath());
            if (i != imageInfoList.size() - 1) sb.append(",");
        }

        // 6. 写入缓存
        if (!sb.isEmpty()) {
            setPostDetailToRedis(redisKey, sb.toString(), postDetail);
        }

        postDetail.setImageInfoList(imageInfoList);
        return Result.success(postDetail);

    } catch (InterruptedException e) {
        e.printStackTrace();
        return Result.error(500, "系统错误");

    } finally {
        // 7. 一定要释放锁
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}


    private void setPostDetailFromRedis(Map<Object, Object> map, PostDetailVo postDetailVo) {
        String userIdStr = (String) map.get("userId");
        if (userIdStr != null && !userIdStr.isEmpty()) {
            try {
                postDetailVo.setUserId(Long.valueOf(userIdStr));
            } catch (NumberFormatException e) {
                postDetailVo.setUserId(null);
            }
        }
        postDetailVo.setTitle((String) map.get("title"));
        postDetailVo.setUserWxNickname((String) map.get("userWxNickname"));
        postDetailVo.setUserWxAvatar((String) map.get("userWxAvatar"));
        postDetailVo.setDescription((String) map.get("description"));
        postDetailVo.setTags((String) map.get("tags"));
        postDetailVo.setLocation((String) map.get("location"));
        String packageIdStr = (String) map.get("packageId");
        if (packageIdStr != null && !packageIdStr.isEmpty() && !"0".equals(packageIdStr)) {
            try {
                postDetailVo.setPackageId(Long.valueOf(packageIdStr));
            } catch (NumberFormatException e) {
                // 处理转换异常，可以记录日志
                postDetailVo.setPackageId(null);
            }
        } else {
            postDetailVo.setPackageId(null);
        }
        // 处理数字类型
        String viewCountStr = (String) map.get("viewCount");
        if (viewCountStr != null && !viewCountStr.isEmpty()) {
        postDetailVo.setViewCount(Integer.valueOf(viewCountStr));
        }
        
        String likeCountStr = (String) map.get("likeCount");
        if (likeCountStr != null && !likeCountStr.isEmpty()) {
            postDetailVo.setLikeCount(Integer.valueOf(likeCountStr));
        }
        
        String commentCountStr = (String) map.get("commentCount");
        if (commentCountStr != null && !commentCountStr.isEmpty()) {
            postDetailVo.setCommentCount(Integer.valueOf(commentCountStr));
        }
        
        String shareCountStr = (String) map.get("shareCount");
        if (shareCountStr != null && !shareCountStr.isEmpty()) {
            postDetailVo.setShareCount(Integer.valueOf(shareCountStr));
        }
        
        // 处理时间类型
        String publishTimeStr = (String) map.get("publishTime");
        if (publishTimeStr != null && !publishTimeStr.isEmpty()) {
            postDetailVo.setPublishTime(LocalDateTime.parse(publishTimeStr));
        }
        
        // 处理图片列表
        String imagesStr = (String) map.get("images");
        if (imagesStr != null && !imagesStr.isEmpty()) {
            List<PostDetailVo.ImageInfo> imageInfoList = new ArrayList<>();
            String[] imageArray = imagesStr.split(",");
            for (String imageStr : imageArray) {
                if (!imageStr.isEmpty()) {
                    String[] parts = imageStr.split("~");
                    if (parts.length == 2) {
                        PostDetailVo.ImageInfo imageInfo = new PostDetailVo.ImageInfo();

                        imageInfo.setOrderNum(Integer.valueOf(parts[0]));
                        imageInfo.setStoragePath(parts[1]);
                        imageInfoList.add(imageInfo);
                    }
                }
            }
            postDetailVo.setImageInfoList(imageInfoList);
        }
    }

private void setPostDetailToRedis(String key, String string, PostDetailVo postDetail) {
// 使用Redis的Hash结构存储帖子详情
        redisTemplate.opsForHash().put(key, "userId", postDetail.getUserId() != null ? postDetail.getUserId().toString() : "");
        redisTemplate.opsForHash().put(key, "title", postDetail.getTitle() != null ? postDetail.getTitle() : "");
        redisTemplate.opsForHash().put(key, "userWxNickname", postDetail.getUserWxNickname() != null ? postDetail.getUserWxNickname() : "");
        redisTemplate.opsForHash().put(key, "userWxAvatar", postDetail.getUserWxAvatar() != null ? postDetail.getUserWxAvatar() : "");
        redisTemplate.opsForHash().put(key,"description", postDetail.getDescription() != null ? postDetail.getDescription() : "");
        redisTemplate.opsForHash().put(key, "tags", postDetail.getTags() != null ? postDetail.getTags() : "");
        redisTemplate.opsForHash().put(key, "location", postDetail.getLocation() != null ? postDetail.getLocation() : "");
        redisTemplate.opsForHash().put(key, "viewCount", postDetail.getViewCount() != null ? postDetail.getViewCount().toString() : "0");
        redisTemplate.opsForHash().put(key, "likeCount", postDetail.getLikeCount() != null ? postDetail.getLikeCount().toString() : "0");
        redisTemplate.opsForHash().put(key, "commentCount", postDetail.getCommentCount() != null ? postDetail.getCommentCount().toString() : "0");
        redisTemplate.opsForHash().put(key, "shareCount", postDetail.getShareCount() != null? postDetail.getShareCount().toString() : "0");
if (postDetail.getPublishTime() != null) {
        redisTemplate.opsForHash().put(key, "publishTime", postDetail.getPublishTime().toString());
        }
        redisTemplate.opsForHash().put(key, "packageId", postDetail.getPackageId() != null ? postDetail.getPackageId().toString() : "0");
        // 存储图片信息列表
        redisTemplate.opsForHash().put(key, "images", string);

        // 设置过期时间
        redisTemplate.expire(key, CACHE_EXPIRE_TIME, TimeUnit.MINUTES);
    }

@Override
    @Transactional
    public Result<String> uploadPost(UpLoadPostDto upLoadPostDto) {
        // 1. 属性拷贝，转换为post对象
        Post post = new Post();
        BeanUtils.copyProperties(upLoadPostDto, post);
        
        // 2. 设置用户ID
        post.setUserId(UserContext.getUserId());
        
        // 3. 设置帖子状态为待审核
        post.setStatus((byte) 1);
        
        // 4. 设置计数器为0
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setShareCount(0);
        // 5. 设置创建和更新时间
        post.setCreateTime(LocalDateTime.now());
        post.setUpdateTime(LocalDateTime.now());
        
        // 6. 保存帖子到数据库
        savePost(post);
        
        // 7. 保存封面图片到图片库
        UploadImageFileVo coverImage = upLoadPostDto.getCoverImage();
        ImageLibrary coverImageLibrary = null;
       if (coverImage != null) {
            coverImageLibrary = new ImageLibrary();
            BeanUtils.copyProperties(coverImage, coverImageLibrary);
            coverImageLibrary.setUserId(UserContext.getUserId());
            coverImageLibrary.setPostId(post.getId());
            coverImageLibrary.setRelatedId(post.getId());
            coverImageLibrary.setRelatedStyle(6); // 帖子封面图片
            coverImageLibrary.setOrderNum(0);
            coverImageLibrary.setStatus((byte) 0); // 待审核
            coverImageLibrary.setUploadTime(LocalDateTime.now());
            saveImage(coverImageLibrary);
        }
        
        // 8. 保存内容图片到图片库
        List<UploadImageFileVo> imageList = upLoadPostDto.getImageList();
        List<ImageLibrary> contentImageLibraries = new java.util.ArrayList<>();
        if (imageList != null && !imageList.isEmpty()) {
            for (int i = 0;i < imageList.size(); i++) {
                UploadImageFileVo imageVo = imageList.get(i);
                ImageLibrary contentImageLibrary = new ImageLibrary();
BeanUtils.copyProperties(imageVo, contentImageLibrary);
                contentImageLibrary.setUserId(UserContext.getUserId());
                contentImageLibrary.setPostId(post.getId());
               contentImageLibrary.setRelatedId(post.getId());
                contentImageLibrary.setRelatedStyle(1); // 帖子
                contentImageLibrary.setOrderNum(i); // 使用列表下标作为顺序
                contentImageLibrary.setStatus((byte) 0); // 待审核
                contentImageLibrary.setUploadTime(LocalDateTime.now());
                saveImage(contentImageLibrary);
                contentImageLibraries.add(contentImageLibrary);
            }
        }
        
        // 9. 创建审核记录
        ContentAudit contentAudit = new ContentAudit();
        contentAudit.setPostId(post.getId());
        
        // 收集所有图片ID
       StringBuilder imageIdsBuilder = new StringBuilder();
        if (coverImageLibrary != null && coverImageLibrary.getId() != null) {
            imageIdsBuilder.append(coverImageLibrary.getId());
        }
        
        if (!contentImageLibraries.isEmpty()) {
            // 过滤掉ID为null的图片
            String contentImageIds = contentImageLibraries.stream()
                    .filter(image -> image.getId() != null) // 过滤ID不为null的图片
                   .map(image -> image.getId().toString())
                    .collect(Collectors.joining(","));
            
            if (!contentImageIds.isEmpty()) {
                if (imageIdsBuilder.length() > 0) {
                    imageIdsBuilder.append(",");
                }
                imageIdsBuilder.append(contentImageIds);
            }
        }
        
        contentAudit.setRelatedImageIds(imageIdsBuilder.toString());
        contentAudit.setAuditStatus((byte) 0); // 待审核
        contentAudit.setCreateTime(LocalDateTime.now());
        // 确保extInfo字段有默认值，避免JSON空字符串错误
        contentAudit.setExtInfo(null);
        saveContentAudit(contentAudit);
        return Result.success("帖子上传成功");
    }
    
    @Override
    public void savePost(Post post) {
        postsMapper.insertPost(post);
    }
    
    @Override
    public void saveImage(ImageLibrary imageLibrary) {
        imageLibraryMapper.insertImage(imageLibrary);
   }

    @Override
    public Result<PageResult<PostItemVo>> getLocalUserPostList(Integer pageNum, Integer pageSize, Double x) {
        // 1. 获取当前用户 ID 及经纬度
        Long currentUserId = UserContext.getUserId();
        Double longitude = userMapper.getLongitude(currentUserId);
        Double latitude = userMapper.getLatitude(currentUserId);

        // 校验经纬度是否存在（避免空指针）
        if (longitude == null || latitude == null) {
            return Result.error(401,"当前用户未设置地理位置");
        }
        if (x == null || x <= 0) {
            return Result.error(401,"请输入有效的查询半径");
        }

        // 2. 通过 Redis GEO 查询周围 X 公里的用户 ID 列表
        // 注意：Redis 的 Point 是 (经度, 纬度)，与 GEOADD 命令的参数顺序一致
        Circle circle = new Circle(new Point(longitude, latitude), new Distance(x, Metrics.KILOMETERS));
        RedisGeoCommands.GeoRadiusCommandArgs args = RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                .includeDistance() // 可选：包含距离（如果需要显示距离）
                .sortAscending(); // 按距离升序排序（近的在前）

        // 执行查询，获取周围用户的地理位置信息
        GeoResults<RedisGeoCommands.GeoLocation<String>> geoResults = redisTemplate.opsForGeo()
                .radius(CLIENT_USER_LOCATION_KEY, circle, args);//todo 当每个人定位后就将地理信息放进缓存

        // 提取用户 ID（注意：Redis 中存储的用户 ID 是字符串，需转换为 Long）
        List<Long> nearbyUserIds = geoResults.getContent().stream()
                .map(geoResult -> geoResult.getContent().getName()) // 获取用户 ID 字符串
                .map(Long::parseLong) // 转换为 Long 类型
                .collect(Collectors.toList());

        // 如果没有附近用户，直接返回空分页
        if (nearbyUserIds.isEmpty()) {
            return Result.success(new PageResult<>(0, pageSize, 0L, new ArrayList<>()));
        }

        // 3. 分页查询这些用户发布的帖子
        // 3.2 查询符合条件的帖子总数（用于分页）
        Long total = postsMapper.countByUserIds(nearbyUserIds);
        if (total == 0) {
            return Result.success(new PageResult<>(pageNum, pageSize, 0L, new ArrayList<>()));
        }
        PageHelper.startPage(pageNum, pageSize);
        // 3.3 查询当前页的帖子列表（按发布时间降序，或按距离排序）
        List<PostItemVo> postList = postsMapper.selectByUserIds(nearbyUserIds, pageSize);

        // 4. 封装分页结果
        PageResult<PostItemVo> pageResult = PageResult.build(pageNum, pageSize, total, postList);
        return Result.success(pageResult);
    }

    /**
     * 保存内容审核记录
     * @param contentAudit 审核记录对象
     */
    private void saveContentAudit(ContentAudit contentAudit) {
        imageLibraryMapper.insertContentAudit(contentAudit);
    }
}